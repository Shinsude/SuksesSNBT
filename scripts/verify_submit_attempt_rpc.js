#!/usr/bin/env node
"use strict";

const assert = require("node:assert/strict");
const fs = require("node:fs");

const read = (path) => fs.readFileSync(path, "utf8");
const bootstrap = read("supabase/migrations/20261225053904_add_submit_attempt_rpc.sql");
const scoring = read("supabase/migrations/20261225054445_harden_submit_attempt_rpc.sql");
const questions = read("supabase/migrations/20261225054642_publish_safe_questions_rpc.sql");
const lockWrites = read("supabase/migrations/20261226000000_lock_progress_writes_to_rpc.sql");
const android = read("android/app/src/main/java/id/suksessnbt/app/MainActivity.kt");
const repository = read("android/app/src/main/java/id/suksessnbt/app/SnbtRepository.kt");
const questionBank = read("android/app/src/main/java/id/suksessnbt/app/QuestionBank.kt");
const webPractice = read("js/latihan.js");
const legacyPractice = read("supabase/functions/student-practice-preview/index.ts");
const publishedBankRunner = read("js/latihan-paket.js");
const publishedBankHtml = read("latihan-paket.html");
const publishedBankOnly = publishedBankRunner.slice(publishedBankRunner.indexOf("async function runPublishedBank()"));
const webTryout = read("js/tryout.js");
const progressSync = read("js/progress-sync.js");
const roomDatabase = read("android/app/src/main/java/id/suksessnbt/app/SnbtDatabase.kt");
const androidGradle = read("android/app/build.gradle");

assert.match(bootstrap, /create or replace function public\.submit_attempt/);
assert.match(scoring, /auth\.uid\(\)/);
assert.match(read("supabase/migrations/20261225055709_reject_anonymous_submit_attempt.sql"), /is_anonymous/);
assert.match(scoring, /p_activity_type not in \('latihan', 'tryout'\)/);
assert.match(scoring, /revoke all on function public\.submit_attempt[\s\S]*from public, anon/i);
assert.match(scoring, /grant execute on function public\.submit_attempt[\s\S]*to authenticated, service_role/i);
const scoringResponse = scoring.split("return jsonb_build_object")[1] || "";
assert.doesNotMatch(scoringResponse, /review|correct_answer|explanation/i,
  "scoring RPC must not return answer keys or explanations");

assert.match(questions, /returns table/i);
assert.match(questions, /b\.status = 'published'/);
const safeQuestionSql = questions.replace(/^\s*--.*$/gm, "");
assert.doesNotMatch(safeQuestionSql, /correct_answer|explanation/i,
  "public question RPC must omit answer keys and explanations");
assert.match(questions, /set search_path = ''/);

assert.match(lockWrites, /revoke insert, update, delete[\s\S]*from anon, authenticated/i);
assert.match(lockWrites, /drop policy if exists "Users can create their own progress"/);
assert.match(android, /FLAG_SECURE/);
assert.match(android, /repository\.submitAttempt\(/);
assert.match(repository, /rest\/v1\/rpc\/get_published_questions/);
assert.match(repository, /rest\/v1\/rpc\/submit_attempt/);
assert.doesNotMatch(repository, /rest\/v1\/progress_entries\?on_conflict/,
  "Android must not directly write calculated scores");
assert.match(questionBank, /Math\.round\(correct\.coerceIn\(0, total\)/);
assert.match(webPractice, /supabase\.rpc\("get_published_questions"/);
assert.match(webPractice, /supabase\.rpc\("submit_attempt"/);
assert.match(webTryout, /get_published_questions/);
assert.match(webTryout, /submit_attempt/);
assert.doesNotMatch(progressSync, /\.upsert\(/,
  "local browser scores must not be uploaded as authoritative server scores");


assert.match(legacyPractice, /if \(action === "check-answer"\)\s*\{\s*return fail\("Pemeriksaan jawaban langsung telah dinonaktifkan\.[^"]*", 410\);/);
assert.doesNotMatch(legacyPractice, /correct_answer|explanation|enforceLimit/,
  "legacy public function must never expose or check answer keys");

assert.match(publishedBankRunner, /const client = window\.snbtSupabase/);
assert.match(publishedBankRunner, /client\.auth\.getSession\(\)/);
assert.match(publishedBankRunner, /user\.is_anonymous/);
assert.match(publishedBankRunner, /client\.rpc\("submit_attempt"/);
assert.match(publishedBankRunner, /Lewati Soal/);
assert.doesNotMatch(publishedBankOnly, /correct_answer|\.answer\b/,
  "published bank runner must not contain or inspect answer keys");
assert.match(publishedBankHtml, /<script src="js\/latihan-paket\.js" defer><\/script>/);
console.log("OK: published question payloads omit answer keys; authenticated RPC scoring; no direct progress writes; Android screenshot protection and score rounding.");
