-- Retos en grupo: con los amigos, o los de un gimnasio. Quien se apunta enseña un solo número, el de ese reto, y a quien está en él.
create table public.challenges (
    id uuid primary key default gen_random_uuid(),
    author uuid not null references public.people (user_id) on delete cascade,
    gym_id uuid references public.gyms (id) on delete cascade,
    title text not null check (char_length(trim(title)) between 2 and 60),
    metric text not null check (metric in ('days', 'kilos', 'minutes')),
    -- Con meta, se junta entre todos. Sin ella, gana quien más lejos llegue
    goal int check (goal between 1 and 100000000),
    starts_on date not null,
    ends_on date not null,
    hidden boolean not null default false,
    created_at timestamptz not null default now(),
    check (ends_on between starts_on and starts_on + 92)
);
create index challenges_author on public.challenges (author, ends_on);
create index challenges_gym on public.challenges (gym_id, ends_on) where gym_id is not null;

create table public.challenge_people (
    challenge_id uuid not null references public.challenges (id) on delete cascade,
    user_id uuid not null references public.people (user_id) on delete cascade,
    value int not null default 0 check (value between 0 and 20000000),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    primary key (challenge_id, user_id)
);
create index challenge_people_user on public.challenge_people (user_id);

-- Sin permisos por fila a propósito: solo se llega a ellas por las llamadas de abajo, que comprueban quién pregunta
alter table public.challenges enable row level security;
alter table public.challenge_people enable row level security;
revoke all on public.challenges, public.challenge_people from anon, authenticated;
grant all on public.challenges, public.challenge_people to service_role;

alter table public.reports add column challenge_id uuid references public.challenges (id) on delete cascade;
alter table public.reports drop constraint reports_check;
alter table public.reports add constraint reports_one_thing check (num_nonnulls(post_id, comment_id, challenge_id) = 1);
alter table public.reports add constraint reports_challenge_once unique (reporter, challenge_id);
create index reports_challenge on public.reports (challenge_id);

create function private.sees_challenge(challenge uuid) returns boolean
language sql stable security definer set search_path = '' as $$
    select exists (select 1 from public.challenges c where c.id = challenge and (c.author = (select auth.uid()) or (not c.hidden and not private.is_blocked(c.author)
        and case when c.gym_id is not null then private.is_of_gym(c.gym_id)
            else private.are_friends(c.author) or exists (select 1 from public.challenge_people p where p.challenge_id = c.id and p.user_id = (select auth.uid())) end)))
$$;

-- Los que hay y los que acabaron hace menos de una semana. De cada uno, quién va por delante
create function private.my_challenges() returns jsonb
language sql stable security definer set search_path = '' as $$
    with me as (select (select auth.uid()) as id),
    seen as (select c.* from public.challenges c, me where me.id is not null and c.ends_on >= current_date - 7 and private.sees_challenge(c.id) order by c.ends_on, c.created_at limit 40),
    ranked as (
        select p.challenge_id, p.user_id, p.value, a.name, a.color, row_number() over (partition by p.challenge_id order by p.value desc, p.created_at, p.user_id) as place
        from public.challenge_people p join seen s on s.id = p.challenge_id join public.people a on a.user_id = p.user_id where not private.is_blocked(p.user_id)
    )
    select coalesce(jsonb_agg(jsonb_build_object(
        'id', s.id, 'title', s.title, 'metric', s.metric, 'goal', s.goal, 'starts', s.starts_on, 'ends', s.ends_on, 'mine', s.author = me.id,
        'author', jsonb_build_object('id', a.user_id, 'name', a.name, 'color', a.color), 'gym', case when g.id is not null then jsonb_build_object('id', g.id, 'name', g.name, 'color', g.color) end,
        'removable', s.author = me.id or (s.gym_id is not null and private.gym_role(s.gym_id) in ('owner', 'desk')),
        'joined', exists (select 1 from public.challenge_people p where p.challenge_id = s.id and p.user_id = me.id),
        'people', (select count(*) from public.challenge_people p where p.challenge_id = s.id), 'total', (select coalesce(sum(p.value), 0) from public.challenge_people p where p.challenge_id = s.id),
        'top', (select coalesce(jsonb_agg(jsonb_build_object('id', r.user_id, 'name', r.name, 'color', r.color, 'value', r.value, 'place', r.place, 'mine', r.user_id = me.id) order by r.place), '[]')
            from ranked r where r.challenge_id = s.id and (r.place <= 30 or r.user_id = me.id))
    ) order by s.ends_on, s.created_at), '[]')
    from seen s join public.people a on a.user_id = s.author left join public.gyms g on g.id = s.gym_id, me
