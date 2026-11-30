# SNBT Learning Center — Architecture Baseline

**Status:** Approved architecture direction; implementation and P0 closure remain gated  
**Decision date:** 2026-11-30  
**Baseline source:** `main` at `e457737d8f9a946b63b6172516f6b675bb7e2a67`  
**Decision:** Adopt one shared Supabase backend for all SNBT Learning Center products.

## 1. Official architecture

- **GitHub** is the canonical source of application code, SQL migrations, Edge Functions, and integration contracts.
- **Vercel** hosts the web applications and deploys from reviewed GitHub commits.
- **Supabase** is the canonical platform for PostgreSQL, Auth, Row Level Security, and server-side Edge Functions.
- **Website User** and **APK User** are student clients using the same Supabase identity and student-facing data/API contract.
- **Website Admin** and **APK Admin** are administrator clients using the same Supabase identity and admin API contract.
- **Floot** is a development/prototyping environment. Its separate database and authentication are not canonical and must not become a second production identity/data source.

## 2. Identity and authorization contract

- Supabase Auth is the canonical identity provider.
- `public.profiles.id` maps one-to-one to `auth.users.id`.
- Administrative authorization is derived from trusted server-managed `app_metadata`; never trust client-editable `user_metadata` for roles.
- Browser/mobile clients may use only the Supabase publishable/anon key.
- Service-role credentials remain server-side only and must never be embedded in web bundles, APKs, or client configuration.
- All user-owned records must be protected by RLS and ownership checks.
- Admin operations must be enforced server-side in the admin Edge Function/API.
- Answer keys and scoring secrets remain server-side. Student APIs return only question content needed to attempt an exercise; answer-check responses return correctness and explanation, not the answer key itself.

## 3. Data and API ownership

Canonical data domain:
- `profiles`: student/admin profile mapped to Supabase Auth.
- `progress_entries`: per-user learning and practice progress.
- `learning_materials`: published learning curriculum and content.
- `question_banks` and `questions`: question sets and questions; answer keys remain protected.
- `app_settings`: controlled application settings.
- `admin_audit_logs`: server-written administrative audit trail.

Student clients use the student-facing API/RLS contract. Admin clients use the admin API with verified JWT and server-side role checks. Both client types must share the same user identity; do not create separate user tables or parallel login systems for each product.

## 4. Deployment and change control

- Production remains on the current verified production baseline until a reviewed change is approved and tested.
- No direct merge to `main`, no direct Production deployment, and no unreviewed database migration.
- Every schema change must have a versioned migration in GitHub, be reconciled with the Supabase migration registry, and be tested against a non-production environment before production application.
- Every Edge Function deployment must be traceable to a reviewed source commit. Production and Preview function source/version drift must be reconciled before deployment.
- Secrets must be rotated only through an approved controlled procedure; never print secret values in logs, reports, or source control.

## 5. P0 audit findings still blocking closure

1. **Migration history mismatch.** Supabase reports these eight applied migration records:
   - `20261114100705 snbt_user_progress`
   - `20261115181922 harden_snbt_table_permissions`
   - `20261124014412 create_admin_content_management`
   - `20261124014622 lock_content_tables_to_admin_and_index_owners`
   - `20261124014643 optimize_content_admin_rls_policies`
   - `20261124020338 publish_learning_content_read_access`
   - `20261124020432 keep_answer_keys_private`
   - `20261124021643 admin_audit_trail_and_content_indexes`

   Only two migration files were found on the integration branch during this audit: `202611140001_snbt_user_progress.sql` and `20261116000000_harden_snbt_table_permissions.sql`. Their filenames' versions do not match the first two registry versions. The remaining six migration definitions and the exact applied SQL must be recovered/reconciled before any migration is run or reconstructed. Never infer missing SQL from migration names.

2. **Edge Function drift.** Production `admin-api` is v9 and its source hash differs from Preview `admin-api-preview` v4 and the repository source. Preview source matched the repository at audit time. Student practice Preview is v6 with JWT verification disabled; this public-access posture requires an explicit threat-model and abuse-control review before promotion.

