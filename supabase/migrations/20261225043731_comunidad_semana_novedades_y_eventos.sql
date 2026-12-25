-- Ir a un evento, lo que ha pasado con lo de uno, y la semana entre amigos

create table public.gym_event_goers (
    post_id uuid not null references public.gym_posts (id) on delete cascade,
    user_id uuid not null references auth.users (id) on delete cascade,
    created_at timestamptz not null default now(),
    primary key (post_id, user_id)
);
create index gym_event_goers_user on public.gym_event_goers (user_id);
alter table public.gym_event_goers enable row level security;
revoke all on public.gym_event_goers from anon, authenticated;
grant all on public.gym_event_goers to service_role;

-- Solo a un evento que no ha pasado, y de un gimnasio en el que se está
create function private.can_go(post uuid) returns boolean
language sql stable security definer set search_path = '' as $$
    select exists (select 1 from public.gym_posts p where p.id = post and p.kind = 'event' and coalesce(p.starts_at, now()) > now() - interval '1 day' and private.is_of_gym(p.gym_id))
$$;
revoke all on function private.can_go(uuid) from public;
grant execute on function private.can_go(uuid) to authenticated;
grant select, delete on public.gym_event_goers to authenticated;
grant insert (post_id, user_id) on public.gym_event_goers to authenticated;
create policy "Lo propio" on public.gym_event_goers for select to authenticated using (user_id = (select auth.uid()));
create policy "Apuntarse" on public.gym_event_goers for insert to authenticated with check (user_id = (select auth.uid()) and private.can_go(post_id));
create policy "Desapuntarse" on public.gym_event_goers for delete to authenticated using (user_id = (select auth.uid()));

-- Cuántos van a cada evento, para quien lleva el gimnasio
create function private.gym_event_counts(gym uuid) returns jsonb
language sql stable security definer set search_path = '' as $$
    select coalesce(jsonb_object_agg(x.post_id, x.many), '{}') from (select e.post_id, count(*) as many from public.gym_event_goers e join public.gym_posts p on p.id = e.post_id where p.gym_id = gym and private.gym_role(gym) is not null group by e.post_id) x
$$;
create function public.gym_event_counts(gym uuid) returns jsonb
language sql stable security invoker set search_path = '' as $$ select private.gym_event_counts(gym) $$;

create or replace function private.community_feed(before timestamptz, how_many int) returns jsonb
language sql stable security definer set search_path = '' as $$
    with me as (select (select auth.uid()) as id),
    mine as (select m.gym_id from public.gym_members m, me where m.user_id = me.id union select s.gym_id from public.gym_staff s, me where s.user_id = me.id),
    friends as (select case when f.a = me.id then f.b else f.a end as id from public.friendships f, me where me.id in (f.a, f.b)),
    bad as (select b.blocked as id from public.blocks b, me where b.blocker = me.id union select b.blocker from public.blocks b, me where b.blocked = me.id),
    said as (
        select p.created_at as at, jsonb_build_object('id', p.id, 'from', 'person', 'at', p.created_at, 'kind', p.kind, 'body', p.body, 'data', p.data,
            'author', jsonb_build_object('id', a.user_id, 'name', a.name, 'color', a.color), 'gym', case when g.id is not null then jsonb_build_object('id', g.id, 'name', g.name, 'color', g.color) end,
            'roars', (select count(*) from public.post_roars r where r.post_id = p.id), 'roared', exists (select 1 from public.post_roars r, me where r.post_id = p.id and r.user_id = me.id),
            'comments', (select count(*) from public.post_comments c where c.post_id = p.id and not c.hidden and c.author not in (select id from bad)
                and not exists (select 1 from public.reports d, me where d.comment_id = c.id and d.reporter = me.id)),
            'mine', p.author = me.id, 'removable', p.author = me.id or (p.gym_id is not null and exists (select 1 from public.gym_staff s where s.gym_id = p.gym_id and s.user_id = me.id and s.role in ('owner', 'desk')))) as item
        from me, public.posts p join public.people a on a.user_id = p.author left join public.gyms g on g.id = p.gym_id
        where p.created_at < before and (p.author = me.id or (not p.hidden and p.author not in (select id from bad) and not exists (select 1 from public.reports d, me where d.post_id = p.id and d.reporter = me.id)
            and case when p.gym_id is null then p.author in (select id from friends) else p.gym_id in (select gym_id from mine) end))
        order by p.created_at desc limit least(how_many, 50)
    ),
    told as (
        select q.created_at as at, jsonb_build_object('id', q.id, 'from', 'gym', 'at', q.created_at, 'kind', q.kind, 'title', q.title, 'body', q.body, 'starts_at', q.starts_at,
            'gym', jsonb_build_object('id', g.id, 'name', g.name, 'color', g.color),
            'going', (select count(*) from public.gym_event_goers e where e.post_id = q.id), 'goes', exists (select 1 from public.gym_event_goers e, me where e.post_id = q.id and e.user_id = me.id)) as item
        from public.gym_posts q join public.gyms g on g.id = q.gym_id
        where q.created_at < before and q.gym_id in (select gym_id from mine) order by q.created_at desc limit least(how_many, 50)
    )
    select coalesce(jsonb_agg(item order by at desc), '[]') from (select * from (select * from said union all select * from told) every order by at desc limit least(how_many, 50)) page