$$;

-- Quien lo crea ya está dentro. El de un gimnasio lo pone quien lo lleva
create function private.create_challenge(title text, metric text, goal int, starts date, ends date, gym uuid) returns uuid
language plpgsql security definer set search_path = '' as $$
declare me uuid := (select auth.uid()); made uuid;
begin
    if me is null or not private.is_person() then raise exception 'not_in_community' using errcode = '42501'; end if;
    if gym is not null and private.gym_role(gym) is null then raise exception 'not_allowed' using errcode = '42501'; end if;
    -- Un día de más por cada lado: el servidor va en hora universal y el teléfono, en la suya
    if starts < current_date - 1 or starts > current_date + 31 then raise exception 'bad_dates' using errcode = 'P0001'; end if;
    perform pg_advisory_xact_lock(hashtextextended(me::text, 10));
    if (select count(*) from public.challenges c where c.author = me and c.ends_on >= current_date) >= 5
        or (select count(*) from public.challenges c where c.author = me and c.created_at > now() - interval '1 day') >= 10 then raise exception 'too_much_talk' using errcode = 'P0001'; end if;
    insert into public.challenges (author, gym_id, title, metric, goal, starts_on, ends_on) values (me, gym, trim(title), metric, goal, starts, ends) returning id into made;
    insert into public.challenge_people (challenge_id, user_id) values (made, me);
    return made;
end $$;

create function private.join_challenge(challenge uuid, joining boolean) returns void
language plpgsql security definer set search_path = '' as $$
declare me uuid := (select auth.uid());
begin
    if me is null or not private.is_person() then raise exception 'not_in_community' using errcode = '42501'; end if;
    if not joining then delete from public.challenge_people p where p.challenge_id = challenge and p.user_id = me; return; end if;
    if not private.sees_challenge(challenge) then raise exception 'not_allowed' using errcode = '42501'; end if;
    perform 1 from public.challenges c where c.id = challenge and c.ends_on >= current_date - 1 for update;
    if not found then raise exception 'challenge_over' using errcode = 'P0001'; end if;
    if (select count(*) from public.challenge_people p where p.challenge_id = challenge) >= 500 then raise exception 'too_many_people' using errcode = 'P0001'; end if;
    insert into public.challenge_people (challenge_id, user_id) values (challenge, me) on conflict do nothing;
end $$;

-- El número lo lleva cada teléfono, que es quien sabe lo entrenado. Dos días después del final ya no se mueve
create function private.tell_challenge(challenge uuid, reached int) returns void
language sql volatile security definer set search_path = '' as $$
    update public.challenge_people p set value = least(greatest(reached, 0), 20000000), updated_at = now()
    from public.challenges c where p.challenge_id = challenge and p.user_id = (select auth.uid()) and c.id = p.challenge_id and current_date between c.starts_on - 1 and c.ends_on + 2
$$;

create function private.delete_challenge(challenge uuid) returns void
language sql volatile security definer set search_path = '' as $$
    delete from public.challenges c where c.id = challenge and (c.author = (select auth.uid()) or (c.gym_id is not null and private.gym_role(c.gym_id) in ('owner', 'desk')))
$$;

create function private.report_challenge(challenge uuid, why text) returns void
language plpgsql security definer set search_path = '' as $$
begin
    if not private.is_person() or not private.sees_challenge(challenge) then raise exception 'not_allowed' using errcode = '42501'; end if;
    insert into public.reports (reporter, challenge_id, reason) values ((select auth.uid()), challenge, why) on conflict do nothing;
    if (select count(*) from public.reports r where r.challenge_id = challenge) >= 3 then update public.challenges c set hidden = true where c.id = challenge; end if;
end $$;

create function public.my_challenges() returns jsonb language sql stable security invoker set search_path = '' as $$ select private.my_challenges() $$;
create function public.create_challenge(title text, metric text, goal int, starts date, ends date, gym uuid default null) returns uuid language sql volatile security invoker set search_path = '' as $$ select private.create_challenge(title, metric, goal, starts, ends, gym) $$;
create function public.join_challenge(challenge uuid, joining boolean) returns void language sql volatile security invoker set search_path = '' as $$ select private.join_challenge(challenge, joining) $$;
create function public.tell_challenge(challenge uuid, reached int) returns void language sql volatile security invoker set search_path = '' as $$ select private.tell_challenge(challenge, reached) $$;
create function public.delete_challenge(challenge uuid) returns void language sql volatile security invoker set search_path = '' as $$ select private.delete_challenge(challenge) $$;
create function public.report_challenge(challenge uuid, why text) returns void language sql volatile security invoker set search_path = '' as $$ select private.report_challenge(challenge, why) $$;

