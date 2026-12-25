-- El rato que se pasa en el gimnasio también viaja en la copia
alter table public.items drop constraint items_kind_check;
alter table public.items add constraint items_kind_check check (kind in ('exercise', 'mark', 'routine', 'week', 'program', 'week_run', 'program_run', 'workout', 'measure', 'journal', 'visit', 'profile'));
