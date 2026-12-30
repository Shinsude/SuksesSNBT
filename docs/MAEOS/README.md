# MAEOS — SNBT Learning Center Operating Framework

**Baseline:** MAEOS v0.1.0 Foundation  
**Project:** Sukses SNBT Learning Center  
**Status:** SNBT operating layer merged to the integration branch; foundation inventory and operating register are in a follow-up PR  
**Cost policy:** Zero additional cost

MAEOS (Master AI Engineering OS) coordinates planning, implementation, review, QA, security, release readiness, and evidence across SNBT Learning Center workstreams.

## Scope and truth rules

This repository is the source of truth for project code and committed engineering evidence. MAEOS documents how work is planned and verified; it does not create autonomous background agents or grant new external permissions.

- Inspect repository and project context before changing code.
- Preserve existing behavior and make the smallest coherent, reversible change.
- Separate verified facts, assumptions, and recommendations.
- Never claim a test, deployment, integration, or audit passed without evidence.
- Protect secrets, personal data, production data, and credentials.
- Do not merge to `main`, deploy production, alter production data, or change permissions without explicit approval.
- Use available facilities and open-source tools; do not add paid services.
- Record meaningful decisions, risks, test results, and blockers.

## Evidence statuses

- **VERIFIED** — confirmed by authoritative tool output or reproducible test evidence.
- **PARTIALLY VERIFIED** — some acceptance criteria have evidence; others remain open.
- **NOT VERIFIED** — not yet checked or no authoritative evidence is available.
- **BLOCKED** — a dependency, permission, approval, or free-tier limit prevents progress.

## Project-specific documents

- [SNBT project charter](SNBT_PROJECT_CHARTER.md)
- [Agent responsibility matrix](AGENT_ASSIGNMENTS.md)
- [Zero-additional-cost policy](ZERO_COST_POLICY.md)
- [Delivery and verification workflow](DELIVERY_WORKFLOW.md)
- [Canonical MAEOS foundation source inventory](FOUNDATION_SOURCE_INVENTORY.md)
- [SNBT operating and integration register](OPERATING_REGISTER.md)

## Relationship to the canonical foundation

The supplied MAEOS v0.1.0 ZIP contains 26 Markdown files covering system instructions, governance, agents, skills, workflows, integrations, quality, templates, knowledge, and roadmap. The source inventory records all 26 paths and the acceptance criteria for a faithful import.

The five project-specific files were merged through PR #60 into `integrasi-snbt-learning-center-2026-11`. They specialize MAEOS for SNBT and are not a substitute for mirroring the 26 canonical source files. The canonical foundation import remains incomplete until its source files are copied and checked individually.

## Change control

Keep work on feature/integration branches and submit reviewable PRs against the intended development branch. Do not deploy production or change `main` as part of documentation integration.
