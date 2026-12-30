-- Consolidate published-public and admin SELECT access into one permissive policy per table.
-- Preserve existing access intent while removing duplicate permissive SELECT paths.
-- The published-materials browser page uses the publishable key directly.
-- Grant table access only to anon; RLS restricts it to published rows.

drop policy if exists "Admins manage learning materials" on public.learning_materials;
drop policy if exists "Public can read published learning materials" on public.learning_materials;

create policy "Read learning materials"
on public.learning_materials
for select
to anon, authenticated
using (
  status = 'published'
  or (select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin'
  or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true'
);

create policy "Admins insert learning materials"
on public.learning_materials
for insert
to authenticated
with check (
  (select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin'
  or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true'
);

create policy "Admins update learning materials"
on public.learning_materials
for update
to authenticated
using (
  (select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin'
  or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true'
)
with check (
  (select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin'
  or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true'
);

create policy "Admins delete learning materials"
on public.learning_materials
for delete
to authenticated
using (
  (select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin'
  or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true'
);

drop policy if exists "Admins manage question banks" on public.question_banks;
drop policy if exists "Public can read published question banks" on public.question_banks;

create policy "Read question banks"
on public.question_banks
for select
to anon, authenticated
using (
  status = 'published'
  or (select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin'
  or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true'
);

create policy "Admins insert question banks"
on public.question_banks
for insert
to authenticated
with check (
  (select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin'
  or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true'
);

create policy "Admins update question banks"
on public.question_banks
for update
to authenticated
using (
  (select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin'
  or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true'
)
with check (
  (select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin'
  or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true'
);

create policy "Admins delete question banks"
on public.question_banks
for delete
to authenticated
using (
  (select auth.jwt() -> 'app_metadata' ->> 'role') = 'admin'
  or (select auth.jwt() -> 'app_metadata' ->> 'admin') = 'true'
);
