
create table if not exists public.learning_materials (
  id uuid primary key default gen_random_uuid(),
  title text not null check (length(trim(title)) between 1 and 200),
  description text not null default '',
  category text not null default 'Umum',
  content text not null default '',
  status text not null default 'draft' check (status in ('draft','published','archived')),
  sort_order integer not null default 0,
  created_by uuid references auth.users(id) on delete set null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.question_banks (
  id uuid primary key default gen_random_uuid(),
  title text not null check (length(trim(title)) between 1 and 200),
  subject text not null default 'PU',
  description text not null default '',
  status text not null default 'draft' check (status in ('draft','published','archived')),
  created_by uuid references auth.users(id) on delete set null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.questions (
  id uuid primary key default gen_random_uuid(),
  bank_id uuid not null references public.question_banks(id) on delete cascade,
  prompt text not null check (length(trim(prompt)) > 0),
  options jsonb not null default '[]'::jsonb check (jsonb_typeof(options) = 'array'),
  correct_answer text not null,
  explanation text not null default '',
  difficulty text not null default 'medium' check (difficulty in ('easy','medium','hard')),
  sort_order integer not null default 0,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.app_settings (
  key text primary key check (length(trim(key)) between 1 and 100),
  value jsonb not null default '{}'::jsonb,
  description text not null default '',
  updated_by uuid references auth.users(id) on delete set null,
  updated_at timestamptz not null default now()
);

create index if not exists learning_materials_status_order_idx on public.learning_materials(status, sort_order, created_at desc);
create index if not exists question_banks_status_created_idx on public.question_banks(status, created_at desc);
create index if not exists questions_bank_order_idx on public.questions(bank_id, sort_order);
create index if not exists questions_bank_created_idx on public.questions(bank_id, created_at desc);

alter table public.learning_materials enable row level security;
alter table public.question_banks enable row level security;
alter table public.questions enable row level security;
alter table public.app_settings enable row level security;

revoke all on public.learning_materials, public.question_banks, public.questions, public.app_settings from anon, authenticated;
grant all on public.learning_materials, public.question_banks, public.questions, public.app_settings to service_role;
