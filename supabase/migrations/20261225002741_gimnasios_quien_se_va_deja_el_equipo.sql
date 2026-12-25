-- Quien deja de ser socio, porque se va o porque le dan de baja, deja también el equipo. El dueño no: es quien lo lleva
create function private.leave_gym_staff() returns trigger
language plpgsql security definer set search_path = '' as $$
begin
    if old.user_id is not null and (tg_op = 'DELETE' or new.user_id is distinct from old.user_id) then
        delete from public.gym_staff s where s.gym_id = old.gym_id and s.user_id = old.user_id and s.role <> 'owner';
        delete from public.gym_shares h where h.gym_id = old.gym_id and h.user_id = old.user_id;
    end if;
    return null;
end $$;
revoke all on function private.leave_gym_staff() from public;
create trigger gym_members_leave after delete or update of user_id on public.gym_members for each row execute function private.leave_gym_staff();
