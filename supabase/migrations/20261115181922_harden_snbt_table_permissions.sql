revoke all privileges on table public.profiles, public.progress_entries from anon;
revoke all privileges on table public.profiles, public.progress_entries from authenticated;
grant select, insert, update on table public.profiles to authenticated;
grant select, insert, update on table public.progress_entries to authenticated;
revoke execute on function public.handle_new_snbt_user() from public, anon, authenticated;