$$;

-- Lo que cada quien contó desde [since]: los entrenos que publicó y yo puedo ver. Lo que no se publica no cuenta ni se sabe.
-- Los números vienen de los teléfonos: se leen solo si lo son, y con un tope
create function private.community_week(since timestamptz) returns jsonb
language sql stable security definer set search_path = '' as $$
    with me as (select (select auth.uid()) as id),
    people as (select me.id from me union select case when f.a = me.id then f.b else f.a end from public.friendships f, me where me.id in (f.a, f.b)),
    seen as (
        select p.author, case when jsonb_typeof(p.data -> 'minutes') = 'number' then least(greatest((p.data ->> 'minutes')::numeric, 0), 600) else 0 end as minutes,
            case when jsonb_typeof(p.data -> 'kilos') = 'number' then least(greatest((p.data ->> 'kilos')::numeric, 0), 200000) else 0 end as kilos
        from public.posts p join people on people.id = p.author, me
        where p.kind = 'workout' and p.created_at >= greatest(since, now() - interval '31 days') and (p.author = me.id or private.sees_post(p.id))
    )
    select coalesce(jsonb_agg(jsonb_build_object('id', a.user_id, 'name', a.name, 'color', a.color, 'workouts', x.workouts, 'minutes', x.minutes, 'kilos', x.kilos, 'mine', a.user_id = me.id) order by x.workouts desc, x.minutes desc, a.name), '[]')
    from (select author, count(*) as workouts, round(sum(minutes))::int as minutes, round(sum(kilos))::int as kilos from seen group by author) x join public.people a on a.user_id = x.author, me
$$;
create function public.community_week(since timestamptz) returns jsonb
language sql stable security invoker set search_path = '' as $$ select private.community_week(since) $$;

-- Lo que otros han hecho con lo mío desde [since]: contestar, rugir o hacerse amigos
create function private.community_news(since timestamptz) returns jsonb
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
    )
    select coalesce(jsonb_agg(item order by at desc), '[]') from (select * from news order by at desc limit 30) x
$$;
create function public.community_news(since timestamptz) returns jsonb
language sql stable security invoker set search_path = '' as $$ select private.community_news(since) $$;

revoke all on function private.gym_event_counts(uuid), private.community_week(timestamptz), private.community_news(timestamptz) from public;
revoke all on function public.gym_event_counts(uuid), public.community_week(timestamptz), public.community_news(timestamptz) from public, anon;
grant execute on function private.gym_event_counts(uuid), private.community_week(timestamptz), private.community_news(timestamptz) to authenticated;
grant execute on function public.gym_event_counts(uuid), public.community_week(timestamptz), public.community_news(timestamptz) to authenticated;
