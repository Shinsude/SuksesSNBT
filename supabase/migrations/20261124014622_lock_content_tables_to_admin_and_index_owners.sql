
grant select, insert, update, delete on public.learning_materials, public.question_banks, public.questions, public.app_settings to authenticated;

create policy "Admins manage learning materials" on public.learning_materials
for all to authenticated
using ((select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin' or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true')
with check ((select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin' or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true');

create policy "Admins manage question banks" on public.question_banks
for all to authenticated
using ((select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin' or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true')
with check ((select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin' or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true');

create policy "Admins manage questions" on public.questions
for all to authenticated
using ((select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin' or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true')
with check ((select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin' or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true');

create policy "Admins manage app settings" on public.app_settings
for all to authenticated
using ((select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin' or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true')
with check ((select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin' or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true');

create index if not exists learning_materials_created_by_idx on public.learning_materials(created_by);
create index if not exists question_banks_created_by_idx on public.question_banks(created_by);
create index if not exists app_settings_updated_by_idx on public.app_settings(updated_by);
