-- LionFitness, fase 1: la nube de cada persona.
-- Solo añade: no toca ninguna tabla de las que ya hay. Qué guarda y por qué, en docs/FASE_1.md. La parte del teléfono está en data/sync.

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
revoke all on function private.has_cloud() from public, anon, authenticated;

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
create table private.heads (
    user_id uuid primary key references auth.users (id) on delete cascade,
    rev bigint not null default 0
);
alter table private.heads enable row level security;
revoke all on private.heads from anon, authenticated;

-- Leer y borrar lo propio se puede siempre, también sin suscripción: los datos son de la persona. Escribir, solo con push_items
alter table public.items enable row level security;
revoke all on public.items from anon, authenticated;
grant select, delete on public.items to authenticated;
grant all on public.items to service_role;
create policy "Leer lo suyo" on public.items for select to authenticated using ((select auth.uid()) = user_id);
create policy "Borrar lo suyo" on public.items for delete to authenticated using ((select auth.uid()) = user_id);

-- Sube hasta 100 cosas de una vez. Gana lo último que hizo la persona, y un reloj adelantado no gana siempre
create function private.push_items(docs jsonb) returns jsonb
language plpgsql security definer set search_path = '' as $$
declare
    me uuid := (select auth.uid());
    latest bigint := (extract(epoch from now()) * 1000)::bigint + 300000;
    head bigint;
    step bigint;
    doc jsonb;
begin
    if me is null then raise exception 'Hace falta una cuenta' using errcode = '28000'; end if;
    if not private.has_cloud() then raise exception 'La nube no está activa' using errcode = '42501'; end if;
    if docs is null or jsonb_typeof(docs) <> 'array' or jsonb_array_length(docs) > 100 then
        raise exception 'Como mucho 100 de una vez' using errcode = '22023';
    end if;
    insert into private.heads (user_id) values (me) on conflict (user_id) do nothing;
    select h.rev into head from private.heads h where h.user_id = me for update;
    -- Diez entrenos por semana durante veinte años son diez mil: más que esto no es una persona entrenando
    if (select count(*) from public.items i where i.user_id = me) > 50000 then
        raise exception 'No cabe más' using errcode = '53400';
    end if;
    step := head;
    for doc in select value from jsonb_array_elements(docs) loop
        insert into public.items as i (user_id, kind, item_id, changed_at, schema, data, rev)
        values (me, doc ->> 'kind', doc ->> 'id', least((doc ->> 'changedAt')::bigint, latest), (doc ->> 'schema')::int, nullif(doc -> 'data', 'null'::jsonb), step + 1)
        on conflict (user_id, kind, item_id) do update
            set changed_at = excluded.changed_at, schema = excluded.schema, data = excluded.data, rev = excluded.rev
            where i.changed_at <= excluded.changed_at;
        if found then step := step + 1; end if;
    end loop;
    update private.heads set rev = step where user_id = me;
    return jsonb_build_object('before', head, 'until', step);
end
$$;
revoke all on function private.push_items(jsonb) from public, anon;
grant execute on function private.push_items(jsonb) to authenticated;

create function public.push_items(docs jsonb) returns jsonb
language sql volatile security invoker set search_path = '' as $$ select private.push_items(docs) $$;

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

-- Borrar la cuenta se lleva todo lo suyo, en cascada. Google Play exige poder hacerlo desde la app
create function private.delete_account() returns void
language plpgsql security definer set search_path = '' as $$
begin
    if (select auth.uid()) is null then raise exception 'Hace falta una cuenta' using errcode = '28000'; end if;
    delete from auth.users where id = (select auth.uid());
end
$$;
revoke all on function private.delete_account() from public, anon;
grant execute on function private.delete_account() to authenticated;
create function public.delete_account() returns void
language sql volatile security invoker set search_path = '' as $$ select private.delete_account() $$;

revoke all on function public.push_items(jsonb), public.pull_items(bigint), public.delete_account() from public, anon;
grant execute on function public.push_items(jsonb), public.pull_items(bigint), public.delete_account() to authenticated;
