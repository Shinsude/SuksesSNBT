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
