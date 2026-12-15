create table if not exists public.admin_audit_logs (
  id uuid primary key default gen_random_uuid(),
  actor_id uuid not null references auth.users(id) on delete restrict,
  action text not null check (length(trim(action)) between 1 and 100),
  resource_type text not null check (length(trim(resource_type)) between 1 and 80),
  resource_id text,
  before_data jsonb,
  after_data jsonb,
  created_at timestamptz not null default now()
);
create index if not exists admin_audit_logs_created_at_idx on public.admin_audit_logs (created_at desc);
create index if not exists admin_audit_logs_actor_created_idx on public.admin_audit_logs (actor_id, created_at desc);
alter table public.admin_audit_logs enable row level security;
revoke all on public.admin_audit_logs from anon, authenticated;
create index if not exists progress_entries_completed_at_idx on public.progress_entries (completed_at desc);
create index if not exists progress_entries_user_completed_idx on public.progress_entries (user_id, completed_at desc);
create index if not exists questions_bank_sort_idx on public.questions (bank_id, sort_order);
