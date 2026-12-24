-- LionFitness, fase 1: arreglos en las tablas que ya había.

-- Al borrar la cuenta se va su perfil. Antes lo impedía
alter table public.profiles drop constraint profiles_id_fkey;
alter table public.profiles add constraint profiles_id_fkey foreign key (id) references auth.users (id) on delete cascade;

-- El plan ya no vive en el perfil, donde cada quien podía cambiárselo: vive en entitlements
revoke insert, update on public.profiles from anon, authenticated;
grant insert (id, email, full_name, avatar_url, gender, age, height, weight, goal, is_onboarded) on public.profiles to authenticated;
grant update (id, email, full_name, avatar_url, gender, age, height, weight, goal, is_onboarded) on public.profiles to authenticated;

-- La llama solo el disparador de registro
revoke all on function public.handle_new_user() from public, anon, authenticated;

-- Lo compartido se abre con su enlace, y no se puede bajar todo de una vez
drop policy "Public read access" on public.shared_content;
create policy "Ver lo que uno compartió" on public.shared_content for select to authenticated using ((select auth.uid()) = exporter_id);
create policy "Dejar de compartir" on public.shared_content for delete to authenticated using ((select auth.uid()) = exporter_id);
create index if not exists shared_content_exporter on public.shared_content (exporter_id);

create function private.shared(wanted uuid) returns setof public.shared_content
language sql stable security definer set search_path = '' as $$ select * from public.shared_content where id = wanted $$;
revoke all on function private.shared(uuid) from public;
grant usage on schema private to anon;
grant execute on function private.shared(uuid) to anon, authenticated;

create function public.get_shared(wanted uuid) returns setof public.shared_content
language sql stable security invoker set search_path = '' as $$ select * from private.shared(wanted) $$;
revoke all on function public.get_shared(uuid) from public;
grant execute on function public.get_shared(uuid) to anon, authenticated;
