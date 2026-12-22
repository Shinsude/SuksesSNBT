"use strict";
const assert = require("node:assert/strict");
const fs = require("node:fs");
const sql = fs.readFileSync("supabase/migrations/20261222100758_consolidate_content_read_rls.sql", "utf8");
const optimized = fs.readFileSync("supabase/migrations/20261222101023_optimize_content_rls_jwt_initplan.sql", "utf8");
for (const table of ["learning_materials", "question_banks"]) {
  assert.match(sql, new RegExp('drop policy if exists "Admins manage .*?" on public\\.' + table));
  assert.match(sql, new RegExp('create policy "Read .*?"\\s+on public\\.' + table + '\\s+for select\\s+to anon, authenticated'));
  assert.match(sql, new RegExp('create policy "Admins insert .*?"\\s+on public\\.' + table + '\\s+for insert\\s+to authenticated\\s+with check'));
  assert.match(sql, new RegExp('create policy "Admins update .*?"\\s+on public\\.' + table + '\\s+for update\\s+to authenticated\\s+using'));
  assert.match(sql, new RegExp('create policy "Admins delete .*?"\\s+on public\\.' + table + '\\s+for delete\\s+to authenticated\\s+using'));
}
assert.equal((sql.match(/for select/gi) || []).length, 2);
assert.equal((sql.match(/for all/gi) || []).length, 0);
assert.equal((sql.match(/with check \(/gi) || []).length, 4);
assert.equal((sql.match(/app_metadata' ->> 'admin/g) || []).length, 10);
assert.equal((optimized.match(/\(select auth\.jwt\(\)\)/g) || []).length, 20);
console.log("PASS: one public/admin SELECT policy per table, explicit admin write policies, and cached JWT claims.");
