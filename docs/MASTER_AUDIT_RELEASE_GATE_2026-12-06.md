# Master Audit & Release Gate — SNBT Learning Center
Tanggal audit: 6 Desember 2026 (UTC+7)
Repository: Shinsude/SuksesSNBT
Production: https://suksessnbt.vercel.app/
Branch dasar dokumentasi: integrasi-snbt-learning-center-2026-11 @ 396b7d39fd0b995481b5b21f93c7cdf591321cb5

## Keputusan rilis
**NO-GO.** Jangan menyatakan sistem siap rilis. Audit browser read-only pada Production menemukan /latihan.html mengembalikan 404 walaupun file ada pada main@e457737d8f9a946b63b6172516f6b675bb7e2a67 dan deployment Production READY menggunakan SHA tersebut. Akar mismatch serving/deployment belum ditentukan. Tidak ada merge, Production deploy, perubahan DNS, Vercel Production config, DDL, Auth config, atau deploy Edge Function dalam audit ini.

## Bukti langsung

### GitHub PR dan CI
- PR #11 rate-limit: https://github.com/Shinsude/SuksesSNBT/pull/11 — Open, Draft; head 862888798cdeb9d3981095d285bbe7e2bdeb5141; 11 ahead / 1 behind dari integration; CI run #46874692557 success. CI mencakup kontrak statis rate limit; bukan runtime DB/load test.
- PR #12 SEO metadata: https://github.com/Shinsude/SuksesSNBT/pull/12 — Open, non-Draft; head 52f3b27d34821441fb44e49f1616d47609e1e86f; 35 ahead / 1 behind; CI run #47547494741 success. CI tidak menghilangkan ancestry drift.
- PR #15 Website User: https://github.com/Shinsude/SuksesSNBT/pull/15 — Open, Draft; head 649e8868a3b326aa596d42404913064249c77d99; 14 ahead / 0 behind main; tidak ada PR CI run pada exact head.
- PR #16 SEO foundation: https://github.com/Shinsude/SuksesSNBT/pull/16 — Open, Draft; head fe2fe3327bb87a9fb99f78f3bb1bf9044acff397; tidak ada PR CI run pada exact head.
- PR #17 Admin profile editing: https://github.com/Shinsude/SuksesSNBT/pull/17 — Open, non-Draft; head faaf1d8248bc26938437509f4259b24d2a02d298; 5 ahead / 0 behind; CI run #47483481603 success.
- PR #18 Admin dashboard exact statistics: https://github.com/Shinsude/SuksesSNBT/pull/18 — Open, non-Draft; head 07f0bfe084b5090fc31f808f5480607767e404f3; 4 ahead / 0 behind; CI run #47552574909 success.
- PR #19 Admin seven-subtest taxonomy: https://github.com/Shinsude/SuksesSNBT/pull/19 — Open, non-Draft; head e0b4e9547649b13c348c5a4871d8b8b2fe7a343a; 4 ahead / 0 behind; CI run #47552705104 success.
- PR #14 QA Admin regression: Open, non-Draft; #13 restore Supabase migration history: Open, Draft; #10/#9 documentation PRs open. These require separate review; not all were independently re-fetched in this audit.

### Vercel
- Project suksessnbt: prj_5STvR3tzQbn2Mg43E884GVsIr6Nh. Production domain verified: suksessnbt.vercel.app.
- Latest listed Production deployment: READY, deployment dpl_5shydf3k1zsooZhLVSe6FLbKa7p3, commit main e457737d8f9a946b63b6172516f6b675bb7e2a67. This is not proof of runtime route health.
- PR #18 Preview READY deployment dpl_38GsKR5t5dEsFukf6ubpkb5CkXRC at https://suksessnbt-la67wrwuj-ai-ced3.vercel.app, commit 07f0bfe084b5090fc31f808f5480607767e404f3.
- PR #19 Preview READY deployment dpl_6Q4sWT96CYdZb2Tp8hcSFV8WDktB at https://suksessnbt-nolnvufte-ai-ced3.vercel.app, commit e0b4e9547649b13c348c5a4871d8b8b2fe7a343a.
- Project SSO protection enabled for all deployments except custom domains. Preview READY must not be treated as browser E2E.

