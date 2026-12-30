# MAEOS Delivery and Verification Workflow

## 1. Intake

- Classify the request: research, planning, implementation, debugging, audit, release, operations, or documentation.
- Identify the product workstream and accountable role.
- Load repository files, latest branch state, related issues/PRs, project decisions, and user constraints.
- Do not ask for information already available in project context.

## 2. Plan

Write a task brief with:
- Baseline branch and commit.
- Scope and non-goals.
- Affected files/systems.
- Dependencies and ownership.
- Acceptance criteria.
- Security/privacy and regression risks.
- Verification plan and rollback/recovery plan.
- Cost impact: must be zero additional cost.

## 3. Change

- Use a dedicated feature branch based on the current development branch.
- Make the smallest coherent change.
- Avoid unrelated formatting or refactors.
- Never commit secrets, personal data, generated credentials, or local environment files.
- Keep production and `main` untouched without owner approval.

## 4. Verify

Run only checks that are relevant and available. Record exact commands and results. For this repository, existing baseline checks include:

```bash
python3 scripts/verify_site.py
find js data -type f -name '*.js' -print0 | xargs -0 -n1 node --check
node scripts/verify_content.js
npm test
```

Do not state these checks passed unless they were actually run on the exact candidate commit. Browser, backend, authentication, RLS, native Android, and deployment checks must be separately identified; a passing static check does not prove them.

## 5. Review

- Code Reviewer checks the full diff.
- Security Engineer reviews authentication, authorization, data handling, secrets, dependencies, and exposed endpoints.
- QA Engineer checks acceptance criteria and regression evidence.
- Independent Auditor verifies high-risk claims independently.
- Resolve or explicitly document findings before release consideration.

## 6. Delivery

- Commit changes to the feature branch.
- Open a PR against the intended development branch, not `main`, unless explicitly directed otherwise.
- Include summary, tests, evidence, risks, and cost statement.
- Do not merge, deploy, promote a release, or mutate production without owner approval.

## 7. Status report

Use one of:
- VERIFIED
- PARTIALLY VERIFIED
- NOT VERIFIED
- BLOCKED

Report: objective, branch/commit, files changed, checks run, evidence, open risks, and next action.
