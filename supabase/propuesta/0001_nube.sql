-- LionFitness, fase 1: la nube de cada persona.
--
-- PROPUESTA SIN APLICAR. Antes de llevarla al servidor hay que probarla en una base de datos aparte y dar el visto bueno.
-- Solo añade: no toca ninguna tabla de las que ya hay. Qué guarda y por qué, en docs/FASE_1.md. La parte del teléfono está en data/sync.

begin;

-- Lo que no se puede llamar desde fuera
create schema if not exists private;
revoke all on schema private from public, anon;
grant usage on schema private to authenticated, service_role;

-- ── Quién tiene la nube ─────────────────────────────────────────────────────
-- Lo escribe solo el servidor, después de preguntarle a Google Play. La persona puede leer lo suyo y nada más.
create table public.entitlements (
    user_id uuid primary key references auth.users (id) on delete cascade,
    product text not null check (product in ('monthly', 'quarterly', 'yearly', 'lifetime', 'gift')),
    status text not null check (status in ('trial', 'active', 'grace', 'expired', 'revoked')),
    expires_at timestamptz,
    updated_at timestamptz not null default now(),
    -- Solo lo que es para siempre, o un regalo, puede no caducar
    check (expires_at is not null or product in ('lifetime', 'gift'))
);
alter table public.entitlements enable row level security;
revoke all on public.entitlements from anon, authenticated;
grant select on public.entitlements to authenticated;
grant all on public.entitlements to service_role;
create policy "Cada quien ve la suya" on public.entitlements for select to authenticated using ((select auth.uid()) = user_id);

-- Una compra es de una sola cuenta. No se guarda el comprobante, solo su huella
create table private.purchases (
    token_hash text primary key,
    user_id uuid not null references auth.users (id) on delete cascade,
    product text not null,
    created_at timestamptz not null default now()
);
alter table private.purchases enable row level security;
revoke all on private.purchases from anon, authenticated;
grant all on private.purchases to service_role;
create index purchases_user on private.purchases (user_id);

create function private.has_cloud() returns boolean
language sql stable security invoker set search_path = '' as $$
    select exists (
        select 1 from public.entitlements e
        where e.user_id = (select auth.uid()) and e.status in ('trial', 'active', 'grace') and (e.expires_at is null or e.expires_at > now())
    )
$$;
revoke all on function private.has_cloud() from public, anon;
grant execute on function private.has_cloud() to authenticated;

-- ── Lo que se sincroniza ────────────────────────────────────────────────────
-- Una fila por cosa entera: un entrenamiento con sus series, una rutina con sus ejercicios. Sin data, es que se borró.
create table public.items (
    user_id uuid not null references auth.users (id) on delete cascade,
    kind text not null check (kind in ('exercise', 'mark', 'routine', 'week', 'program', 'week_run', 'program_run', 'workout', 'measure', 'journal', 'profile')),
    item_id text not null check (char_length(item_id) between 1 and 120),
    changed_at bigint not null check (changed_at >= 0),
    schema int not null check (schema > 0),
    data jsonb check (octet_length(data::text) <= 262144),
    rev bigint not null,
    primary key (user_id, kind, item_id)
);
create unique index items_rev on public.items (user_id, rev);

-- Por dónde va la cuenta de cada persona. Bloquear su fila pone en fila a sus teléfonos: así ningún cambio se queda sin leer
create table public.heads (
    user_id uuid primary key references auth.users (id) on delete cascade,
    rev bigint not null default 0
);

alter table public.items enable row level security;
alter table public.heads enable row level security;
revoke all on public.items, public.heads from anon, authenticated;
grant select, insert, update, delete on public.items to authenticated;
grant select, insert, update on public.heads to authenticated;

-- Leer y borrar lo propio se puede siempre, también sin suscripción: los datos son de la persona
create policy "Leer lo suyo" on public.items for select to authenticated using ((select auth.uid()) = user_id);
create policy "Borrar lo suyo" on public.items for delete to authenticated using ((select auth.uid()) = user_id);
create policy "Subir con la nube activa" on public.items for insert to authenticated
    with check ((select auth.uid()) = user_id and (select private.has_cloud()));
create policy "Cambiar con la nube activa" on public.items for update to authenticated
    using ((select auth.uid()) = user_id) with check ((select auth.uid()) = user_id and (select private.has_cloud()));

create policy "Su cuenta" on public.heads for select to authenticated using ((select auth.uid()) = user_id);
create policy "Empezar su cuenta" on public.heads for insert to authenticated with check ((select auth.uid()) = user_id);
create policy "Mover su cuenta" on public.heads for update to authenticated using ((select auth.uid()) = user_id) with check ((select auth.uid()) = user_id);

-- Sube hasta 100 cosas de una vez. Gana lo último que hizo la persona, y un reloj adelantado no gana siempre
create function public.push_items(docs jsonb) returns jsonb
language plpgsql security invoker set search_path = '' as $$
declare
    me uuid := (select auth.uid());
    latest bigint := (extract(epoch from now()) * 1000)::bigint + 300000;
    head bigint;
    step bigint;
    doc jsonb;
begin
    if me is null then raise exception 'Hace falta una cuenta' using errcode = '28000'; end if;
    if jsonb_typeof(docs) <> 'array' or jsonb_array_length(docs) > 100 then raise exception 'Como mucho 100 de una vez' using errcode = '22023'; end if;
    insert into public.heads (user_id) values (me) on conflict (user_id) do nothing;
    select h.rev into head from public.heads h where h.user_id = me for update;
    step := head;
    for doc in select value from jsonb_array_elements(docs) loop
        insert into public.items as i (user_id, kind, item_id, changed_at, schema, data, rev)
        values (me, doc ->> 'kind', doc ->> 'id', least((doc ->> 'changedAt')::bigint, latest), (doc ->> 'schema')::int, nullif(doc -> 'data', 'null'::jsonb), step + 1)
        on conflict (user_id, kind, item_id) do update
            set changed_at = excluded.changed_at, schema = excluded.schema, data = excluded.data, rev = excluded.rev
            where i.changed_at <= excluded.changed_at;
        if found then step := step + 1; end if;
    end loop;
    update public.heads set rev = step where user_id = me;
    return jsonb_build_object('before', head, 'until', step);
end
$$;

-- Lo que ha cambiado desde la última vez, por orden
create function public.pull_items(after bigint) returns jsonb
language sql stable security invoker set search_path = '' as $$
    with page as (
        select i.* from public.items i where i.user_id = (select auth.uid()) and i.rev > after order by i.rev limit 201
    ), first as (select * from page order by rev limit 200)
    select jsonb_build_object(
        'docs', coalesce((select jsonb_agg(jsonb_build_object('kind', kind, 'id', item_id, 'changedAt', changed_at, 'schema', schema, 'data', data) order by rev) from first), '[]'::jsonb),
        'until', coalesce((select max(rev) from first), after),
        'more', (select count(*) from page) > 200
    )
$$;
revoke all on function public.push_items(jsonb), public.pull_items(bigint) from public, anon;
grant execute on function public.push_items(jsonb), public.pull_items(bigint) to authenticated;

commit;
