begin;

create table if not exists public.practice_rate_limits (
  bucket_hash text not null check (bucket_hash ~ '^[0-9a-f]{64}$'),
  window_start timestamptz not null,
  hit_count integer not null check (hit_count > 0),
  expires_at timestamptz not null,
  primary key (bucket_hash)
);

create index if not exists practice_rate_limits_expires_at_idx
  on public.practice_rate_limits (expires_at);

alter table public.practice_rate_limits enable row level security;
revoke all on table public.practice_rate_limits from public, anon, authenticated;
grant select, insert, update, delete on table public.practice_rate_limits to service_role;

create or replace function public.consume_practice_rate_limit(
  p_bucket_hash text,
  p_limit integer,
  p_window_seconds integer
)
returns table (allowed boolean, retry_after_seconds integer)
language plpgsql
set search_path = pg_catalog, public
as $$
declare
  v_now timestamptz := clock_timestamp();
  v_window_start timestamptz;
  v_hits integer;
  v_retry integer;
begin
  if p_bucket_hash !~ '^[0-9a-f]{64}$'
     or p_limit < 1 or p_limit > 1000
     or p_window_seconds < 1 or p_window_seconds > 86400 then
    raise exception 'invalid rate-limit parameters' using errcode = '22023';
  end if;

  v_window_start := to_timestamp(
    floor(extract(epoch from v_now) / p_window_seconds) * p_window_seconds
  );

  insert into public.practice_rate_limits as current_limit
    (bucket_hash, window_start, hit_count, expires_at)
  values
    (p_bucket_hash, v_window_start, 1,
     v_window_start + make_interval(secs => p_window_seconds * 2))
  on conflict (bucket_hash) do update
    set window_start = excluded.window_start,
        hit_count = case
          when current_limit.window_start = excluded.window_start
            then current_limit.hit_count + 1
          else 1
        end,
        expires_at = excluded.expires_at
  returning hit_count into v_hits;

  delete from public.practice_rate_limits
   where expires_at < v_now
     and bucket_hash <> p_bucket_hash;

  v_retry := greatest(1, ceil(extract(epoch from
    (v_window_start + make_interval(secs => p_window_seconds) - v_now)
  ))::integer);

  return query select v_hits <= p_limit, v_retry;
end;
$$;

revoke all on function public.consume_practice_rate_limit(text, integer, integer)
  from public, anon, authenticated;
grant execute on function public.consume_practice_rate_limit(text, integer, integer)
  to service_role;

commit;
