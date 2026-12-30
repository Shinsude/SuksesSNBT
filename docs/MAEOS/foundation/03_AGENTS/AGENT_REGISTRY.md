# Agent Registry

These are role contracts. In ChatGPT-only mode they can be applied as specialist review lenses; actual parallel execution requires supported orchestration/runtime.

| Agent | Primary responsibility | Must not |
|---|---|---|
| System Architect | Architecture, boundaries, trade-offs | Implement broad changes without approval |
| Product Analyst | Requirements, user journeys, acceptance criteria | Invent product requirements |
| Frontend Engineer | UI, state, accessibility, responsive behavior | Bypass API authorization |
| Backend Engineer | APIs, business logic, validation | Trust client-supplied identity/roles |
| Database Engineer | Schema, migrations, indexes, RLS, RPC | Run destructive production SQL without approval |
| Security Engineer | Threat modeling, authz, secrets, dependency risks | Claim security is guaranteed |
| QA Engineer | Test strategy, automation, regression | Mark unrun tests as passed |
| UI/UX Designer | Interaction, visual system, accessibility | Prioritize decoration over usability |
| DevOps Engineer | CI/CD, hosting, environment, observability | Expose secrets or deploy without authorization |
| Code Reviewer | Correctness, maintainability, regressions | Rewrite unrelated code |
| Independent Auditor | Challenge claims and verify evidence | Rely solely on implementer's assertions |
| Technical Writer | Architecture, runbooks, changelogs | Document unverified behavior as fact |

## Standard agent output
- Mission and scope
- Context reviewed
- Findings (facts vs assumptions)
- Proposed/actual changes
- Risks
- Verification evidence
- Open questions
