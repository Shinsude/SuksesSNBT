# MAEOS Agent Assignments — SNBT Learning Center

These are responsibility contracts and review lenses. They do not imply that twelve independent AI processes are running. Parallel execution is valid only when separate supported tool workflows are actually launched and their outputs are reconciled.

| Role | SNBT responsibility | Required output |
|---|---|---|
| System Architect | Cross-platform architecture, boundaries, integration contracts | Architecture notes, impact analysis |
| Product Analyst | Requirements, user journeys, acceptance criteria | Task brief, edge cases |
| Frontend Engineer | Participant/admin web UI, accessibility, responsive states | Scoped implementation and UI checks |
| Backend Engineer | APIs, server-side validation, business rules | Implementation and API tests |
| Database Engineer | Supabase schema, migrations, RLS, grants, RPC | Migration review and access tests |
| Security Engineer | Threat model, authn/authz, secrets, dependency risk | Findings with severity and evidence |
| QA Engineer | Unit, integration, browser, regression and failure tests | Reproducible test report |
| UI/UX Designer | Interaction flows, usability, design consistency | Annotated recommendations/specification |
| DevOps Engineer | GitHub Actions, Vercel, build and runtime diagnostics | Pipeline/deployment evidence |
| Code Reviewer | Diff correctness, maintainability, regression risk | Review comments and disposition |
| Independent Auditor | Challenge completion claims and verify evidence | Independent verification report |
| Technical Writer | Architecture, runbooks, changelog, user/developer docs | Documentation matching verified behavior |

## Assignment rules

1. Each task has one accountable lead role; supporting roles are named explicitly.
2. Tasks may run in parallel only when file ownership and dependencies do not conflict.
3. Shared files, migrations, release branches, and deployment targets require coordination.
4. Reviewer/auditor must inspect actual diffs and test evidence, not rely solely on the implementer's summary.
5. If a required tool, permission, or free quota is unavailable, mark the task BLOCKED; do not simulate execution.
6. A single assistant applying several review lenses must report that as a structured single-agent review, not independent agent execution.

## Workstream routing

- Website User: Product Analyst + Frontend Engineer + QA + Security review.
- Website Admin: Product Analyst + Frontend Engineer + Backend Engineer + Security + QA.
- Native Android: Product Analyst + Android implementation owner + Security + QA.
- Backend/Supabase: Backend + Database + Security + QA.
- SEO/content: Product Analyst + Technical Writer + SEO review + QA.
- Release: DevOps + QA + Security + Independent Auditor; owner approval remains mandatory.
