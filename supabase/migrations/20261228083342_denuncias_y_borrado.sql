-- Denunciar lo que no es una publicación de Comunidad: una respuesta de la IA o un aviso de un gimnasio.
-- Lo lee quien lleva la app, desde el panel de Supabase; nadie más.
create table private.flags (
    id uuid primary key default gen_random_uuid(),
    what text not null check (what in ('ai_answer', 'gym_post')),
    why text not null check (why in ('spam', 'abuse', 'nudity', 'danger', 'other')),
    about text not null check (char_length(about) between 1 and 6000),
    reporter uuid references auth.users (id) on delete set null,
    created_at timestamptz not null default now()
);
create index flags_reporter on private.flags (reporter);
create index flags_created on private.flags (created_at);
alter table private.flags enable row level security;
revoke all on private.flags from anon, authenticated;
grant all on private.flags to service_role;

create function private.flag(what text, why text, about text) returns void
language plpgsql security definer set search_path = '' as $$
declare me uuid := (select auth.uid());
begin
    if flag.what = 'gym_post' and (me is null or not exists (select 1 from public.gym_posts p where p.id::text = flag.about)) then
        raise exception 'No hay nada que denunciar' using errcode = 'P0002';
    end if;
    -- La IA se usa sin cuenta, y su denuncia también: el tope evita que se llene de basura
    if (select count(*) from private.flags f where f.created_at > now() - interval '1 day') >= 300 then
        raise exception 'Demasiadas denuncias hoy' using errcode = '54000';
    end if;
    insert into private.flags (what, why, about, reporter) values (flag.what, flag.why, left(flag.about, 6000), me);
end
$$;
revoke all on function private.flag(text, text, text) from public;
grant execute on function private.flag(text, text, text) to anon, authenticated;
create function public.flag(what text, why text, about text) returns void
language sql volatile security invoker set search_path = '' as $$ select private.flag(what, why, about) $$;
revoke all on function public.flag(text, text, text) from public;
grant execute on function public.flag(text, text, text) to anon, authenticated;

-- Al borrar la cuenta se van también los planes que se compartieron con un código: antes se quedaban, sin nombre
create or replace function private.delete_account() returns void
language plpgsql security definer set search_path = '' as $$
begin
    if (select auth.uid()) is null then raise exception 'Hace falta una cuenta' using errcode = '28000'; end if;
    delete from public.shared_content where exporter_id = (select auth.uid());
    delete from auth.users where id = (select auth.uid());
end
$$;
