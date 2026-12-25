-- Volver a mandar lo mismo («upsert») escribe también la clave. No abre nada: la regla de la fila sigue pidiendo que sea de uno y que sea socio
grant update (gym_id, user_id) on public.gym_shares to authenticated;
