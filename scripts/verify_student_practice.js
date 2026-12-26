#!/usr/bin/env node
"use strict";

const assert = require("node:assert/strict");
const fs = require("node:fs");

const api = fs.readFileSync("supabase/functions/student-practice-preview/index.ts", "utf8");
const catalog = fs.readFileSync("js/paket-latihan.js", "utf8");
const runner = fs.readFileSync("js/latihan-paket.js", "utf8");

assert.match(api, /eq\("status", "published"\)/, "only published banks may be queried");
assert.match(api, /select\("id,title,subject,description"\)/, "catalog must return metadata only");
assert.match(api, /select\("id,bank_id,prompt,options,difficulty,sort_order"\)/, "question payload must omit answer keys");
assert.doesNotMatch(api, /correct_answer|explanation/, "legacy public function must never read answer keys");
assert.match(api, /action === "check-answer"[\s\S]*410/, "legacy answer checking must return HTTP 410");
assert.match(catalog, /action: "catalog"/, "student catalog must call the practice API");
assert.match(runner, /action: "question"/, "database practice must load questions from the API");
assert.doesNotMatch(runner, /action: "check-answer"/, "database practice must not call the legacy answer oracle");
const databaseRunner = runner.slice(runner.indexOf("async function runPublishedBank"), runner.lastIndexOf("})();"));
assert.ok(databaseRunner, "published bank runner must exist");
assert.match(databaseRunner, /client\.rpc\("submit_attempt"/, "published bank answers must be scored by the server RPC");
assert.match(databaseRunner, /is_anonymous/, "published bank scoring requires a non-anonymous account");
assert.doesNotMatch(databaseRunner, /question\.answer|correct_answer|is_correct/, "published bank runner must not inspect answer keys locally");

console.log("OK: published-only bank reads; legacy answer oracle disabled; authenticated server-side scoring.");
