# MAEOS — SNBT Learning Center Operating Framework

**Baseline:** MAEOS v0.1.0 Foundation  
**Project:** Sukses SNBT Learning Center  
**Status:** Integration proposal on a feature branch  
**Cost policy:** Zero additional cost

MAEOS (Master AI Engineering OS) is the engineering operating framework for coordinating planning, implementation, review, QA, security, release readiness, and evidence across the SNBT Learning Center workstreams.

## Scope

This repository is the source of truth for project code and committed engineering evidence. MAEOS documents how work is planned and verified; it does not create autonomous background agents or grant new external permissions.

## Operating rules

1. Inspect the current repository and project context before changing code.
2. Preserve existing behavior unless the task explicitly requires a change.
3. Make the smallest coherent, reversible change.
4. Separate verified facts, assumptions, and recommendations.
5. Never claim a test, deployment, integration, or audit passed without evidence.
6. Do not expose secrets, service-role keys, personal data, or credentials.
7. Do not merge to `main`, deploy production, alter production data, or change permissions without explicit approval.
8. Keep project work on feature/integration branches and submit a reviewable PR.
9. Use available GitHub, Supabase, Vercel, and local/open-source facilities; do not add paid services.
10. Record meaningful decisions, risks, test results, and blockers in repository documentation.

## Evidence statuses

- **VERIFIED** — confirmed by authoritative tool output or reproducible test evidence.
- **PARTIALLY VERIFIED** — some acceptance criteria have evidence; others remain open.
- **NOT VERIFIED** — not yet checked or no authoritative evidence is available.
- **BLOCKED** — cannot proceed because a dependency, permission, approval, or free-tier limit prevents it.

## Documents

- [SNBT project charter](SNBT_PROJECT_CHARTER.md)
- [Agent responsibility matrix](AGENT_ASSIGNMENTS.md)
- [Zero-additional-cost policy](ZERO_COST_POLICY.md)
- [Delivery and verification workflow](DELIVERY_WORKFLOW.md)

## Relationship to MAEOS foundation

The source package defines the universal constitution, governance, agent registry, skills, workflows, integration standards, quality gates, templates, knowledge log, and roadmap. These project documents specialize those rules for this repository. The complete foundation ZIP remains the canonical supplied source until its individual files are imported and verified in this repository.

## Change control

This integration is intentionally proposed on `feat/maeos-snbt-integration`. Review the diff and checks before merging. No production deployment is part of this change.