3. **Security configuration.** Supabase Security Advisor reports leaked-password protection disabled. `admin_audit_logs` has RLS enabled with no policies; verify that access is intentionally service-role-only. Performance Advisor reports multiple permissive SELECT policies on `learning_materials` and `question_banks`, one duplicate index on `questions`, and seven unused indexes. These are findings to assess, not automatic instructions to change production.

4. **Floot separation.** The identified Floot project is the student learning website and currently uses its own Floot Postgres/authentication. It has no verified Supabase integration and is unpublished. Migrate/replace its auth and data integration only through a planned, tested implementation; do not silently dual-write or split identities.

5. **APK provenance.** The repository audit did not establish complete native source projects for APK User or APK Admin. Both APK source repositories/build pipelines and their current backend endpoints must be identified before integration acceptance.

6. **Auth verification.** Google Login was reported successful in a previous project test, but full current Auth configuration and redirect allowlists still require a recorded verification.

## 6. P0 exit criteria

P0 may be closed only when all are evidenced:
- All repositories, branches, product source projects, and deployed artifacts have an owner and canonical source.
- The baseline commit and branch strategy are documented; stale/divergent branches are reconciled without unreviewed merges.
- All eight database migration records have exact corresponding source SQL or a formally documented recovery record, with hashes and ordering verified.
- RLS, grants, admin role checks, answer-key protection, Auth settings, and public student endpoint abuse controls pass security review.
- Production and Preview Edge Functions are mapped to reviewed source commits; drift is resolved through tested releases.
- Website User, Website Admin, APK User, and APK Admin have documented shared Auth/API contracts and verified build provenance.
- Acceptance checks pass in Preview/staging and no unresolved critical/high-risk issue remains.
- Master explicitly authorizes any production, database, secret, or deployment change.

## 7. Immediate work sequence after this baseline

1. Recover and reconcile the six missing migration definitions plus the two filename/version discrepancies; read-only first.
2. Compare Production/Preview Edge Function source and establish the canonical reviewed source; do not deploy yet.
3. Complete Auth/RLS/grant and student endpoint threat-model review.
4. Identify APK User/Admin source projects and build pipelines.
5. Produce the four-product integration contract and Preview acceptance matrix.
6. Only then propose controlled implementation changes and a separate production release plan.

**Important:** This document records the approved architecture direction. It does not certify P0 completion, authorize database migrations, alter Supabase Auth/RLS, rotate secrets, deploy Edge Functions, merge branches, or change Vercel Production.


## 8. Read-only verification completed — 2026-11-30

### 8.1 Supabase schema, RLS, and grants

Project `yogtbxautvovqazmthwn` is active/healthy in `ap-southeast-1`, PostgreSQL 17.11. All seven application tables listed below have RLS enabled:

| Table | Rows at audit | RLS / observed access posture |
|---|---:|---|
| `profiles` | 2 | Authenticated users can read/create/update only their own row (`auth.uid() = id`) |
| `progress_entries` | 2 | Authenticated users can CRUD only rows whose `user_id = auth.uid()`; direct delete grant currently absent |
| `learning_materials` | 0 | Admin ALL policy uses trusted `app_metadata`; anon/authenticated SELECT policy limited to published rows |
| `question_banks` | 0 | Admin ALL policy uses trusted `app_metadata`; anon/authenticated SELECT policy limited to published rows |
| `questions` | 0 | Admin ALL policy only; no student SELECT policy; student delivery is through the server Edge Function |
| `app_settings` | 0 | Admin ALL policy only |
| `admin_audit_logs` | 0 | RLS enabled, no policies; table grants observed for `service_role` and owner only, not anon/authenticated. This is consistent with server-only audit access, but must be preserved in regression tests. |

