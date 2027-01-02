-- Si varios acaban iguales, ganan todos: antes se decía solo el que se apuntó primero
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
        select (c.ends_on + 1)::timestamptz, jsonb_build_object('kind', 'over', 'at', (c.ends_on + 1)::timestamptz, 'post', c.id, 'title', c.title, 'many', greatest(w.many, 1), 'who', coalesce(w.who, ''))
        from me, public.challenges c join public.challenge_people p on p.challenge_id = c.id, lateral (
            select count(*) as many, string_agg(x.name, ', ' order by x.created_at) filter (where x.place <= 3) as who from (
                select a.name, b.created_at, row_number() over (order by b.created_at) as place from public.challenge_people b join public.people a on a.user_id = b.user_id
                where b.challenge_id = c.id and c.goal is null and b.value > 0 and b.value = (select max(m.value) from public.challenge_people m where m.challenge_id = c.id)) x) w
        where p.user_id = me.id and not c.hidden and (c.ends_on + 1)::timestamptz > since and (c.ends_on + 1)::timestamptz <= now()
    )
    select coalesce(jsonb_agg(item order by at desc), '[]') from (select * from news order by at desc limit 30) x
$$;
