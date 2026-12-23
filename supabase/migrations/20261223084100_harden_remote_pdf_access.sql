-- Defense in depth: all remote device-file data is accessed only through the authenticated Edge Function.
create policy "device_file_shares_no_direct_access" on public.device_file_shares
  for all to anon, authenticated using (false) with check (false);
create policy "device_file_devices_no_direct_access" on public.device_file_devices
  for all to anon, authenticated using (false) with check (false);
create policy "device_file_index_no_direct_access" on public.device_file_index
  for all to anon, authenticated using (false) with check (false);
create policy "device_file_preview_requests_no_direct_access" on public.device_file_preview_requests
  for all to anon, authenticated using (false) with check (false);
create index if not exists device_file_requests_requested_by_idx
  on public.device_file_preview_requests(requested_by, created_at desc);