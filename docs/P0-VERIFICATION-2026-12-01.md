# P0 Verification — 2026-12-01

## Scope and safety

This verification was performed against the GitHub integration branch and its Vercel Preview deployment. No changes were made to `main`, the production database schema/data, Supabase Auth settings, or production Edge Functions.

## Git and release baseline

- Repository: `Shinsude/SuksesSNBT`
- Integration branch: `integrasi-snbt-learning-center-2026-11`
- Integration HEAD at verification: `d1f539f3c21c8e2b7607134b570a753c1fdd2d43`
- Main HEAD: `e457737d8f9a946b63b6172516f6b675bb7e2a67`
- GitHub compare: `main...integration` is `diverged`; integration is 296 commits ahead and 23 commits behind main.
- The branch divergence is not safe to resolve with a blind merge. Main contains later public-site/SEO work, while integration contains the student learning-center implementation. Overlapping pages need deliberate content-level reconciliation.
- Branch protection was previously verified as disabled for both `main` and integration. The connected GitHub actions do not expose a repository-ruleset/branch-protection write operation; this remains a repository-owner action.

## Preview deployment and route smoke test

- Vercel project: `suksessnbt`
- Preview deployment: `https://suksessnbt-h37sw69ca-ai-ced3.vercel.app`
- Deployment state: `READY`
- Source branch: `integrasi-snbt-learning-center-2026-11`
- Source commit: `d1f539f3c21c8e2b7607134b570a753c1fdd2d43`
- The preview is protected by Vercel SSO. An authenticated Vercel fetch was used; protection was not disabled.

HTTP GET smoke checks returned 200 for:
- `/`
- `/materi.html`
- `/latihan.html`
- `/tryout.html`
- `/progres.html`
- `/riwayat.html`
- `/akun.html`
- `/admin.html`
- `/manifest.webmanifest`
- `/service-worker.js`
- `/js/riwayat.js`
- `/js/auth.js`

This is a route/resource smoke test, not full browser interaction QA. Authenticated student/admin workflows, Google OAuth callback in the deployed preview, form mutations, mobile layout, and offline behavior still require browser/device testing.

## Supabase state

Project `yogtbxautvovqazmthwn` is `ACTIVE_HEALTHY` in `ap-southeast-1`.

Applied migration history contains eight versions:
- `20261114100705` — `snbt_user_progress`
- `20261115181922` — `harden_snbt_table_permissions`
- `20261124014412` — `create_admin_content_management`
- `20261124014622` — `lock_content_tables_to_admin_and_index_owners`
- `20261124014643` — `optimize_content_admin_rls_policies`
- `20261124020338` — `publish_learning_content_read_access`
- `20261124020432` — `keep_answer_keys_private`
- `20261124021643` — `admin_audit_trail_and_content_indexes`

The integration branch tracks only two migration files, with different version identifiers. This is migration-history drift. Do not run migrations or fabricate historical SQL until the exact deployed schema and migration contents are reconciled.

### Current Supabase advisor findings

- Leaked-password protection is disabled.
- Duplicate indexes: `public.questions` has identical `questions_bank_order_idx` and `questions_bank_sort_idx`.
- Multiple permissive SELECT policies exist for `authenticated` on `public.learning_materials` and `public.question_banks`.
- Security, performance, and health checks completed; the listed findings are warnings, not proof that the project is clean.

No schema, data, RLS, or Auth setting was changed during this verification.

## Edge Function source parity and exposure

- `student-practice-preview`: deployed v6 source exactly matches the integration-branch source. It has `verify_jwt=false`; the public `check-answer` action returns correctness feedback and has no distributed rate limit. This is a brute-force/answer-enumeration risk. Do not treat the endpoint as production-hardened.
- `admin-api`: deployed production v9 does not match the integration-branch source (94 differing source lines in the current comparison).
- `admin-api-preview`: deployed v4 source exactly matches the integration-branch `supabase/functions/admin-api/index.ts`.
- Do not deploy the preview admin function over production without a separate reviewed release approval and end-to-end admin regression test.

## Remaining P0 release blockers

1. Enable GitHub branch protection/rulesets for `main` and the integration/release branch: require PRs and the `verify` check; block force-push and deletion.
2. Reconcile the 23 main-only commits with integration by reviewing overlapping files; do not merge the divergent branches blindly.
3. Reconstruct and reconcile all eight applied Supabase migrations against the two repository files and actual schema before migration work.
4. Review and align production `admin-api` with the reviewed source through a controlled release.
5. Add a reliable distributed rate limit to public practice answer checking and test answer-key privacy/abuse controls.
6. Enable leaked-password protection after reviewing the Auth impact and communicating any password-reset implications.
7. Complete authenticated browser QA, Google OAuth, admin CRUD/audit, student progress sync, mobile, and offline tests.
8. Re-run full integration QA after the above fixes; only then declare P0 closed.

## Verification conclusion

P0 is **not closed**. Integration CI and the Vercel Preview deployment are healthy, and all sampled static routes/resources returned HTTP 200. Production release remains blocked by branch divergence/protection, migration drift, production Edge Function parity, public answer-check rate limiting, Auth hardening, and incomplete interactive browser QA.
