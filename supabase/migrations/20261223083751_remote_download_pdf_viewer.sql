-- Remote PDF viewer: participant-controlled sharing of PDFs from Download.
create table if not exists public.device_file_shares (
  user_id uuid primary key references auth.users(id) on delete cascade,
  enabled boolean not null default false,
  folders text[] not null default array[]::text[],
  consent_version text not null default 'download-pdf-v1',
  consent_at timestamptz,
  revoked_at timestamptz,
  updated_at timestamptz not null default now(),
  constraint device_file_shares_folders_allowed check (folders <@ array['Download']::text[])
);
create table if not exists public.device_file_devices (
  user_id uuid not null references auth.users(id) on delete cascade,
  device_id text not null check (length(device_id) between 8 and 80),
  device_label text not null default 'Android',
  app_version text not null default '',
  total_bytes bigint not null default 0 check (total_bytes >= 0),
  free_bytes bigint not null default 0 check (free_bytes >= 0),
  last_seen_at timestamptz not null default now(),
  primary key (user_id, device_id)
);
create table if not exists public.device_file_index (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  device_id text not null,
  relative_path text not null check (relative_path ~* '^Download/[^/].*\\.pdf$'),
  display_name text not null check (length(display_name) between 1 and 255),
  mime_type text not null default 'application/pdf' check (mime_type = 'application/pdf'),
  size_bytes bigint not null check (size_bytes between 0 and 26214400),
  modified_at timestamptz,
  indexed_at timestamptz not null default now(),
  unique (user_id, device_id, relative_path),
  foreign key (user_id, device_id) references public.device_file_devices(user_id, device_id) on delete cascade
);
create index if not exists device_file_index_user_path_idx on public.device_file_index(user_id, relative_path);
create table if not exists public.device_file_preview_requests (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  requested_by uuid not null references auth.users(id),
  relative_path text not null,
  status text not null default 'pending' check (status in ('pending','uploading','ready','failed','cancelled','expired')),
  object_path text,
  error_code text,
  created_at timestamptz not null default now(),
  uploaded_at timestamptz,
  expires_at timestamptz not null default (now() + interval '24 hours')
);
create index if not exists device_file_requests_user_status_idx on public.device_file_preview_requests(user_id, status, created_at desc);
alter table public.device_file_shares enable row level security;
alter table public.device_file_devices enable row level security;
alter table public.device_file_index enable row level security;
alter table public.device_file_preview_requests enable row level security;
revoke all on public.device_file_shares, public.device_file_devices, public.device_file_index, public.device_file_preview_requests from anon, authenticated;
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values ('snbt-device-files', 'snbt-device-files', false, 26214400, array['application/pdf'])
on conflict (id) do update set public = false, file_size_limit = 26214400, allowed_mime_types = array['application/pdf'];