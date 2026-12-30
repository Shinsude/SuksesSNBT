#!/usr/bin/env node
"use strict";
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const root = "supabase/migrations";
const applied = [
  "20261114100705_snbt_user_progress.sql",
  "20261115181922_harden_snbt_table_permissions.sql",
  "20261124014412_create_admin_content_management.sql",
  "20261124014622_lock_content_tables_to_admin_and_index_owners.sql",
  "20261124014643_optimize_content_admin_rls_policies.sql",
  "20261124020338_publish_learning_content_read_access.sql",
  "20261124020432_keep_answer_keys_private.sql",
  "20261124021643_admin_audit_trail_and_content_indexes.sql",
  "20261213163634_materi_storage.sql",
  "20261213163643_practice_rate_limit.sql",
  "20261222100753_remove_duplicate_questions_bank_index.sql",
  "20261222100758_consolidate_content_read_rls.sql",
  "20261222100910_grant_public_learning_materials_read.sql",
  "20261222101023_optimize_content_rls_jwt_initplan.sql",
  "20261223083751_remote_download_pdf_viewer.sql",
  "20261223084100_harden_remote_pdf_access.sql",
  "20261225053904_add_submit_attempt_rpc.sql",
  "20261225054445_harden_submit_attempt_rpc.sql",
  "20261225054642_publish_safe_questions_rpc.sql",
  "20261225055709_reject_anonymous_submit_attempt.sql"
];
for (const file of applied) {
  assert.ok(fs.existsSync(path.join(root, file)), "Applied production migration missing from repository: " + file);
}
const pending = "20261226000000_lock_progress_writes_to_rpc.sql";
assert.ok(fs.existsSync(path.join(root, pending)), "Pending progress-write lock migration must remain in source control.");
assert.ok(pending.slice(0, 14) > "20261225055709", "pending migration must sort after the latest applied production migration.");
const obsolete = [
  "202611140001_snbt_user_progress.sql",
  "20261116000000_harden_snbt_table_permissions.sql",
  "20261213000000_materi_storage.sql",
  "20261202100000_practice_rate_limit.sql",
  "20261225054200_harden_submit_attempt_rpc.sql",
  "20261225054300_publish_safe_questions_rpc.sql",
  "20261225054400_lock_progress_writes_to_rpc.sql",
  "20261225054800_reject_anonymous_submit_attempt.sql"
];
for (const file of obsolete) {
  assert.ok(!fs.existsSync(path.join(root, file)), "Obsolete provisional migration filename remains: " + file);
}
console.log("OK: all 20 applied production migrations have matching source files; pending RPC write-lock migration is versioned after production history.");
