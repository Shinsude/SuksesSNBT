-- Berkas materi: dapat diunduh publik, hanya admin yang boleh mengunggah/menghapus.
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values ('materi', 'materi', true, 10485760, array['application/pdf', 'image/png', 'image/jpeg', 'image/webp'])
on conflict (id) do nothing;

create policy "materi_admin_insert" on storage.objects for insert to authenticated
with check (bucket_id = 'materi' and (
  (auth.jwt() -> 'app_metadata' ->> 'role') = 'admin' or (auth.jwt() -> 'app_metadata' ->> 'admin') = 'true'));

create policy "materi_admin_delete" on storage.objects for delete to authenticated
using (bucket_id = 'materi' and (
  (auth.jwt() -> 'app_metadata' ->> 'role') = 'admin' or (auth.jwt() -> 'app_metadata' ->> 'admin') = 'true'));