The profile primary key is a foreign key to `auth.users.id`. Progress ownership is linked to `auth.users.id`. The admin policies accept `app_metadata.role = admin` or `app_metadata.admin = true`; no policy uses client-editable `user_metadata`. The answer key is a column on `questions`; it is not exposed through the student question response described below.

Observed grants: application tables grant authenticated access only where needed, with RLS as the row filter; `admin_audit_logs` is service-role-only for application access. The student API uses a server-side service credential and must remain the only student route to answer-key-dependent evaluation.

### 8.2 Advisor findings and dispositions

- **WARN — leaked password protection disabled.** Recommend enabling after owner approval and checking Auth UX/provider impact. No setting changed.
- **INFO — RLS enabled/no policy on `admin_audit_logs`.** Not an exposure by itself because anon/authenticated grants were not observed; retain service-role-only access and add this to regression checks.
- **WARN — multiple permissive SELECT policies** on `learning_materials` and `question_banks`. Admin ALL plus published SELECT overlap for authenticated users. Review/optimize later without weakening published-content reads or admin writes.
- **WARN — duplicate index** `questions_bank_order_idx` and `questions_bank_sort_idx` have identical definitions. Do not drop until workload and migration history are verified.
- **INFO — seven unused indexes.** Current tables are near-empty; usage statistics are not sufficient evidence to remove them. Reassess after representative workload.
- Health Advisor returned no lints.

### 8.3 Edge Function deployment/source matrix

| Function | Deployment | JWT verification | Source relation |
|---|---|---:|---|
| `admin-api` | Production v9 | true | Hash differs from Preview and repository source |
| `admin-api-preview` | Preview v4 | true | Hash matched repository integration-branch source at audit |
| `student-practice-preview` | Preview v6 | false | Hash matched repository integration-branch source at audit |

Student Preview API behavior inspected:
- Public catalog lists published banks; question action returns question IDs, prompts, options, difficulty, and excludes `correct_answer`.
- Answer-check reads the answer key server-side and returns correctness/explanation rather than the stored key.
- Request body is capped at 12 KB; question/bank IDs are validated; results use `Cache-Control: no-store`.
- JWT verification is disabled. This appears intentional for anonymous practice, but there is no verified rate limit, abuse quota, per-IP throttling, or monitoring control in the inspected function source. CORS is wildcard. Treat as **high-priority abuse-control review before Production promotion**, not as proof that answer keys are exposed.
- Do not turn JWT verification on blindly; that would break anonymous practice unless the product requirement is changed.

Admin Preview API behavior inspected:
- It verifies a bearer token with Supabase Auth, checks trusted `app_metadata` admin claims, and uses service credentials server-side.
- It includes an owner bootstrap action tied to a fixed owner identity. Keep this narrowly controlled, review its one-time claim/recovery behavior, and never move owner identifiers or service credentials into client code.
- Audit writes are required for privileged mutations; some handlers attempt rollback if audit persistence fails. Test create/update/delete, rollback, and audit consistency as a release gate.
- Production `admin-api` differs from Preview/repository source. Do not infer which version is correct; require an explicit reviewed source-to-deployment mapping before promotion.

### 8.4 Migration provenance — unresolved hard blocker

The live migration registry contains eight records, but the repository branch only contains two SQL files. The two available SQL files create the profile/progress structures and harden grants; their filenames do not match the first two live registry version strings. Three exact-source requirements remain:
1. recover the exact applied SQL (or authoritative source artifact and hash) for all eight registry versions;
2. reconcile filename/version mapping and ordering for the two present files;
3. verify each SQL definition against live catalog state, including policies, grants, triggers, constraints, and indexes.

GitHub commit search by the six missing migration names returned no matches in this repository. The live catalog is useful evidence of current state but is **not a substitute for the exact migration source**. No migration was run and no database object was changed.

### 8.5 Four-product integration contract

