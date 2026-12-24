drop policy "Public profiles are viewable by everyone." on public.profiles;
create policy "Users can read their own profile." on public.profiles for select to authenticated using ((select auth.uid()) = id);
