-- Lo que alguien denuncia deja de verlo, también al volver a pedirlo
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
            'gym', jsonb_build_object('id', g.id, 'name', g.name, 'color', g.color)) as item
        from public.gym_posts q join public.gyms g on g.id = q.gym_id
        where q.created_at < before and q.gym_id in (select gym_id from mine) order by q.created_at desc limit least(how_many, 50)
    )
    select coalesce(jsonb_agg(item order by at desc), '[]') from (select * from (select * from said union all select * from told) every order by at desc limit least(how_many, 50)) page
$$;

create or replace function private.post_talk(post uuid) returns jsonb
language sql stable security definer set search_path = '' as $$
    select coalesce(jsonb_agg(jsonb_build_object('id', c.id, 'at', c.created_at, 'body', c.body, 'author', jsonb_build_object('id', a.user_id, 'name', a.name, 'color', a.color),
        'mine', c.author = (select auth.uid()), 'removable', c.author = (select auth.uid()) or p.author = (select auth.uid()) or (p.gym_id is not null and private.gym_role(p.gym_id) in ('owner', 'desk'))) order by c.created_at), '[]')
    from public.post_comments c join public.people a on a.user_id = c.author join public.posts p on p.id = c.post_id
    where c.post_id = post and private.sees_post(post) and (c.author = (select auth.uid()) or (not c.hidden and not private.is_blocked(c.author) and not exists (select 1 from public.reports d where d.comment_id = c.id and d.reporter = (select auth.uid()))))
$$;
