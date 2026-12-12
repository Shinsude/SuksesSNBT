# Website Admin Release Readiness Audit — 2026-12-12

## Scope and safety
Read-only repository, Vercel deployment metadata, and Supabase metadata review. No Production code, deployment, Auth, database, RLS, secrets, or data were changed. No PR was merged. No live CRUD or destructive test was run.

## Repository and release baseline
- Repository: `Shinsude/SuksesSNBT`
- Audited working branch: `integrasi-snbt-learning-center-2026-11`
- Audited working SHA: `396b7d39fd0b995481b5b21f93c7cdf591321cb5`
- GitHub `main` SHA: `e457737d8f9a946b63b6172516f6b675bb7e2a67`
- GitHub compare: branch is **diverged**, 298 commits ahead and 23 behind main (298 commits in comparison; merge base `afc079e4433c3c5e76525b9607cf269f89badf45`). Do not merge or rebase blindly; reconcile the 23 main commits and inspect overlapping files first.
- Vercel Preview deployment: `dpl_GbHp817P3Fi6k8VRGD4PV9vsPqpF`, state READY, URL https://suksessnbt-axy8ca2gv-ai-ced3.vercel.app
- Preview deployment source SHA: `1384c85b66ee15a04e13046d7c29da59e0b99d14`, not the audited branch SHA. Preview is stale relative to the current branch.
- Production URL: https://suksessnbt.vercel.app/ (not modified).

## Admin surfaces found
Seven views in `admin.html`: overview, users, progress, materials, questions, settings, audit. `js/admin.js` wires navigation, load states, user and progress paging, CSV export, content forms, confirmation before deletes, and audit listing. `css/admin.css` contains responsive breakpoints at 850px, 640px, 600px, 520px, and 480px plus focus-visible styles.

## Verified implementation contracts (source review only)
- Browser session is checked with Supabase Auth `getUser()`; logout handler exists.
- Edge Function `admin-api` validates bearer JWT with Auth `getUser(token)`.
- Server-side admin gate checks `app_metadata.role === "admin"` or `app_metadata.admin === true`; it does not trust `user_metadata` for admin role.
- CRUD action routes exist for materials, question banks, questions, settings, user access, and audit listing.
- Audit writes are followed by compensating rollback paths for content CRUD and account access changes.
- Question validation checks option count, nonempty values, uniqueness, and correct answer membership.
- User self-disable and primary owner disable protections exist.
- Source review does not establish live authorization, database transaction, rollback, or end-user integration success.

## Open admin PRs at audit time
- #14 QA audit and regression source contracts — open
- #17 audited user profile editing — open
- #18 exact dashboard statistics beyond 10,000 progress rows — open
- #19 seven-subtest taxonomy — open
- #20 master audit and release gate — open/draft
All target the integration branch where indicated. Do not treat open PRs as part of the audited branch until merged. Their CI must be rechecked at the current head before release.

## Permission matrix (source-level)
| Capability | Admin | Participant / unauthenticated | Evidence status |
|---|---|---|---|
| Dashboard and admin views | Allowed after server gate | Denied by server gate | Source review |
| Participant listing/detail | Allowed | Denied by server gate | Source review |
| Participant enable/disable | Allowed with self/owner guards | Denied by server gate | Source review |
| Material/bank/question/settings CRUD | Allowed after server gate | Denied by server gate | Source review |
| Audit log read | Allowed after server gate | Denied by server gate | Source review |
| Role assignment | Not exposed in current UI/API contract | Not available | Not implemented |
| Tryout configuration/scheduling | No dedicated admin module/API found | Not available | Not implemented |

## Release blockers
1. **P0 — branch/Preview mismatch:** current branch is 23 commits behind and 298 ahead of main; Preview deploy SHA is 1384c85..., not branch SHA 396b7d.... Baseline is not reconciled or verifiably deployed to Preview.
2. **P1 — exact dashboard stats:** audited branch API still queries at most 10,000 progress rows for average score and activity breakdown. PR #18 contains the intended paginated correction but is still open.
3. **P1 — profile editing and seven-subtest taxonomy:** changes are in open PRs #17 and #19, not confirmed in integration branch.
4. **P1 — tryout administration:** no dedicated configuration, scheduling, participant assignment, duration, or lifecycle module/API found. Existing progress rows can report activity type but are not a tryout management system.
5. **P1 — materials Storage:** upload and in-panel preview not found.
6. **P1 — question bulk import/export:** no complete bulk import/export workflow found.
7. **P1 — live integration and security tests:** no authenticated browser E2E with real admin/non-admin sessions, real Preview CRUD, authorization matrix, audit failure injection, or rollback verification was performed.
8. **P1 — Supabase audit unavailable:** Supabase project was reported hibernated; the Security Advisor response reported checks unavailable. This is not a clean security assessment. Prior known policy overlap/index findings remain pending revalidation.
9. **P1 — Website User integration:** source has published content contracts, but no live publish/unpublish propagation and no black-box test proving answer keys/explanations are withheld from participant-facing endpoints.
10. **P2 — role policy:** role assignment must remain unavailable until owner-approved role model and least-privilege matrix exist.

## Test evidence
- GitHub Actions `Verify SuksesSNBT` on audited branch SHA `396b7d39...`: completed, conclusion success.
- Existing CI includes static site, Android config, JS syntax, content, interactions, student practice security contracts, progress sync, auth contracts, and admin source contracts.
- Prior manual user check: Admin page opened, dashboard rendered, seven menus visible, menu navigation worked, no blank/error page (5/5). This is a prior manual check, not a full E2E run for this SHA.
- No package manifest was found at repository root during this audit; a package-manager production build/lint command was therefore not established.
- No Playwright/browser E2E, authenticated API test, database CRUD, RLS/grants live review, or mobile device test is claimed.

## API contract inventory (observed)
The Admin Edge Function uses POST JSON with bearer JWT and action names including: `overview`, `users`, `user-access-set`, `user-detail`, `progress`, `content-list`, `questions-list`, `material-save`, `bank-save`, `question-save`, `setting-save`, corresponding delete actions, and `audit-logs`. Admin authorization is server-side. Exact payloads and field schemas should be maintained alongside the function; this inventory is not a substitute for an OpenAPI schema.

## Rollback and change control
- No schema migration or live data change was made by this audit.
- Code rollback: revert the dedicated PR/commit after reviewing downstream dependencies; do not reset shared integration history.
- Supabase changes: use forward corrective migrations with reviewed rollback scripts; never apply to shared/Production project without explicit approval.
- Preview deploy: redeploy only after branch SHA reconciliation and explicit Preview approval; do not alias or promote to Production.
- Preserve all open team PRs and reconcile diffs before any merge.

## Release decision
**NOT READY.** The current integration branch is not synchronized with main, Preview is stale, and tryout administration, Storage upload, bulk question workflows, live security/CRUD/E2E validation, and Website User propagation remain unverified or incomplete. This document intentionally does not mark source-level checks as live feature acceptance.
