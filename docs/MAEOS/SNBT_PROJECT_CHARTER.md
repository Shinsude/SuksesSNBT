# SNBT Learning Center — MAEOS Project Charter

## Mission

Deliver a secure, reliable, maintainable learning platform for SNBT participants across the website, administrative experience, Android applications, backend, and supporting content/SEO workflows.

## Repository baseline

- Repository: `Shinsude/SuksesSNBT`
- Default branch: `main` (production source; protected from unapproved changes by project policy)
- Development baseline observed: `integrasi-snbt-learning-center-2026-11`
- Integration work must branch from the latest agreed development baseline.
- Do not infer that a repository state is production-ready merely because it is present in Git.

## Product workstreams

1. Participant website and PWA.
2. Admin website and administration workflows.
3. Native Android participant application (Kotlin/Java where specified by the project).
4. Native Android admin application (Kotlin/Java where specified by the project).
5. Backend, Supabase schema, RLS, authentication, and server-side functions.
6. Content, question banks, learning materials, and scoring.
7. SEO, metadata, structured data, and technical discoverability.
8. Release engineering, CI, QA, security, and documentation.

## Constraints

- Zero additional cost: no new paid subscriptions, API usage, servers, licenses, or paid automation.
- Prefer already-connected services and existing repository conventions.
- Keep credentials out of chat and source control. Use existing secret stores only when already provisioned and authorized.
- Do not weaken SSO, authentication, RLS, branch protections, or security controls to make tests easier.
- No production database mutations, production deployment, release promotion, or merge to `main` without explicit owner approval.
- APK work must follow the project's native Kotlin/Java requirement when applicable; do not silently substitute a TWA/PWA wrapper.

## Acceptance criteria

A work item is complete only when:
- Its scope and acceptance criteria are explicit.
- The relevant code/documentation changes exist in the intended branch.
- Relevant static checks and tests have actually run.
- Security and regression implications have been reviewed.
- Evidence (command output, workflow run, commit, PR, or deployment ID) is recorded.
- Known limitations and follow-up work are visible.

## Work item template

- Objective:
- Owner role:
- Affected workstream:
- Baseline commit:
- Dependencies:
- Acceptance criteria:
- Risk level:
- Planned verification:
- Rollback/recovery:
- Evidence:
- Status:
