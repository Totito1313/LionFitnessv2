-- Que otra IA pueda leer los entrenos de quien se lo permita (supabase/functions/mcp). La clave va en el enlace que la persona pega en ella:
-- aquí solo queda su huella, hay una por persona y retirarla la deja sin valor al momento.
create table private.ai_keys (
    user_id uuid primary key references auth.users (id) on delete cascade,
    key_hash bytea not null unique,
    created_at timestamptz not null default now(),
    used_at timestamptz
);
alter table private.ai_keys enable row level security;
revoke all on private.ai_keys from public, anon, authenticated;

-- Una clave nueva retira la anterior. Se enseña esta vez y nunca más
create function private.new_ai_key() returns text
language plpgsql security definer set search_path = '' as $$
declare me uuid := (select auth.uid()); made text := 'lion_' || encode(extensions.gen_random_bytes(32), 'hex');
begin
    if me is null then raise exception 'Hace falta una cuenta' using errcode = '28000'; end if;
    if not private.has_cloud() then raise exception 'La nube no está activa' using errcode = '42501'; end if;
    insert into private.ai_keys (user_id, key_hash) values (me, extensions.digest(made, 'sha256'))
        on conflict (user_id) do update set key_hash = excluded.key_hash, created_at = now(), used_at = null;
    return made;
end $$;
create function private.drop_ai_key() returns void
language sql volatile security definer set search_path = '' as $$ delete from private.ai_keys where user_id = (select auth.uid()) $$;
-- Null si no hay ninguna; si la hay, desde cuándo y cuándo se usó por última vez
create function private.ai_key_state() returns jsonb
language sql stable security definer set search_path = '' as $$ select jsonb_build_object('since', created_at, 'used', used_at) from private.ai_keys where user_id = (select auth.uid()) $$;

-- Lo que lee la función: solo entrenos, rutinas, ejercicios propios y medidas. El Diario no se da aunque se pida
create function private.ai_read(key text, kinds text[], since bigint) returns jsonb
language plpgsql volatile security definer set search_path = '' as $$
declare who uuid;
begin
    select k.user_id into who from private.ai_keys k where k.key_hash = extensions.digest(coalesce(key, ''), 'sha256');
    if who is null then raise exception 'bad_key' using errcode = '42501'; end if;
    update private.ai_keys k set used_at = now() where k.user_id = who and (k.used_at is null or k.used_at < now() - interval '5 minutes');
    return (select coalesce(jsonb_agg(jsonb_build_object('kind', x.kind, 'id', x.item_id, 'data', x.data)), '[]') from (
        select i.kind, i.item_id, i.data from public.items i
        where i.user_id = who and i.data is not null and i.kind = any (kinds) and i.kind in ('workout', 'routine', 'exercise', 'measure')
            and (i.kind <> 'workout' or coalesce((i.data -> 'workout_sessions' -> 0 ->> 'startTime')::numeric, 0) >= since)
        order by i.rev desc limit 3000) x);
end $$;

create function public.new_ai_key() returns text language sql volatile security invoker set search_path = '' as $$ select private.new_ai_key() $$;
create function public.drop_ai_key() returns void language sql volatile security invoker set search_path = '' as $$ select private.drop_ai_key() $$;
create function public.ai_key_state() returns jsonb language sql stable security invoker set search_path = '' as $$ select private.ai_key_state() $$;
create function public.ai_read(key text, kinds text[], since bigint default 0) returns jsonb language sql volatile security invoker set search_path = '' as $$ select private.ai_read(key, kinds, since) $$;

revoke all on function private.new_ai_key(), private.drop_ai_key(), private.ai_key_state(), private.ai_read(text, text[], bigint) from public;
revoke all on function public.new_ai_key(), public.drop_ai_key(), public.ai_key_state(), public.ai_read(text, text[], bigint) from public, anon;
grant execute on function private.new_ai_key(), private.drop_ai_key(), private.ai_key_state() to authenticated;
grant execute on function public.new_ai_key(), public.drop_ai_key(), public.ai_key_state() to authenticated;
-- Esta la llama la función sin cuenta: lo que da permiso es la clave
grant execute on function private.ai_read(text, text[], bigint), public.ai_read(text, text[], bigint) to anon;
