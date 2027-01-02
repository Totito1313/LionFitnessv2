-- Quien deja el gimnasio tampoco cuenta ya en sus eventos ni en sus retos
create or replace function private.leave_gym_staff() returns trigger
language plpgsql security definer set search_path = '' as $$
begin
    if old.user_id is not null and (tg_op = 'DELETE' or new.user_id is distinct from old.user_id) then
        delete from public.gym_staff s where s.gym_id = old.gym_id and s.user_id = old.user_id and s.role <> 'owner';
        delete from public.gym_shares h where h.gym_id = old.gym_id and h.user_id = old.user_id;
        -- El dueño sigue siendo del gimnasio aunque borre su propia ficha
        if not exists (select 1 from public.gym_staff s where s.gym_id = old.gym_id and s.user_id = old.user_id) then
            delete from public.gym_event_goers e using public.gym_posts p where p.id = e.post_id and p.gym_id = old.gym_id and e.user_id = old.user_id;
            delete from public.challenge_people c using public.challenges r where r.id = c.challenge_id and r.gym_id = old.gym_id and c.user_id = old.user_id;
        end if;
    end if;
    return null;
end $$;
