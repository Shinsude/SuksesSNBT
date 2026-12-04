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
assert.doesNotMatch(api, /select\("id,bank_id,prompt,options,correct_answer/, "question payload must never select correct_answer");
assert.match(api, /action === "check-answer"/, "server must provide answer checking");
assert.match(api, /select\("id,options,correct_answer,explanation"\)/, "answer key may only be selected for answer checking");
assert.doesNotMatch(api, /is_correct: isCorrect,[\\s\\S]{0,120}correct_answer/, "student answer-check response must not return the answer key");
assert.match(api, /eq\("id", questionId\)\.eq\("bank_id", bankId\)/, "answer checking must scope question to the requested bank");
assert.match(api, /cf-connecting-ip/, "rate limiting must use the Cloudflare client IP header");
assert.match(catalog, /action: "catalog"/, "student catalog must call the practice API");
assert.match(runner, /action: "question"/, "database practice must load questions from the API");
assert.match(runner, /action: "check-answer"/, "database practice must check answers through the API");
const databaseRunner = runner.split("const databaseBankId")[1]?.split("const isValid")[0] || "";
assert.ok(databaseRunner, "database runner branch must exist");
assert.doesNotMatch(databaseRunner, /question\.correct_answer|question\.answer/, "database runner must not compare answer keys locally");

console.log("OK: published-only question banks; no answer keys in student question payload; server-side answer validation and bank scoping.");
