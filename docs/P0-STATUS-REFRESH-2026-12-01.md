# P0 Status Refresh — 2026-12-01

## Scope and safety

Read-only re-verification of GitHub, Supabase, and Floot state on 2026-12-01. No changes were made to `main`, Supabase production schema/data/Auth settings, or production Edge Functions. This document is proposed on a documentation-only branch.

## Connected platform inventory

- GitHub repositories visible under the connected owner: 5 — `Shinsude/SuksesSNBT`, `Shinsude/cangcilung`, `Shinsude/romin-dashboard`, `Shinsude/ruang-curhat`, and `Shinsude/rekomendasiprodukshopee`. Only `SuksesSNBT` is the SNBT repository in this inventory.
- Vercel projects visible in the connected team: 4 — `suksessnbt`, `curhatonline`, `cangcilung`, and `rekomendasiprodukshopee`. The SNBT project is `suksessnbt` (project ID `prj_5STvR3tzQbn2Mg43E884GVsIr6Nh`).
- Supabase projects visible in the connected account: 1 — `supabase-aero-candle` (project ref `yogtbxautvovqazmthwn`), active and healthy.
- Floot projects visible: 2 — `SNBT Learning Center` (student website, not Admin/APK) and `Fajrin Agency Sales Dashboard` (unrelated).

## Git baseline

- Repository: `Shinsude/SuksesSNBT`
- Main HEAD: `e457737d8f9a946b63b6172516f6b675bb7e2a67`
- Integration HEAD: `09f44f2d7b7c32755d54970e0d10eec19062082e`
- Merge base: `afc079e4433c3c5e76525b9607cf269f89badf45`
- Compare result: diverged; integration is 297 commits ahead of main and 23 commits behind main.
- The 23 main-only commits must be reconciled by file/feature review; do not merge the branches blindly.
- PR #8 is closed and merged at `09f44f2d7b7c32755d54970e0d10eec19062082e`.
- PR #8 workflow `Verify SuksesSNBT` completed successfully. Its 11 core verification steps passed, including links/PWA, Android TWA config, JavaScript syntax, question-bank validation, tryout interactions, question-bank security checks, progress ownership/offline retention, auth/redirect wiring, and Admin authorization/CRUD/audit contracts.
- Current integration HEAD has a successful Vercel status. The PR workflow-run listing for the merge commit itself is empty; the successful CI evidence above belongs to PR #8's head commit.

### Other active branch map

Current comparisons against `main` and integration:

| Branch | Versus `main` | Versus integration | File-level signal |
|---|---:|---:|---|
| `feature/student-learning-center` | 3 ahead / 0 behind | 26 ahead / 297 behind | Only 3 files differ from main: `dashboard.html`, `js/riwayat.js`, `riwayat.html`. It is a small isolated history addition, not the current integration baseline. |
| `pengembangan-snbt-learning-center` | 13 ahead / 50 behind | 13 ahead / 324 behind | 43 changed files, concentrated in practice/tryout packages, CSS, question data, offline page and service worker. It is substantially stale relative to integration and must not be merged wholesale. |

The 23 main-only commits include public-facing content/SEO work (for example `contoh-soal-snbt.html`, `kamus-istilah-snbt.html`, `panduan-snbt.html`, `sitemap.xml`) and expanded subtest lesson pages. High-overlap reconciliation surfaces include `index.html`, `materi.html`, `css/materi.css`, and the `materi/*` lesson files. Preserve the public-site/SEO additions while reconciling them with the student learning-center navigation and content; resolve each overlapping file deliberately.

The branch comparisons show that `feature/student-learning-center` and `pengembangan-snbt-learning-center` are parallel/stale work lines. Freeze them as read-only references until their unique changes are either deliberately ported or explicitly retired. No branch merge was performed.

### Branch protection

- Repository rulesets endpoint returned an empty list.
- Reading classic branch protection for `main` returned HTTP 403 (connected GitHub integration lacks access).
- Therefore classic branch-protection status is **not verified** in this audit. The earlier statement that it was disabled must not be treated as newly re-confirmed. Repository owner must verify/enable protections in Settings.

## Supabase state

Project `yogtbxautvovqazmthwn` is `ACTIVE_HEALTHY`, region `ap-southeast-1`, PostgreSQL 17.11.

