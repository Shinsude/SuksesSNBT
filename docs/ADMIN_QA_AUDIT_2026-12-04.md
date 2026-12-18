# Website Admin QA Audit — 2026-12-04

## Scope and safety boundary

Repository: `Shinsude/SuksesSNBT`  
Base branch: `integrasi-snbt-learning-center-2026-11`  
Audit branch: `qa/admin-audit-regression-2026-12-04`

This is a source, schema, policy-advisor, and deployment-configuration audit. It is **not** evidence that authenticated live CRUD has passed. No admin account was created, no production role was changed, and no production database write was performed.

## Deployment and integration evidence

- Vercel Preview deployment: READY, branch `integrasi-snbt-learning-center-2026-11`, commit `1384c85b66ee15a04e13046d7c29da59e0b99d14`.
- Admin entry point: `/admin.html`; the owner confirmed browser access and reported the Dashboard/navigation checks passed 5/5.
- Supabase project health: active; Preview Edge Function `admin-api-preview` active, version 4, JWT verification enabled.
- Production Edge Function `admin-api` active, version 9. This audit did not deploy or modify it.
- The repository contains `supabase/functions/admin-api/index.ts`. The hosted Preview function source was retrieved and compared byte-for-byte with that repository file; the contents match. The hosted Preview function remains separately versioned (active version 4), so future deployments still need explicit source/version tracking.

## Feature audit

| Area | Source/schema evidence | Status |
|---|---|---|
| Dashboard counts and recent activity | `overview` action exists; profile count, progress count, recent entries and last-30-day count are queried | Partial: average and activity breakdown are computed from at most 10,000 fetched rows |
| User list/detail/search | Auth list, profile name lookup, detail and progress history exist | Partial: no profile-edit or role-management action; no dedicated status/role filter controls |
| User activation/deactivation | Auth ban/unban action with audit attempt and rollback exists | Source present; live safe test not run |
| Learning materials | list/save/update/delete and publication status exist | Partial: no Storage upload flow or in-admin content preview found |
| Question banks/questions | list/save/update/delete; options, correct answer and difficulty validation exist | Partial: no bulk import; subject is free text rather than enforced 7-subtest taxonomy |
| Tryout management | progress rows distinguish `tryout` and `latihan` | Gap: no dedicated tryout configuration/management UI or API action found |
| App settings | JSON settings list/save/update/delete exists | Partial: generic key/value editor; no typed application settings UX |
| Admin auth/API | JWT token is verified with Auth getUser; role reads app_metadata; non-admin receives 403; missing token receives 401 | Source present; live unauthorized test not run |
| Audit and rollback | create/update/delete and account-access mutations attempt audit; code contains compensating rollback on audit failure | Source present; fault-injection test not run |
| RLS/schema | RLS enabled on all seven inspected public tables | Configured; no live end-user CRUD verification |
| Responsive/accessibility | responsive breakpoints and focus-visible styles exist | Source-only review; keyboard/screen-reader/device tests remain |
| Admin API integration | Frontend invokes Preview vs Production function based on hostname | Risk: hosted Preview source parity not established |

## Database advisor findings

- Warning: leaked-password protection is disabled.
- Warning: duplicate indexes on `public.questions` (`questions_bank_order_idx`, `questions_bank_sort_idx`).
- Warning: multiple permissive SELECT policies on `learning_materials` and `question_banks` (admin policy plus published-content read policy).
- Info: `admin_audit_logs` has RLS enabled and no client policies; this is intentional because access is through the privileged API.
- Info: seven indexes are currently unused according to advisor telemetry. No index was dropped.

No schema, RLS, Auth settings, data, or Edge Function was changed during this audit.

## Regression coverage added

`scripts/verify_admin_regression.js` checks source contracts for:
- Create/read/update/delete routes for materials, banks, questions and settings.
- Admin bearer-token validation and app_metadata role enforcement.
- Denial of non-admin requests in the API source.
- Audit-before-success behavior and compensating rollback paths.
- Question option uniqueness and correct-answer membership validation.
- Existing page/nav and responsive/accessibility hooks.

These are **static contract tests**, not live database CRUD tests. They must not be reported as proof of end-to-end persistence.

## Required live QA before completion

Use only the Preview environment and owner-approved test records:
1. Authenticate as an existing authorized Preview administrator; do not bootstrap or create another admin.
2. Exercise create/read/update/delete for each supported resource using uniquely named disposable records.
3. Verify each persisted row by re-reading through the Admin API and then clean up the test records.
4. Force audit insert failure in an isolated Preview test harness and verify create/update/delete/account-access compensation. Never induce failure against Production.
5. Call the Preview API with no token, invalid token, and a valid non-admin token; expect 401, 401, and 403 respectively.
6. Verify materials are visible to Website User only after publication; verify questions are exposed only according to the student-practice access contract.
7. Test desktop/tablet/mobile, keyboard-only navigation, focus visibility, labels, and status announcements.
8. Verify Preview Edge Function source exactly matches the reviewed repository implementation before any deployment.

## Exit criteria

Website Admin is not complete until the missing feature gaps above are implemented or explicitly descoped, all live Preview tests pass, cleanup is confirmed, and CI plus authenticated browser QA evidence is recorded. Production changes require separate explicit approval from Master and the owner.
