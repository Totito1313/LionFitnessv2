-- La cuenta se pregunta una vez por consulta y no una por fila
alter policy "Users can insert their own profile." on public.profiles to authenticated with check ((select auth.uid()) = id);
alter policy "Users can update their own profiles." on public.profiles to authenticated using ((select auth.uid()) = id) with check ((select auth.uid()) = id);
alter policy "Users can upload content" on public.shared_content to authenticated with check ((select auth.uid()) = exporter_id);