Applied database migration history contains eight versions:
- `20261114100705` — `snbt_user_progress`
- `20261115181922` — `harden_snbt_table_permissions`
- `20261124014412` — `create_admin_content_management`
- `20261124014622` — `lock_content_tables_to_admin_and_index_owners`
- `20261124014643` — `optimize_content_admin_rls_policies`
- `20261124020338` — `publish_learning_content_read_access`
- `20261124020432` — `keep_answer_keys_private`
- `20261124021643` — `admin_audit_trail_and_content_indexes`

The integration branch's `supabase/migrations` directory currently contains only two SQL files, corresponding in purpose but not version identifiers to the first two migration entries. The remaining six applied migrations have no corresponding files in that directory. This is migration-history drift; do not fabricate historical migration SQL or apply a reconstructed migration until the live schema, migration history, and source SQL have been reconciled.

### Current Advisor findings

- Leaked-password protection is disabled (security warning).
- `public.questions` has duplicate indexes `questions_bank_order_idx` and `questions_bank_sort_idx`.
- `public.learning_materials` and `public.question_banks` each have multiple permissive authenticated SELECT policies: admin management and published-content read policies.
- `public.admin_audit_logs` has RLS enabled with no policies (informational finding; may be intentional service-role-only access).
- Seven indexes are currently reported unused (informational; do not drop without workload analysis).
- Security, performance, and health Advisor checks completed.

Read-only inspection of `pg_policies` confirmed that admin policies rely on `app_metadata`, while student progress/profile policies enforce `auth.uid()` ownership. No policy changes were made.

## Edge Function source parity and exposure

- `student-practice-preview` is active, version 6, with `verify_jwt=false`. Its deployed source matches the integration branch source. It uses a service-role/secret key server-side, exposes published question catalogs and question text/options, and has a public `check-answer` action. The response does not return the stored correct answer, but returns correctness feedback and explanation. There is no distributed rate limit in the function source; this creates an answer-oracle/brute-force risk. Do not call it hardened.
- Production `admin-api` is active, version 9, `verify_jwt=true`. Its deployed source differs from the integration branch source (274 deployed lines versus 310 repository lines; source content is not identical).
- `admin-api-preview` is active, version 4, `verify_jwt=true`, and its deployed source exactly matches the integration branch's `supabase/functions/admin-api/index.ts`.
- Do not deploy the preview source over production until a controlled review and authenticated admin regression test are complete.

## Floot inventory

The connected Floot account currently lists two projects:
- `SNBT Learning Center` (`c046b596-40b8-4741-85a7-afe2b91f721f`): a student-facing learning website. Its own project instructions explicitly exclude Admin dashboard and native Android app work. It is not published, has no custom domain, no mobile app ID, and no native build.
- `Fajrin Agency Sales Dashboard`: unrelated to SNBT.

Floot search for SNBT Admin / APK Admin / TemplateMo Celadon returned the student website project and its files, but no separate SNBT Admin project. Therefore the APK Admin project is not yet identified in the connected Floot account. Do not repurpose the student website project.

## P0 blockers

1. Repository owner must verify and enable branch protection for `main` and the intended integration/release branch; current connector cannot read classic protection.
2. Reconcile the 23 main-only commits with integration through file-level review; no blind merge.
3. Reconstruct the six missing migration files from authoritative source/history and reconcile all eight applied migrations with the actual schema.
4. Review production `admin-api` source drift and plan a controlled parity release.
5. Design and test durable distributed rate limiting / abuse controls for the public answer-check endpoint.
6. Enable leaked-password protection after reviewing Auth impact and user communication.
7. Identify the separate Floot APK Admin project (or confirm it was never created); do not alter the student-facing Floot project.
8. Complete authenticated interactive QA for student and admin workflows, Google OAuth, CRUD/audit, progress sync, mobile and offline behavior.
9. Re-run full integration regression after approved remediations.

## Conclusion

P0 remains **OPEN — RELEASE BLOCKED**. The latest CI and Vercel status are successful, but they do not close branch governance, migration drift, production function parity, endpoint abuse protection, Auth hardening, Floot Admin inventory, or authenticated end-to-end QA. No production changes were made.