### Production browser smoke QA (read-only)
Run: https://agent.tinyfish.ai/runs/79f9c10a-ef64-4a51-81da-a0ac263cfd2f
- Homepage: loads.
- /materi.html: loads; seven subtest cards visible.
- /latihan.html: 404 NOT_FOUND, despite source file being present on main and Production deployment commit.
- /tryout.html: redirects to /login.html.
- /login.html: loads; Google login button visible. OAuth completion not tested.
- /admin.html: 404. This alone does not establish authorization correctness.
- /dashboard.html: loads at URL level; authenticated/unauthenticated data isolation not tested.
- No visible runtime errors reported. No forms submitted and no data changed.

### Supabase (read-only)
Project: yogtbxautvovqazmthwn, URL https://yogtbxautvovqazmthwn.supabase.co, status ACTIVE_HEALTHY, PostgreSQL 17.11.
- All 7 inspected public tables have RLS enabled: admin_audit_logs, app_settings, learning_materials, profiles, progress_entries, question_banks, questions.
- profiles and progress_entries policies bind access to auth.uid(); admin policies use app_metadata role/admin claims.
- Supabase issues: leaked-password protection disabled (warning); duplicate indexes on public.questions (warning); multiple permissive SELECT policies on learning_materials and question_banks (performance warnings).
- Edge Functions active: student-practice-preview v6 verify_jwt=false; admin-api-preview v4 verify_jwt=true; admin-api v9 verify_jwt=true.
- student-practice-preview uses service key and public unauthenticated question/catalog and answer-check endpoints. Response source excludes correct_answer; rate limiting is not present in deployed v6 source.
- PR #11 proposes atomic DB-backed fixed-window rate limiting (15/question, 80/bank, 5 minutes, HMAC identity, CF-Connecting-IP, 429/Retry-After) but migration has not been run and function has not been deployed. CI run #46874692557 passed static contract checks only.
- admin-api validates JWT with auth.getUser() and authorizes using app_metadata. CRUD save/delete paths call audit helper without consistently rolling back/aborting on audit insert failure; inspect before release.
- No secrets were copied into this report. Publishable key metadata was inspected only to confirm key types; no service-role key was requested or exposed.

## Status per module

| Module | Status | Evidence / gap |
|---|---|---|
| Website User | FAIL | Production smoke finds /latihan.html 404; PR #15 Draft and no exact-head PR CI |
| Website Admin | BLOCKED | PR #17/#18/#19 CI PASS, previews READY; browser authenticated CRUD/role regression not run; Production /admin.html 404 |
| APK User | PASS (debug build only) | Android workflow run #47552629202 success: SDK setup, identity validation, debug APK build, package/signature verification, artifact upload. Release signing/store rollout NOT TESTED |
| APK Admin | NOT TESTED | No independently verified Admin APK build artifact/run in this audit |
| SEO | BLOCKED | PR #12 CI PASS but 35 ahead / 1 behind; PR #16 Draft with no exact-head PR CI; Search Console live validation not done |
| Supabase | BLOCKED | RLS present; Advisor warnings and migration history drift tracked by PR #13; no destructive changes made |
| Auth / OAuth | NOT TESTED | Source contracts in CI; real Google OAuth login/callback/session expiry/revocation not exercised |
| Edge Functions | BLOCKED | Active versions listed; public practice endpoint has no deployed rate limit; runtime security/load tests not done |
| Integration | BLOCKED | PR #11/#12 diverged 1 commit behind; admin PRs #17–19 are ahead-only; cross-client API compatibility not E2E tested |
| Production / Vercel | FAIL | Production deployment READY but /latihan.html returns 404 in browser; Preview READY only for branches noted above |

## P0/P1/P2 remediation matrix

