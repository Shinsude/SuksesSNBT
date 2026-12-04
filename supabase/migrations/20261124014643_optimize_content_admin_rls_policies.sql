
drop policy if exists "Admins manage learning materials" on public.learning_materials;
drop policy if exists "Admins manage question banks" on public.question_banks;
drop policy if exists "Admins manage questions" on public.questions;
drop policy if exists "Admins manage app settings" on public.app_settings;

create policy "Admins manage learning materials" on public.learning_materials
for all to authenticated
using (((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin' or ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true')
with check (((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin' or ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true');

create policy "Admins manage question banks" on public.question_banks
for all to authenticated
using (((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin' or ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true')
with check (((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin' or ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true');

create policy "Admins manage questions" on public.questions
for all to authenticated
using (((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin' or ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true')
with check (((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin' or ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true');

create policy "Admins manage app settings" on public.app_settings
for all to authenticated
using (((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin' or ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true')
with check (((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin' or ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true');