| Product | Identity | Backend contract | Canonical source / release gate |
|---|---|---|---|
| Website User | Supabase Auth student session | Student RLS for owned profile/progress; published content reads; practice API for question delivery/checking | GitHub website source; Vercel Preview acceptance |
| APK User | Same Supabase Auth identity as Website User | Same student data/API contract; no local independent identity or second database | Native Android source + signing/build provenance must be located before acceptance |
| Website Admin | Supabase Auth admin session | `admin-api`; verified JWT and trusted `app_metadata` role; server-only service credential | GitHub source mapped to Preview/Production function hash |
| APK Admin | Same admin identity as Website Admin | Same admin API actions and authorization; no separate admin credential store | APK source/build provenance must be located before acceptance |

Common rules:
- One user ID across web and mobile; `profiles.id = auth.users.id`.
- Student clients never receive service-role keys or `correct_answer`.
- Admin role changes are server-managed only.
- Admin writes must produce an audit record; failed audit writes must not leave unlogged mutations.
- Progress records are user-owned and idempotent on `(user_id, client_id)`.
- API contracts must version action names, request/response fields, error codes, pagination, and compatibility expectations before clients are implemented.
- Floot Postgres/Auth is noncanonical; data must not be dual-written.

### 8.6 Preview acceptance matrix

| Test | Website User | APK User | Website Admin | APK Admin |
|---|---|---|---|---|
| Sign up / sign in / sign out | Required | Required | Required | Required |
| Google OAuth return URL / deep link | Required | Required | Required | Required |
| Student cannot read another student's profile/progress | Required | Required | N/A | N/A |
| Student can read only published learning content | Required | Required | N/A | N/A |
| Answer key absent from network responses and client bundles | Required | Required | N/A | N/A |
| Anonymous practice abuse limits and telemetry | Required if anonymous mode retained | Required if anonymous mode retained | N/A | N/A |
| Admin API rejects missing/invalid JWT | N/A | N/A | Required | Required |
| Admin API rejects non-admin JWT | N/A | N/A | Required | Required |
| Admin CRUD + audit record + rollback on audit failure | N/A | N/A | Required | Required |
| Same account/data visible across paired web/mobile clients | Required | Required | Required | Required |
| Responsive/device, offline/error/loading, accessibility smoke tests | Required | Required | Required | Required |
| Build artifact, signing identity, version, source commit recorded | Vercel deployment | APK/AAB | Vercel deployment | APK/AAB |

### 8.7 Branch and release policy

- Keep `main` as production baseline; feature work must use isolated product branches created from the agreed integration base.
- Proposed branch namespaces: `work/website-user/*`, `work/website-admin/*`, `work/apk-user/*`, `work/apk-admin/*`; shared API/schema changes use `work/platform-contract/*` and require Master review.
- Each product PR must identify source commit, API/schema dependencies, tests, preview URL/artifact, and rollback plan.
- No product branch merges directly to `main`; integrate through reviewed PRs after acceptance. Do not merge the existing divergent branches by name alone.
- Floot prototypes must be exported/reconciled into GitHub before becoming release candidates.

## 9. P0 status and remaining closure gates

**P0 status: NOT CLOSED.** The audit/documentation work is substantially complete, but the following are external evidence/approval gates, not tasks that can safely be guessed or silently changed:

1. Recover authoritative SQL for all eight applied migrations and reconcile the two filename/version discrepancies.
2. Record current Supabase Auth provider settings, redirect allowlists, leaked-password protection decision, and a fresh Google OAuth test result. A prior reported success is not a current configuration audit.
3. Approve and implement a rate-limit/abuse-control design for anonymous practice, then verify telemetry and load/abuse behavior in Preview.
4. Review and map Production `admin-api` v9 to a canonical reviewed source commit; test Preview parity and audit rollback paths.
5. Identify canonical APK User and APK Admin source repositories/projects and build artifacts; no complete native Android source tree or APK/AAB was found in the inspected GitHub/Floot project inventory.
6. Run the acceptance matrix against actual Preview builds and attach results.
7. Master review of the final evidence package before declaring P0 closed.

No production deployment, merge, migration, Auth/RLS mutation, secret rotation, or Floot source change was performed. This audit addendum is documentation only.
