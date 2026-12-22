"use strict";
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");

const dir = path.join(process.cwd(), "supabase", "migrations");
const expected = [
  "20261114100705_snbt_user_progress.sql",
  "20261115181922_harden_snbt_table_permissions.sql",
  "20261124014412_create_admin_content_management.sql",
  "20261124014622_lock_content_tables_to_admin_and_index_owners.sql",
  "20261124014643_optimize_content_admin_rls_policies.sql",
  "20261124020338_publish_learning_content_read_access.sql",
  "20261124020432_keep_answer_keys_private.sql",
  "20261124021643_admin_audit_trail_and_content_indexes.sql",
].sort();
const actual = fs.readdirSync(dir).filter((name) => name.endsWith(".sql")).sort();
assert.deepEqual(actual, expected, "Tracked migrations must match the eight versions recorded by Supabase");

const read = (name) => fs.readFileSync(path.join(dir, name), "utf8");
const progress = read(expected[0]);
assert.match(progress, /create trigger on_snbt_auth_user_created\s+after insert on auth\.users/i);
assert.match(progress, /with check \(\(select auth\.uid\(\)\) = user_id\)/i);
const content = read("20261124014412_create_admin_content_management.sql");
for (const table of ["learning_materials", "question_banks", "questions", "app_settings"]) {
  assert.match(content, new RegExp("create table if not exists public\\." + table, "i"));
}
const adminPolicies = read("20261124014643_optimize_content_admin_rls_policies.sql");
assert.equal((adminPolicies.match(/create policy "Admins manage /g) || []).length, 4,
  "The optimized admin policy migration must restore all four admin policies");
assert.match(adminPolicies, /on public\.app_settings/i);
const publicRead = read("20261124020338_publish_learning_content_read_access.sql");
assert.match(publicRead, /Public can read questions from published banks/i);
const privateKeys = read("20261124020432_keep_answer_keys_private.sql");
assert.match(privateKeys, /drop policy if exists "Public can read questions from published banks"/i);
const audit = read("20261124021643_admin_audit_trail_and_content_indexes.sql");
assert.match(audit, /alter table public\.admin_audit_logs enable row level security/i);
assert.match(audit, /revoke all on public\.admin_audit_logs from anon, authenticated/i);
console.log("OK: all eight Supabase migration versions are tracked and key historical security contracts are present.");
