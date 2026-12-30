# MAEOS v0.1 Foundation — Source Inventory and Import Gate

**Canonical source:** `MAEOS_v0.1_foundation.zip` supplied by the project owner  
**Version:** 0.1.0 — Foundation  
**Operating model:** ChatGPT-centered, universal, modular  
**Import status:** Catalogued; individual source files are not yet mirrored in this repository.

## Purpose

This inventory preserves the exact structure of the supplied foundation and prevents the SNBT-specific operating layer from being mistaken for the complete MAEOS package. The supplied ZIP remains the canonical source until every file is imported and checked against its source.

## Source inventory (26 Markdown files)

| # | Source path | Domain |
|---:|---|---|
| 1 | `README.md` | Package overview and quick start |
| 2 | `01_SYSTEM/MAEOS_PROJECT_INSTRUCTIONS.md` | ChatGPT Project operating instructions |
| 3 | `01_SYSTEM/OPERATING_CONSTITUTION.md` | Operating constitution |
| 4 | `02_GOVERNANCE/EVIDENCE_STANDARD.md` | Evidence and status standard |
| 5 | `02_GOVERNANCE/CHANGE_CONTROL.md` | Change control |
| 6 | `02_GOVERNANCE/RISK_AND_APPROVAL_MATRIX.md` | Risk and approval matrix |
| 7 | `03_AGENTS/AGENT_REGISTRY.md` | Specialist role registry |
| 8 | `03_AGENTS/AGENT_CONTRACT_TEMPLATE.md` | Agent contract template |
| 9 | `04_SKILLS/SKILL_CATALOG.md` | Reusable skill catalog |
| 10 | `04_SKILLS/project-onboarding/SKILL.md` | Project onboarding skill |
| 11 | `04_SKILLS/database-audit/SKILL.md` | Database audit skill |
| 12 | `04_SKILLS/code-review/SKILL.md` | Code review skill |
| 13 | `05_WORKFLOWS/00_PROJECT_ONBOARDING.md` | Project onboarding workflow |
| 14 | `05_WORKFLOWS/01_FEATURE_DELIVERY.md` | Feature delivery workflow |
| 15 | `05_WORKFLOWS/02_SECURITY_AUDIT.md` | Security audit workflow |
| 16 | `05_WORKFLOWS/03_RELEASE_READINESS.md` | Release readiness workflow |
| 17 | `06_INTEGRATIONS/INTEGRATION_REGISTER.md` | Integration register |
| 18 | `06_INTEGRATIONS/MCP_SECURITY_STANDARD.md` | MCP security standard |
| 19 | `07_QUALITY/TEST_STRATEGY.md` | Test strategy |
| 20 | `07_QUALITY/DEFINITION_OF_DONE.md` | Definition of Done |
| 21 | `08_TEMPLATES/PROJECT_CHARTER_TEMPLATE.md` | Project charter template |
| 22 | `08_TEMPLATES/PROJECT_CONTEXT_TEMPLATE.md` | Project context template |
| 23 | `08_TEMPLATES/TASK_BRIEF_TEMPLATE.md` | Task brief template |
| 24 | `08_TEMPLATES/ADR_TEMPLATE.md` | Architecture decision record template |
| 25 | `09_KNOWLEDGE/DECISION_LOG.md` | Decision log |
| 26 | `10_ROADMAP/IMPLEMENTATION_ROADMAP.md` | Implementation roadmap |

## Import acceptance criteria

- [ ] All 26 source files are mirrored under a dedicated MAEOS foundation directory.
- [ ] Each mirrored file is compared with the supplied source; no silent edits.
- [ ] Project-specific adaptations remain separate from canonical source files.
- [ ] Relative links and directory structure are validated.
- [ ] Version and source provenance are recorded.
- [ ] The import is reviewed through a pull request and does not touch production code.

## Governance

The five files already merged under `docs/MAEOS/` are the SNBT-specific adaptation layer. They do not count as the 26-file canonical import. Do not mark the foundation import complete until every checkbox above has evidence.
