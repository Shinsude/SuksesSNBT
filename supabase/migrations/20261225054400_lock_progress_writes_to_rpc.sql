-- Apply only after Web and Android clients have been released with submit_attempt.
-- The scoring RPC runs as its owner and remains able to insert trusted progress rows.
revoke insert, update, delete on table public.progress_entries from anon, authenticated;

drop policy if exists "Users can create their own progress" on public.progress_entries;
drop policy if exists "Users can update their own progress" on public.progress_entries;
drop policy if exists "Users can delete their own progress" on public.progress_entries;

grant select on table public.progress_entries to authenticated;