| Priority | Finding / required action | Single owner | Acceptance evidence |
|---|---|---|---|
| P0 | Fix /latihan.html Production 404 and identify why deployed static asset is not served although main source contains it | Website User maintainer | Verify exact Production alias returns 200; CTA click works; browser retest |
| P0 | Merge/reconcile PR #11 ancestry, review migration against actual migration ledger, apply only in isolated test DB, test proxy IP header and concurrency before release | Supabase/Edge Function maintainer | Migration ledger parity; runtime tests; abuse/load test; 429 and Retry-After observed; no answer key in payload |
| P0 | Resolve PR #12 one-commit base drift and run exact-head CI after reconciliation | SEO maintainer | 0 behind; exact-head CI success; preview route/browser checks |
| P0 | Make admin audit logging fail closed or otherwise guarantee atomic business mutation + audit record | Admin API maintainer | Tests force audit insert failure; mutation rolled back/no partial state; all CRUD paths covered |
| P1 | Complete Website User PR #15 and exact-head CI; test login/Google callback, dashboard, progress/history, PWA offline and protected routes | Website User maintainer | CI + authenticated browser E2E |
| P1 | Complete Admin PR #17–19 review and regression on authenticated Admin Preview; confirm role claims, pagination, seven-subtest API validation, audit trail | Admin maintainer | E2E CRUD, role-negative tests, >10k pagination fixture, audit verification |
| P1 | Reconcile migration history PR #13 with live ledger without altering Production until explicit approval | Supabase maintainer | Exact ledger comparison and reviewed migration plan |
| P1 | Build and inspect Admin APK separately; run device/emulator login, navigation and API contract tests | Android Admin maintainer | Debug APK artifact, package/signature check, device QA |
| P1 | Test OAuth and token/session lifecycle, RLS cross-user negative access, function rate limit, key exposure scan | Auth/Security maintainer | Automated negative tests and documented results |
| P2 | Finish SEO editorial/search-console validation and Lighthouse CLS retest | SEO maintainer | GSC live data, sitemap/index coverage, post-fix CWV evidence |
| P2 | Remove duplicate indexes / consolidate overlapping policies only after query plan and policy semantics review | Supabase maintainer | Approved migration, advisors clean, regression tests |

## Architecture and contracts (observed, not a new specification)
- Web clients and Android wrapper consume shared static HTML/JS and Supabase project.
- Supabase Auth issues JWT; admin authorization is checked server-side in Edge Function using auth.getUser() and app_metadata role.
- Public practice preview function uses service-role access for published question bank/question retrieval and answer checking; it must never return correct_answer.
- Admin API actions observed: overview, users, user-access-set, user-detail, progress, content-list, questions-list, material-save, bank-save, question-save, setting-save, delete actions, audit-logs.
- Progress ownership policy uses auth.uid() = user_id; profile ownership uses auth.uid() = id.
- Exact shared API schema for every web/APK client has not been exhaustively reconciled. Do not infer parity from static checks alone.

## Migration / secret / rollback
- No DDL, Auth settings, Edge Function deployment, Vercel Production configuration, DNS, or production data changes were made in this audit.
- Do not run PR #11 migration against Production without explicit approval, migration ledger reconciliation, isolated DB validation, and a reviewed rollback.
- Do not drop duplicate indexes or policies solely from advisor warnings.
- Never put service_role/secret keys in browser or Android app; keep only publishable/anon credentials in public clients.
- Rollback for code: revert the reviewed PR commit and restore prior deployment only after owner approval. Database rollback must be a separately reviewed migration; never drop rate-limit state/table while any function version depends on it.
- Release remains NO-GO until P0 items close and P1 owner acceptance evidence is attached.

## Explicitly not tested
Authenticated user/admin E2E; real Google OAuth; device QA for either APK; Android release signing; full console/network inspection; live GSC import; post-fix Lighthouse; runtime Edge Function abuse/load/concurrency; JWT revocation/session expiry; cross-user RLS negative tests; complete Supabase migration ledger reconciliation; full source review of every route and every API call.
