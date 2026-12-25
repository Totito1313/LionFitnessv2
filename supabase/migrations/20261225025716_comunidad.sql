-- Comunidad: lo que cada quien cuenta a sus amigos o a su gimnasio. Nadie está dentro hasta que entra, y nada se cuenta solo.

-- La cara de cada quien. No es el perfil: ni el correo, ni el peso, ni nada de lo que la app sabe de la persona
create table public.people (
    user_id uuid primary key references auth.users (id) on delete cascade,
    name text not null check (char_length(trim(name)) between 2 and 40),
    color text check (color ~ '^[0-9A-Fa-f]{6}$'),
    friend_code text not null unique default private.new_code(),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

-- Una amistad es de los dos: se guarda una vez, siempre en el mismo orden
create table public.friendships (
    a uuid not null references public.people (user_id) on delete cascade,
    b uuid not null references public.people (user_id) on delete cascade,
    created_at timestamptz not null default now(),
    primary key (a, b), check (a < b)
);
create index friendships_b on public.friendships (b);

create table public.blocks (
    blocker uuid not null references public.people (user_id) on delete cascade,
    blocked uuid not null references auth.users (id) on delete cascade,
    created_at timestamptz not null default now(),
    primary key (blocker, blocked), check (blocker <> blocked)
);
create index blocks_blocked on public.blocks (blocked);

-- Sin gimnasio, lo ven los amigos; con él, quien es de ese gimnasio
create table public.posts (
    id uuid primary key default gen_random_uuid(),
    author uuid not null references public.people (user_id) on delete cascade,
    gym_id uuid references public.gyms (id) on delete cascade,
    kind text not null check (kind in ('text', 'workout', 'record', 'routine', 'badge')),
    body text check (char_length(body) <= 600),
    data jsonb check (data is null or (jsonb_typeof(data) = 'object' and pg_column_size(data) <= 12288)),
    hidden boolean not null default false,
    created_at timestamptz not null default now(),
    check (case when kind = 'text' then char_length(trim(body)) > 0 else data is not null end)
);
create index posts_author on public.posts (author, created_at desc);
create index posts_gym on public.posts (gym_id, created_at desc) where gym_id is not null;

create table public.post_roars (
    post_id uuid not null references public.posts (id) on delete cascade,
    user_id uuid not null references public.people (user_id) on delete cascade,
    created_at timestamptz not null default now(),
    primary key (post_id, user_id)
);
create index post_roars_user on public.post_roars (user_id);

create table public.post_comments (
    id uuid primary key default gen_random_uuid(),
    post_id uuid not null references public.posts (id) on delete cascade,
    author uuid not null references public.people (user_id) on delete cascade,
    body text not null check (char_length(trim(body)) between 1 and 400),
    hidden boolean not null default false,
    created_at timestamptz not null default now()
);
create index post_comments_post on public.post_comments (post_id, created_at);
create index post_comments_author on public.post_comments (author);

create table public.reports (
    id uuid primary key default gen_random_uuid(),
    reporter uuid not null references public.people (user_id) on delete cascade,
    post_id uuid references public.posts (id) on delete cascade,
    comment_id uuid references public.post_comments (id) on delete cascade,
    reason text not null check (reason in ('spam', 'abuse', 'nudity', 'danger', 'other')),
    created_at timestamptz not null default now(),
    check (num_nonnulls(post_id, comment_id) = 1), unique (reporter, post_id), unique (reporter, comment_id)
);
create index reports_post on public.reports (post_id);
create index reports_comment on public.reports (comment_id);

-- ── Quién ve qué ────────────────────────────────────────────────────────────
create function private.is_person() returns boolean
language sql stable security definer set search_path = '' as $$ select exists (select 1 from public.people where user_id = (select auth.uid())) $$;
create function private.are_friends(who uuid) returns boolean
language sql stable security definer set search_path = '' as $$ select exists (select 1 from public.friendships where a = least(who, (select auth.uid())) and b = greatest(who, (select auth.uid()))) $$;
-- En cualquiera de los dos sentidos: quien bloquea tampoco es visto
create function private.is_blocked(who uuid) returns boolean
language sql stable security definer set search_path = '' as $$ select exists (select 1 from public.blocks where (blocker = who and blocked = (select auth.uid())) or (blocker = (select auth.uid()) and blocked = who)) $$;
create function private.is_of_gym(gym uuid) returns boolean
language sql stable security definer set search_path = '' as $$ select private.is_gym_member(gym) or private.gym_role(gym) is not null $$;
create function private.sees_post(post uuid) returns boolean
language sql stable security definer set search_path = '' as $$
    select exists (select 1 from public.posts p where p.id = post and (p.author = (select auth.uid())
        or (not p.hidden and not private.is_blocked(p.author) and case when p.gym_id is null then private.are_friends(p.author) else private.is_of_gym(p.gym_id) end)))
$$;
revoke all on function private.is_person(), private.are_friends(uuid), private.is_blocked(uuid), private.is_of_gym(uuid), private.sees_post(uuid) from public;
grant execute on function private.is_person(), private.are_friends(uuid), private.is_blocked(uuid), private.is_of_gym(uuid), private.sees_post(uuid) to authenticated;

alter table public.people enable row level security;
alter table public.friendships enable row level security;
alter table public.blocks enable row level security;
alter table public.posts enable row level security;
alter table public.post_roars enable row level security;
alter table public.post_comments enable row level security;
alter table public.reports enable row level security;
revoke all on public.people, public.friendships, public.blocks, public.posts, public.post_roars, public.post_comments, public.reports from anon, authenticated;
grant all on public.people, public.friendships, public.blocks, public.posts, public.post_roars, public.post_comments, public.reports to service_role;

-- El código de amistad no se lee de la tabla: solo lo da my_community(), y solo el propio
grant select (user_id, name, color, created_at), delete on public.people to authenticated;
grant insert (user_id, name, color), update (name, color) on public.people to authenticated;
create policy "Uno mismo y sus amigos" on public.people for select to authenticated using (user_id = (select auth.uid()) or (private.are_friends(user_id) and not private.is_blocked(user_id)));
create policy "Entrar" on public.people for insert to authenticated with check (user_id = (select auth.uid()));
create policy "Cambiar lo propio" on public.people for update to authenticated using (user_id = (select auth.uid())) with check (user_id = (select auth.uid()));
create policy "Salir" on public.people for delete to authenticated using (user_id = (select auth.uid()));

grant select on public.friendships, public.blocks to authenticated;
create policy "Las propias" on public.friendships for select to authenticated using ((select auth.uid()) in (a, b));
create policy "Los propios" on public.blocks for select to authenticated using (blocker = (select auth.uid()));

grant select, delete on public.posts to authenticated;
grant insert (author, gym_id, kind, body, data) on public.posts to authenticated;
create policy "Lo que toca ver" on public.posts for select to authenticated using (author = (select auth.uid()) or private.sees_post(id));
create policy "Contar algo" on public.posts for insert to authenticated with check (author = (select auth.uid()) and (select private.is_person()) and (gym_id is null or private.is_of_gym(gym_id)));
-- Quien lleva el gimnasio puede quitar lo que se publica en él
create policy "Quitar lo propio, o lo de mi gimnasio" on public.posts for delete to authenticated using (author = (select auth.uid()) or (gym_id is not null and private.gym_role(gym_id) in ('owner', 'desk')));

grant select, delete on public.post_roars to authenticated;
grant insert (post_id, user_id) on public.post_roars to authenticated;
create policy "Los de lo que veo" on public.post_roars for select to authenticated using (private.sees_post(post_id));
create policy "Rugir" on public.post_roars for insert to authenticated with check (user_id = (select auth.uid()) and private.sees_post(post_id));
create policy "Dejar de rugir" on public.post_roars for delete to authenticated using (user_id = (select auth.uid()));

grant select, delete on public.post_comments to authenticated;
grant insert (post_id, author, body) on public.post_comments to authenticated;
create policy "Los de lo que veo" on public.post_comments for select to authenticated using (author = (select auth.uid()) or (not hidden and private.sees_post(post_id) and not private.is_blocked(author)));
create policy "Contestar" on public.post_comments for insert to authenticated with check (author = (select auth.uid()) and (select private.is_person()) and private.sees_post(post_id));
create policy "Quitar el propio, o los de lo mío" on public.post_comments for delete to authenticated using (
    author = (select auth.uid()) or exists (select 1 from public.posts p where p.id = post_id and (p.author = (select auth.uid()) or (p.gym_id is not null and private.gym_role(p.gym_id) in ('owner', 'desk')))));

-- Una denuncia no se puede leer ni retirar desde la app
grant insert (reporter, post_id, comment_id, reason) on public.reports to authenticated;
create policy "Denunciar lo que veo" on public.reports for insert to authenticated with check (
    reporter = (select auth.uid()) and private.sees_post(coalesce(post_id, (select c.post_id from public.post_comments c where c.id = comment_id))));

-- ── Lo que hace el servidor solo ────────────────────────────────────────────
create trigger people_touch before update on public.people for each row execute function private.touch_gym();

-- Topes por día: de sobra para una persona, y poco para una máquina
create function private.check_talk() returns trigger
language plpgsql security definer set search_path = '' as $$
declare made int;
begin
    perform pg_advisory_xact_lock(hashtextextended(new.author::text, 9));
    if tg_table_name = 'posts' then select count(*) into made from public.posts where author = new.author and created_at > now() - interval '1 day';
    else select count(*) into made from public.post_comments where author = new.author and created_at > now() - interval '1 day'; end if;
    if made >= (case when tg_table_name = 'posts' then 20 else 150 end) then raise exception 'too_much_talk' using errcode = 'P0001'; end if;
    return new;
end $$;
revoke all on function private.check_talk() from public;
create trigger posts_check before insert on public.posts for each row execute function private.check_talk();
create trigger post_comments_check before insert on public.post_comments for each row execute function private.check_talk();

-- Con tres denuncias de personas distintas deja de verse hasta que alguien lo mire
create function private.hide_reported() returns trigger
language plpgsql security definer set search_path = '' as $$
begin
    if new.post_id is not null and (select count(*) from public.reports where post_id = new.post_id) >= 3 then update public.posts set hidden = true where id = new.post_id; end if;
    if new.comment_id is not null and (select count(*) from public.reports where comment_id = new.comment_id) >= 3 then update public.post_comments set hidden = true where id = new.comment_id; end if;
    return null;
end $$;
revoke all on function private.hide_reported() from public;
create trigger reports_hide after insert on public.reports for each row execute function private.hide_reported();

-- ── Las llamadas ────────────────────────────────────────────────────────────
-- Quien da su código ya dice que sí: con él la amistad queda hecha
create function private.add_friend(code text) returns text
language plpgsql security definer set search_path = '' as $$
declare me uuid := (select auth.uid()); found public.people;
begin
    if me is null or not private.is_person() then raise exception 'not_in_community' using errcode = '42501'; end if;
    select * into found from public.people p where p.friend_code = upper(regexp_replace(code, '[^A-Za-z0-9]', '', 'g'));
    if found.user_id is null or private.is_blocked(found.user_id) then raise exception 'unknown_code' using errcode = 'P0002'; end if;
    if found.user_id = me then raise exception 'yourself' using errcode = 'P0001'; end if;
    if (select count(*) from public.friendships f where me in (f.a, f.b)) >= 500 then raise exception 'too_many_friends' using errcode = 'P0001'; end if;
    insert into public.friendships (a, b) values (least(me, found.user_id), greatest(me, found.user_id)) on conflict do nothing;
    return found.name;
end $$;
create function public.add_friend(code text) returns text
language sql volatile security invoker set search_path = '' as $$ select private.add_friend(code) $$;

create function private.remove_friend(who uuid, block boolean) returns void
language plpgsql security definer set search_path = '' as $$
declare me uuid := (select auth.uid());
begin
    if me is null or not private.is_person() then raise exception 'not_in_community' using errcode = '42501'; end if;
    delete from public.friendships f where f.a = least(me, who) and f.b = greatest(me, who);
    if block and who <> me then insert into public.blocks (blocker, blocked) values (me, who) on conflict do nothing; end if;
end $$;
create function public.remove_friend(who uuid, block boolean default false) returns void
language sql volatile security invoker set search_path = '' as $$ select private.remove_friend(who, block) $$;

create function private.unblock(who uuid) returns void
language sql volatile security definer set search_path = '' as $$ delete from public.blocks where blocker = (select auth.uid()) and blocked = who $$;
create function public.unblock(who uuid) returns void
language sql volatile security invoker set search_path = '' as $$ select private.unblock(who) $$;

-- Otro código: el viejo deja de valer, y los amigos se quedan
create function private.new_friend_code() returns text
language sql volatile security definer set search_path = '' as $$ update public.people set friend_code = private.new_code() where user_id = (select auth.uid()) returning friend_code $$;
create function public.new_friend_code() returns text
language sql volatile security invoker set search_path = '' as $$ select private.new_friend_code() $$;

-- Quién soy aquí, mis amigos y a quién bloqueé. Null si aún no he entrado
create function private.my_community() returns jsonb
language sql stable security definer set search_path = '' as $$
    select jsonb_build_object('id', p.user_id, 'name', p.name, 'color', p.color, 'code', p.friend_code,
        'friends', (select coalesce(jsonb_agg(jsonb_build_object('id', o.user_id, 'name', o.name, 'color', o.color) order by o.name), '[]') from public.friendships f
            join public.people o on o.user_id = case when f.a = p.user_id then f.b else f.a end where p.user_id in (f.a, f.b)),
        'blocked', (select coalesce(jsonb_agg(jsonb_build_object('id', b.blocked, 'name', coalesce(o.name, '?'), 'color', o.color)), '[]') from public.blocks b left join public.people o on o.user_id = b.blocked where b.blocker = p.user_id))
    from public.people p where p.user_id = (select auth.uid())
$$;
create function public.my_community() returns jsonb
language sql stable security invoker set search_path = '' as $$ select private.my_community() $$;

-- Lo que hay que ver, de lo más nuevo a lo más viejo: lo de los amigos, lo de la gente del gimnasio y lo que publica el gimnasio.
-- Mira las tablas saltándose los permisos por fila porque necesita el nombre de gente que no es amiga: por eso repite aquí las mismas condiciones
create function private.community_feed(before timestamptz, how_many int) returns jsonb
language sql stable security definer set search_path = '' as $$
    with me as (select (select auth.uid()) as id),
    mine as (select m.gym_id from public.gym_members m, me where m.user_id = me.id union select s.gym_id from public.gym_staff s, me where s.user_id = me.id),
    friends as (select case when f.a = me.id then f.b else f.a end as id from public.friendships f, me where me.id in (f.a, f.b)),
    bad as (select b.blocked as id from public.blocks b, me where b.blocker = me.id union select b.blocker from public.blocks b, me where b.blocked = me.id),
    said as (
        select p.created_at as at, jsonb_build_object('id', p.id, 'from', 'person', 'at', p.created_at, 'kind', p.kind, 'body', p.body, 'data', p.data,
            'author', jsonb_build_object('id', a.user_id, 'name', a.name, 'color', a.color), 'gym', case when g.id is not null then jsonb_build_object('id', g.id, 'name', g.name, 'color', g.color) end,
            'roars', (select count(*) from public.post_roars r where r.post_id = p.id), 'roared', exists (select 1 from public.post_roars r, me where r.post_id = p.id and r.user_id = me.id),
            'comments', (select count(*) from public.post_comments c where c.post_id = p.id and not c.hidden and c.author not in (select id from bad)),
            'mine', p.author = me.id, 'removable', p.author = me.id or (p.gym_id is not null and exists (select 1 from public.gym_staff s where s.gym_id = p.gym_id and s.user_id = me.id and s.role in ('owner', 'desk')))) as item
        from me, public.posts p join public.people a on a.user_id = p.author left join public.gyms g on g.id = p.gym_id
        where p.created_at < before and (p.author = me.id or (not p.hidden and p.author not in (select id from bad)
            and case when p.gym_id is null then p.author in (select id from friends) else p.gym_id in (select gym_id from mine) end))
        order by p.created_at desc limit least(how_many, 50)
    ),
    told as (
        select q.created_at as at, jsonb_build_object('id', q.id, 'from', 'gym', 'at', q.created_at, 'kind', q.kind, 'title', q.title, 'body', q.body, 'starts_at', q.starts_at,
            'gym', jsonb_build_object('id', g.id, 'name', g.name, 'color', g.color)) as item
        from public.gym_posts q join public.gyms g on g.id = q.gym_id
        where q.created_at < before and q.gym_id in (select gym_id from mine) order by q.created_at desc limit least(how_many, 50)
    )
    select coalesce(jsonb_agg(item order by at desc), '[]') from (select * from (select * from said union all select * from told) every order by at desc limit least(how_many, 50)) page
$$;
create function public.community_feed(before timestamptz default now(), how_many int default 30) returns jsonb
language sql stable security invoker set search_path = '' as $$ select private.community_feed(before, how_many) $$;

create function private.post_talk(post uuid) returns jsonb
language sql stable security definer set search_path = '' as $$
    select coalesce(jsonb_agg(jsonb_build_object('id', c.id, 'at', c.created_at, 'body', c.body, 'author', jsonb_build_object('id', a.user_id, 'name', a.name, 'color', a.color),
        'mine', c.author = (select auth.uid()), 'removable', c.author = (select auth.uid()) or p.author = (select auth.uid()) or (p.gym_id is not null and private.gym_role(p.gym_id) in ('owner', 'desk'))) order by c.created_at), '[]')
    from public.post_comments c join public.people a on a.user_id = c.author join public.posts p on p.id = c.post_id
    where c.post_id = post and private.sees_post(post) and (c.author = (select auth.uid()) or (not c.hidden and not private.is_blocked(c.author)))
$$;
create function public.post_talk(post uuid) returns jsonb
language sql stable security invoker set search_path = '' as $$ select private.post_talk(post) $$;

revoke all on function private.add_friend(text), private.remove_friend(uuid, boolean), private.unblock(uuid), private.new_friend_code(), private.my_community(), private.community_feed(timestamptz, int), private.post_talk(uuid) from public;
revoke all on function public.add_friend(text), public.remove_friend(uuid, boolean), public.unblock(uuid), public.new_friend_code(), public.my_community(), public.community_feed(timestamptz, int), public.post_talk(uuid) from public, anon;
grant execute on function private.add_friend(text), private.remove_friend(uuid, boolean), private.unblock(uuid), private.new_friend_code(), private.my_community(), private.community_feed(timestamptz, int), private.post_talk(uuid) to authenticated;
grant execute on function public.add_friend(text), public.remove_friend(uuid, boolean), public.unblock(uuid), public.new_friend_code(), public.my_community(), public.community_feed(timestamptz, int), public.post_talk(uuid) to authenticated;
