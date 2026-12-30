# MAEOS — SNBT Operating Register

**Scope:** SNBT Learning Center engineering workstreams  
**Cost rule:** Zero additional cost; no plan upgrades, paid APIs, paid runners, new servers, or new subscriptions.

## Operating control plane

| Capability | Existing facility | Allowed use | Evidence / limitation |
|---|---|---|---|
| Source control | GitHub repository `Shinsude/SuksesSNBT` | Inspect, branch, commit, PR, review | GitHub connection successfully read repository and PR #60 and created an integration branch in this task |
| Preview deployment | Existing Vercel project integration | Read preview status/URL where exposed | PR #60 contained a Vercel bot comment reporting Preview Ready; account billing/quota was not inspected |
| Database | Existing Supabase project (if connected and authorized) | Read-only schema/policy audit first; controlled changes only after approval | Live connection, project scope, plan, and quota must be verified per task |
| CI | Existing GitHub Actions workflows | Reuse current workflows; add only necessary lightweight checks | Runner allowance and workflow permissions must be verified; do not enable paid runners |
| Engineering coordination | MAEOS documents in this repository and ChatGPT project context | Task intake, role routing, dependency tracking, evidence reporting | Role contracts are not proof of separately running autonomous agents |
| Local/open-source tools | Existing development environment | Static analysis, tests, format checks, scripts | Use tools already available; do not install paid dependencies |

## Workstream routing

| Workstream | Accountable lead lens | Supporting review lenses | Required evidence |
|---|---|---|---|
| Website User | Frontend Engineer | Product Analyst, QA, Security | Relevant tests, browser states, auth boundaries |
| Website Admin | Frontend Engineer | Backend, Product Analyst, QA, Security | Role/permission tests, regression and UI evidence |
| Native Android User | Android implementation owner | Architect, Security, QA | Gradle build/test output, permission and device-flow checks |
| Native Android Admin | Android implementation owner | Architect, Security, QA | Build/test output, admin authorization evidence |
| Backend / Supabase | Backend Engineer | Database, Security, QA | Migration diff, RLS/grant/RPC review, positive and negative tests |
| Content / question bank | Product Analyst | Technical Writer, QA | Content validation and scoring correctness |
| SEO | SEO review owner | Technical Writer, QA | Metadata, crawlability, structured-data and page checks |
| Release | DevOps Engineer | QA, Security, Independent Auditor | Build, release checklist, rollback and smoke-test evidence |

## Execution rules

1. One accountable lead per task; supporting roles and file ownership are explicit.
2. Parallelize only independent tasks with non-overlapping files and dependencies.
3. Do not represent review lenses as autonomous agents unless a separate runtime actually executes them.
4. Use existing integrations only. Do not request or create secrets in chat.
5. Read-only inspection precedes writes. Production data, permissions, billing, releases, and deployment remain approval-gated.
6. A free-tier label is not proof of zero cost. If quota or billing behavior is unknown, mark cost as **NOT VERIFIED** and avoid the metered action.
7. Every status must be backed by repository, test, workflow, or deployment evidence.

## Status vocabulary

- **VERIFIED** — direct evidence supports the exact claim.
- **PARTIALLY VERIFIED** — some checks have evidence; scope remains open.
- **NOT VERIFIED** — no authoritative evidence yet.
- **BLOCKED** — permission, approval, quota, or dependency prevents progress.
