-- LionFitness, fase 1: los gimnasios. Qué se guarda y por qué, en docs/FASE_1.md.
-- Un gimnasio ve la membresía de sus socios, porque es suya; de sus entrenos, solo lo que cada persona le mande.

-- ── El gimnasio y quién lo lleva ────────────────────────────────────────────
create table public.gyms (
    id uuid primary key default gen_random_uuid(),
    name text not null check (char_length(name) between 2 and 60),
    city text check (char_length(city) <= 60),
    about text check (char_length(about) <= 1000),
    address text check (char_length(address) <= 160),
    phone text check (char_length(phone) <= 30),
    website text check (website ~ '^https://' and char_length(website) <= 200),
    hours text check (char_length(hours) <= 400),
    color text check (color ~ '^[0-9A-Fa-f]{6}$'),
    logo_url text check (logo_url ~ '^https://' and char_length(logo_url) <= 300),
    -- Lo pone solo la app: cualquiera puede abrir un gimnasio, pero no hacerse pasar por uno delante de todos
    verified boolean not null default false,
    created_by uuid references auth.users (id) on delete set null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table public.gym_staff (
    gym_id uuid not null references public.gyms (id) on delete cascade,
    user_id uuid not null references auth.users (id) on delete cascade,
    role text not null check (role in ('owner', 'desk', 'coach')),
    created_at timestamptz not null default now(),
    primary key (gym_id, user_id)
);
create index gym_staff_user on public.gym_staff (user_id);

-- ── Los socios ──────────────────────────────────────────────────────────────
create function private.new_code() returns text
language sql volatile set search_path = '' as $$
    -- Sin letras que se confundan al dictarlas
    select string_agg(substr('ABCDEFGHJKMNPQRSTUVWXYZ23456789', 1 + (get_byte(b, i) % 31), 1), '') from extensions.gen_random_bytes(10) b, generate_series(0, 9) i
$$;

create table public.gym_members (
    id uuid primary key default gen_random_uuid(),
    gym_id uuid not null references public.gyms (id) on delete cascade,
    -- Null hasta que la persona lee su código
    user_id uuid references auth.users (id) on delete set null,
    name text not null check (char_length(name) between 1 and 80),
    plan text check (char_length(plan) <= 60),
    started_on date not null default current_date,
    expires_on date,
    -- Congelada: no cuenta como vencida
    paused boolean not null default false,
    join_code text unique default private.new_code(),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create index gym_members_gym on public.gym_members (gym_id, expires_on);
create unique index gym_members_user on public.gym_members (gym_id, user_id) where user_id is not null;
create index gym_members_person on public.gym_members (user_id);

-- ── Lo que publica ──────────────────────────────────────────────────────────
create table public.gym_posts (
    id uuid primary key default gen_random_uuid(),
    gym_id uuid not null references public.gyms (id) on delete cascade,
    -- event: con día y hora. news: se lee al entrar. notice: además avisa en el teléfono
    kind text not null check (kind in ('event', 'news', 'notice')),
    title text not null check (char_length(title) between 1 and 80),
    body text check (char_length(body) <= 2000),
    starts_at timestamptz,
    ends_at timestamptz,
    members_only boolean not null default false,
    created_by uuid references auth.users (id) on delete set null,
    created_at timestamptz not null default now(),
    check (kind <> 'event' or starts_at is not null),
    check (ends_at is null or starts_at is null or ends_at >= starts_at)
);
create index gym_posts_gym on public.gym_posts (gym_id, created_at desc);

-- ── Lo que la persona le enseña ─────────────────────────────────────────────
-- Lo manda ella, resumido y solo lo que eligió. Quitarlo borra la fila
create table public.gym_shares (
    gym_id uuid not null references public.gyms (id) on delete cascade,
    user_id uuid not null references auth.users (id) on delete cascade,
    name text not null check (char_length(name) between 1 and 80),
    summary jsonb not null check (jsonb_typeof(summary) = 'object' and pg_column_size(summary) <= 8192),
    updated_at timestamptz not null default now(),
    primary key (gym_id, user_id)
);
create index gym_shares_user on public.gym_shares (user_id);

-- ── Quién puede qué ─────────────────────────────────────────────────────────
-- Miran las tablas saltándose los permisos por fila: si no, comprobar un permiso pediría otro sin fin
create function private.gym_role(gym uuid) returns text
language sql stable security definer set search_path = '' as $$ select role from public.gym_staff where gym_id = gym and user_id = (select auth.uid()) $$;
create function private.is_gym_member(gym uuid) returns boolean
language sql stable security definer set search_path = '' as $$ select exists (select 1 from public.gym_members where gym_id = gym and user_id = (select auth.uid())) $$;
create function private.gym_is_open(gym uuid) returns boolean
language sql stable security definer set search_path = '' as $$ select coalesce((select verified from public.gyms where id = gym), false) $$;
revoke all on function private.new_code(), private.gym_role(uuid), private.is_gym_member(uuid), private.gym_is_open(uuid) from public;
grant execute on function private.gym_role(uuid), private.is_gym_member(uuid), private.gym_is_open(uuid) to authenticated;
-- La necesita quien da de alta a un socio: es el valor por defecto de su código
grant execute on function private.new_code() to authenticated;

alter table public.gyms enable row level security;
alter table public.gym_staff enable row level security;
alter table public.gym_members enable row level security;
alter table public.gym_posts enable row level security;
alter table public.gym_shares enable row level security;
revoke all on public.gyms, public.gym_staff, public.gym_members, public.gym_posts, public.gym_shares from anon, authenticated;
grant all on public.gyms, public.gym_staff, public.gym_members, public.gym_posts, public.gym_shares to service_role;

-- Ni quién lo creó ni si está comprobado se cambian desde la app
grant select on public.gyms to authenticated;
grant update (name, city, about, address, phone, website, hours, color, logo_url) on public.gyms to authenticated;
create policy "Los comprobados, el propio y el de uno" on public.gyms for select to authenticated
    using (verified or (select private.gym_role(id)) is not null or (select private.is_gym_member(id)));
create policy "Lo cambia quien lo lleva" on public.gyms for update to authenticated
    using ((select private.gym_role(id)) = 'owner') with check ((select private.gym_role(id)) = 'owner');

grant select on public.gym_staff to authenticated;
create policy "El equipo se ve entre sí" on public.gym_staff for select to authenticated using (user_id = (select auth.uid()) or (select private.gym_role(gym_id)) is not null);

grant select on public.gym_members to authenticated;
grant insert (gym_id, name, plan, started_on, expires_on, paused) on public.gym_members to authenticated;
grant update (name, plan, started_on, expires_on, paused) on public.gym_members to authenticated;
grant delete on public.gym_members to authenticated;
create policy "La propia, y las de su gimnasio" on public.gym_members for select to authenticated using (user_id = (select auth.uid()) or (select private.gym_role(gym_id)) in ('owner', 'desk'));
create policy "Altas" on public.gym_members for insert to authenticated with check ((select private.gym_role(gym_id)) in ('owner', 'desk'));
create policy "Cambios" on public.gym_members for update to authenticated using ((select private.gym_role(gym_id)) in ('owner', 'desk')) with check ((select private.gym_role(gym_id)) in ('owner', 'desk'));
create policy "Bajas" on public.gym_members for delete to authenticated using ((select private.gym_role(gym_id)) in ('owner', 'desk'));

grant select, delete on public.gym_posts to authenticated;
grant insert (gym_id, kind, title, body, starts_at, ends_at, members_only) on public.gym_posts to authenticated;
grant update (kind, title, body, starts_at, ends_at, members_only) on public.gym_posts to authenticated;
create policy "Lo publicado" on public.gym_posts for select to authenticated
    using ((select private.gym_role(gym_id)) is not null or (select private.is_gym_member(gym_id)) or (not members_only and (select private.gym_is_open(gym_id))));
create policy "Publicar" on public.gym_posts for insert to authenticated with check ((select private.gym_role(gym_id)) in ('owner', 'desk'));
create policy "Corregir" on public.gym_posts for update to authenticated using ((select private.gym_role(gym_id)) in ('owner', 'desk')) with check ((select private.gym_role(gym_id)) in ('owner', 'desk'));
create policy "Quitar" on public.gym_posts for delete to authenticated using ((select private.gym_role(gym_id)) in ('owner', 'desk'));

grant select, delete on public.gym_shares to authenticated;
grant insert (gym_id, user_id, name, summary), update (name, summary) on public.gym_shares to authenticated;
create policy "Lo mío y lo que me enseñan" on public.gym_shares for select to authenticated using (user_id = (select auth.uid()) or (select private.gym_role(gym_id)) in ('owner', 'coach'));
create policy "Solo a donde soy socio" on public.gym_shares for insert to authenticated with check (user_id = (select auth.uid()) and (select private.is_gym_member(gym_id)));
create policy "Ponerlo al día" on public.gym_shares for update to authenticated using (user_id = (select auth.uid())) with check (user_id = (select auth.uid()) and (select private.is_gym_member(gym_id)));
create policy "Dejar de enseñarlo" on public.gym_shares for delete to authenticated using (user_id = (select auth.uid()));

-- ── Lo que hace el servidor solo ────────────────────────────────────────────
create function private.touch_gym() returns trigger
language plpgsql set search_path = '' as $$ begin new.updated_at := now(); return new; end $$;
revoke all on function private.touch_gym() from public;
create trigger gyms_touch before update on public.gyms for each row execute function private.touch_gym();
create trigger gym_members_touch before update on public.gym_members for each row execute function private.touch_gym();
create trigger gym_shares_touch before insert or update on public.gym_shares for each row execute function private.touch_gym();

-- Un aviso suena en el teléfono de la gente: tres por semana, y no más
create function private.check_gym_post() returns trigger
language plpgsql security definer set search_path = '' as $$
begin
    if tg_op = 'INSERT' then new.created_by := (select auth.uid()); end if;
    if new.kind = 'notice' and (tg_op = 'INSERT' or old.kind <> 'notice') then
        perform pg_advisory_xact_lock(hashtextextended(new.gym_id::text, 7));
        if (select count(*) from public.gym_posts where gym_id = new.gym_id and kind = 'notice' and id <> new.id and created_at > now() - interval '7 days') >= 3 then
            raise exception 'too_many_notices' using errcode = 'P0001';
        end if;
    end if;
    return new;
end $$;
revoke all on function private.check_gym_post() from public;
create trigger gym_posts_check before insert or update on public.gym_posts for each row execute function private.check_gym_post();

-- ── Las llamadas ────────────────────────────────────────────────────────────
-- Abrir un gimnasio: queda sin comprobar, y quien lo abre es su dueño
create function private.create_gym(gym_name text, gym_city text) returns uuid
language plpgsql security definer set search_path = '' as $$
declare me uuid := (select auth.uid()); made uuid;
begin
    if me is null then raise exception 'not_signed_in' using errcode = '42501'; end if;
    perform pg_advisory_xact_lock(hashtextextended(me::text, 8));
    if (select count(*) from public.gyms g where g.created_by = me) >= 3 then raise exception 'too_many_gyms' using errcode = 'P0001'; end if;
    insert into public.gyms (name, city, created_by) values (trim(gym_name), nullif(trim(gym_city), ''), me) returning id into made;
    insert into public.gym_staff (gym_id, user_id, role) values (made, me, 'owner');
    return made;
end $$;
create function public.create_gym(gym_name text, gym_city text) returns uuid
language sql volatile security invoker set search_path = '' as $$ select private.create_gym(gym_name, gym_city) $$;

-- El código vale una vez: une la membresía con la cuenta de quien lo lee
create function private.join_gym(code text) returns uuid
language plpgsql security definer set search_path = '' as $$
declare me uuid := (select auth.uid()); found public.gym_members;
begin
    if me is null then raise exception 'not_signed_in' using errcode = '42501'; end if;
    select * into found from public.gym_members m where m.join_code = upper(regexp_replace(code, '[^A-Za-z0-9]', '', 'g')) and m.user_id is null for update;
    if found.id is null then raise exception 'unknown_code' using errcode = 'P0002'; end if;
    -- Si ya era socio con otra ficha, se queda con la nueva
    update public.gym_members m set user_id = null where m.gym_id = found.gym_id and m.user_id = me;
    update public.gym_members m set user_id = me, join_code = null where m.id = found.id;
    return found.gym_id;
end $$;
create function public.join_gym(code text) returns uuid
language sql volatile security invoker set search_path = '' as $$ select private.join_gym(code) $$;

-- Irse: el gimnasio conserva su ficha y deja de ver todo lo demás
create function private.leave_gym(gym uuid) returns void
language plpgsql security definer set search_path = '' as $$
declare me uuid := (select auth.uid());
begin
    if me is null then raise exception 'not_signed_in' using errcode = '42501'; end if;
    delete from public.gym_shares s where s.gym_id = gym and s.user_id = me;
    update public.gym_members m set user_id = null, join_code = private.new_code() where m.gym_id = gym and m.user_id = me;
end $$;
create function public.leave_gym(gym uuid) returns void
language sql volatile security invoker set search_path = '' as $$ select private.leave_gym(gym) $$;

-- Al equipo entra quien ya es socio con cuenta, y lo decide quien es dueño
create function private.set_gym_role(member uuid, new_role text) returns void
language plpgsql security definer set search_path = '' as $$
declare found public.gym_members;
begin
    select * into found from public.gym_members m where m.id = member;
    if found.id is null or private.gym_role(found.gym_id) is distinct from 'owner' then raise exception 'not_allowed' using errcode = '42501'; end if;
    if found.user_id is null then raise exception 'no_account' using errcode = 'P0001'; end if;
    if found.user_id = (select auth.uid()) then raise exception 'not_yourself' using errcode = 'P0001'; end if;
    if new_role is null then delete from public.gym_staff s where s.gym_id = found.gym_id and s.user_id = found.user_id;
    else insert into public.gym_staff (gym_id, user_id, role) values (found.gym_id, found.user_id, new_role) on conflict (gym_id, user_id) do update set role = excluded.role;
    end if;
end $$;
create function public.set_gym_role(member uuid, new_role text) returns void
language sql volatile security invoker set search_path = '' as $$ select private.set_gym_role(member, new_role) $$;

-- Todo lo de mis gimnasios de una vez: el teléfono lo guarda y lo lee sin conexión
create function public.my_gyms() returns jsonb
language sql stable security invoker set search_path = '' as $$
    select coalesce(jsonb_agg(jsonb_build_object(
        'gym', to_jsonb(g) - 'created_by',
        'role', (select s.role from public.gym_staff s where s.gym_id = g.id and s.user_id = (select auth.uid())),
        'membership', (select to_jsonb(m) - 'join_code' from public.gym_members m where m.gym_id = g.id and m.user_id = (select auth.uid())),
        'shares', exists (select 1 from public.gym_shares h where h.gym_id = g.id and h.user_id = (select auth.uid())),
        'posts', (select coalesce(jsonb_agg(to_jsonb(p) - 'created_by' order by p.created_at desc), '[]') from (
            select * from public.gym_posts q where q.gym_id = g.id and (q.kind <> 'event' or coalesce(q.ends_at, q.starts_at) > now() - interval '1 day') order by q.created_at desc limit 40) p)
    ) order by g.name), '[]')
    from public.gyms g
    where exists (select 1 from public.gym_staff s where s.gym_id = g.id and s.user_id = (select auth.uid()))
       or exists (select 1 from public.gym_members m where m.gym_id = g.id and m.user_id = (select auth.uid()))
$$;

revoke all on function private.create_gym(text, text), private.join_gym(text), private.leave_gym(uuid), private.set_gym_role(uuid, text) from public;
revoke all on function public.create_gym(text, text), public.join_gym(text), public.leave_gym(uuid), public.set_gym_role(uuid, text), public.my_gyms() from public, anon;
grant execute on function private.create_gym(text, text), private.join_gym(text), private.leave_gym(uuid), private.set_gym_role(uuid, text) to authenticated;
grant execute on function public.create_gym(text, text), public.join_gym(text), public.leave_gym(uuid), public.set_gym_role(uuid, text), public.my_gyms() to authenticated;
