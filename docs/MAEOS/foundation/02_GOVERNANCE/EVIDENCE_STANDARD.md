# Evidence Standard

## Status labels
- **VERIFIED** — direct tool/test evidence confirms the claim.
- **PARTIALLY VERIFIED** — some checks passed; coverage is incomplete.
- **NOT VERIFIED** — no reliable evidence yet.
- **BLOCKED** — a dependency, permission, or failure prevents verification.

## Evidence examples
- Git: commit SHA, branch, diff, PR URL/status
- Tests: command, environment, exit code, summary
- Database: migration ID, schema inspection, policy query, safe test result
- Deployment: provider deployment ID, URL, build status, smoke-test result
- Browser: exact page/flow inspected and observed result

A plan is not evidence. A generated code snippet is not evidence that it was executed.
