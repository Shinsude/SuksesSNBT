"use strict";
const assert = require("node:assert/strict");
const fs = require("node:fs");
const migration = fs.readFileSync("supabase/migrations/20261202100000_practice_rate_limit.sql", "utf8");
const fn = fs.readFileSync("supabase/functions/student-practice-preview/index.ts", "utf8");
assert.match(migration, /create table if not exists public\.practice_rate_limits/i);
assert.match(migration, /enable row level security/i);
assert.match(migration, /revoke all on table public\.practice_rate_limits from public, anon, authenticated/i);
assert.match(migration, /grant select, insert, update, delete on table public\.practice_rate_limits to service_role/i);
assert.match(migration, /create or replace function public\.consume_practice_rate_limit/i);
assert.match(migration, /on conflict \(bucket_hash\) do update/i);
assert.match(migration, /grant execute on function public\.consume_practice_rate_limit[\s\S]*to service_role/i);
assert.match(fn, /action === "check-answer"[\s\S]*410/);
assert.doesNotMatch(fn, /correct_answer|explanation|consume_practice_rate_limit|cf-connecting-ip/,
  "legacy public practice function must not expose or validate answer keys");
console.log("OK: legacy public answer oracle is disabled; rate-limit storage remains private.");