-- Se añade a lo de antes: quien se apunta a un reto mío, y el final de los míos
create or replace function private.community_news(since timestamptz) returns jsonb
language sql stable security definer set search_path = '' as $$
    with me as (select (select auth.uid()) as id),
    mine as (select p.id, p.kind, left(coalesce(p.data ->> 'name', p.data ->> 'exercise', p.data -> 'routine' ->> 'name', p.body), 80) as title from public.posts p, me where p.author = me.id and p.created_at > now() - interval '60 days'),
    news as (
        select c.created_at as at, jsonb_build_object('kind', 'comment', 'at', c.created_at, 'post', m.id, 'title', m.title, 'who', a.name, 'text', left(c.body, 160), 'many', 1) as item
        from public.post_comments c join mine m on m.id = c.post_id join public.people a on a.user_id = c.author, me where c.author <> me.id and not c.hidden and c.created_at > since and not private.is_blocked(c.author)
        union all
        select max(r.created_at), jsonb_build_object('kind', 'roar', 'at', max(r.created_at), 'post', m.id, 'title', m.title, 'who', (array_agg(a.name order by r.created_at desc))[1], 'many', count(*))
        from public.post_roars r join mine m on m.id = r.post_id join public.people a on a.user_id = r.user_id, me where r.user_id <> me.id and r.created_at > since and not private.is_blocked(r.user_id) group by m.id, m.title
        union all
        select f.created_at, jsonb_build_object('kind', 'friend', 'at', f.created_at, 'who', a.name, 'many', 1)
        from public.friendships f, me, public.people a where me.id in (f.a, f.b) and a.user_id = case when f.a = me.id then f.b else f.a end and f.created_at > since
        union all
        select max(p.created_at), jsonb_build_object('kind', 'joined', 'at', max(p.created_at), 'post', c.id, 'title', c.title, 'who', (array_agg(a.name order by p.created_at desc))[1], 'many', count(*))
        from public.challenge_people p join public.challenges c on c.id = p.challenge_id join public.people a on a.user_id = p.user_id, me
        where c.author = me.id and p.user_id <> me.id and p.created_at > since and not private.is_blocked(p.user_id) group by c.id, c.title
        union all
        select (c.ends_on + 1)::timestamptz, jsonb_build_object('kind', 'over', 'at', (c.ends_on + 1)::timestamptz, 'post', c.id, 'title', c.title, 'many', 1,
            'who', coalesce((select a.name from public.challenge_people w join public.people a on a.user_id = w.user_id where w.challenge_id = c.id and c.goal is null and w.value > 0 order by w.value desc, w.created_at limit 1), ''))
        from public.challenges c join public.challenge_people p on p.challenge_id = c.id, me where p.user_id = me.id and not c.hidden and (c.ends_on + 1)::timestamptz > since and (c.ends_on + 1)::timestamptz <= now()
    )
    select coalesce(jsonb_agg(item order by at desc), '[]') from (select * from news order by at desc limit 30) x
$$;

revoke all on function private.sees_challenge(uuid), private.my_challenges(), private.create_challenge(text, text, int, date, date, uuid), private.join_challenge(uuid, boolean), private.tell_challenge(uuid, int), private.delete_challenge(uuid),
    private.report_challenge(uuid, text) from public;
revoke all on function public.my_challenges(), public.create_challenge(text, text, int, date, date, uuid), public.join_challenge(uuid, boolean), public.tell_challenge(uuid, int), public.delete_challenge(uuid), public.report_challenge(uuid, text) from public, anon;
grant execute on function private.my_challenges(), private.create_challenge(text, text, int, date, date, uuid), private.join_challenge(uuid, boolean), private.tell_challenge(uuid, int), private.delete_challenge(uuid), private.report_challenge(uuid, text) to authenticated;
grant execute on function public.my_challenges(), public.create_challenge(text, text, int, date, date, uuid), public.join_challenge(uuid, boolean), public.tell_challenge(uuid, int), public.delete_challenge(uuid), public.report_challenge(uuid, text) to authenticated;
