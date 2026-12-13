"use strict";
const assert = require("node:assert/strict");
const fs = require("node:fs");

const html = fs.readFileSync("admin.html", "utf8");
const client = fs.readFileSync("js/admin.js", "utf8");
const api = fs.readFileSync("supabase/functions/admin-api/index.ts", "utf8");
const css = fs.readFileSync("css/admin.css", "utf8");

// UI surfaces and accessibility/responsive contracts.
for (const view of ["overview", "users", "progress", "materials", "questions", "settings", "audit"]) {
  assert.ok(html.includes('data-view="' + view + '"'), "missing nav: " + view);
  assert.ok(html.includes('id="' + view + '-view"'), "missing panel: " + view);
}
assert.match(html, /aria-label="Menu admin"/);
assert.match(html, /aria-live="polite"/);
assert.match(css, /:focus-visible/);
assert.match(css, /@media\s*\(max-width:\s*850px\)/);
assert.match(css, /@media\s*\(max-width:\s*480px\)/);

// Read routes and CRUD routes are wired from the Admin client to the API.
for (const [form, action] of [
  ["material-form", "material-save"],
  ["bank-form", "bank-save"],
  ["question-form", "question-save"],
  ["setting-form", "setting-save"],
]) {
  assert.ok(html.includes('id="' + form + '"'), "missing form: " + form);
  assert.ok(client.includes('"' + action + '"'), "missing client save action: " + action);
  assert.ok(api.includes('"' + action + '"'), "missing API save action: " + action);
}
for (const action of [
  "overview", "users", "user-detail", "progress", "content-list", "questions-list",
  "material-delete", "bank-delete", "question-delete", "setting-delete", "audit-logs",
]) {
  assert.ok(client.includes('"' + action + '"'), "missing client read/delete action: " + action);
  assert.ok(api.includes('"' + action + '"'), "missing API read/delete action: " + action);
}

// Authorization: validate the bearer token with Auth and authorize only app_metadata.
assert.match(api, /auth\.getUser\(token\)/);
assert.match(api, /metadata\.role !== "admin" && metadata\.admin !== true/);
assert.doesNotMatch(api, /user_metadata\?\.role|user_metadata\.role/);
assert.match(api, /if \(!token\) return fail\("Sesi login diperlukan\.", 401\)/);
assert.match(api, /return fail\("Akun ini tidak memiliki hak administrator\.", 403\)/);

// Audit is required before successful mutation response; failure invokes compensation.
assert.match(api, /const auditResult = await audit/);
assert.match(api, /if \(auditResult\.error\)/);
assert.match(api, /Admin save rollback failed after audit failure/);
assert.match(api, /Admin delete rollback failed after audit failure/);
assert.match(api, /User access rollback failed after audit failure/);

// Question quality validation.
assert.match(api, /new Set\(normalizedOptions\.map/);
assert.match(api, /answerExists/);
assert.match(api, /payload\.options = normalizedOptions/);

// Explicitly flag unsupported scope as gaps rather than silently treating it as complete.
assert.doesNotMatch(html, /data-view="tryouts"/);
// Bulk import: local JSON file, each row saved through the validated question-save action.
assert.ok(html.includes('id="bulk-file"'), "missing bulk import input");
assert.ok(client.includes("importQuestions"), "missing bulk import handler");
assert.doesNotMatch(api, /user-profile-update|user-role-set|question-import|tryout-config/);

console.log("OK: Admin regression source contracts (static only; no live CRUD is implied).");
