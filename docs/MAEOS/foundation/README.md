# MASTER AI ENGINEERING OS (MAEOS)
**Version:** 0.1.0 — Foundation  
**Operating model:** ChatGPT-centered, universal, modular

MAEOS is a reusable operating framework for software/product engineering. ChatGPT is the command center; connected apps, tools, and approved MCP servers provide external capabilities.

## What this package is
- A portable set of operating instructions, governance rules, agent contracts, skill specifications, workflows, integration standards, and project templates.
- Designed to work in ChatGPT Projects and ordinary conversations.
- Vendor-neutral: Claude Code concepts are adapted, not copied as runtime dependencies.

## What this package is not
- It is not an autonomous daemon or a continuously running agent service.
- It does not grant access to GitHub, databases, hosting, or local machines by itself.
- It does not guarantee that tests, deployments, or external actions have run. Evidence must be collected from the relevant tool.
- It does not install third-party Skills or MCP servers automatically.

## Quick start
1. Create a ChatGPT Project named `MASTER AI ENGINEERING OS`.
2. Add `01_SYSTEM/MAEOS_PROJECT_INSTRUCTIONS.md` to Project Instructions (or paste its contents).
3. Upload this package's Markdown files as Project sources.
4. For each software project, create a separate ChatGPT Project and copy `08_TEMPLATES/PROJECT_CHARTER_TEMPLATE.md` plus `PROJECT_CONTEXT_TEMPLATE.md`.
5. Connect only the apps required for that project. Grant minimum necessary permissions.
6. Start with `07_WORKFLOWS/00_PROJECT_ONBOARDING.md`.

## Operating principles
1. Plan before changing.
2. Read the existing system before proposing rewrites.
3. Preserve correct work; minimize blast radius.
4. Prefer small, reversible changes.
5. Never claim an action or test succeeded without tool evidence.
6. Separate facts, assumptions, hypotheses, and recommendations.
7. Require explicit approval for destructive, externally visible, financial, security-sensitive, or irreversible actions.
8. Use independent verification for high-risk work.
9. Keep project-specific context isolated.
10. Record decisions and evidence.

## Directory map
- `01_SYSTEM/` — core instructions and operating constitution
- `02_GOVERNANCE/` — permissions, risk, change control, evidence
- `03_AGENTS/` — specialist agent contracts
- `04_SKILLS/` — reusable skill specifications
- `05_WORKFLOWS/` — repeatable delivery workflows
- `06_INTEGRATIONS/` — connector and MCP standards
- `07_QUALITY/` — testing, security, release gates
- `08_TEMPLATES/` — project and task templates
- `09_KNOWLEDGE/` — decision records and project memory standards
- `10_ROADMAP/` — implementation roadmap and acceptance criteria

## Versioning
Use semantic versioning:
- MAJOR: incompatible governance or architecture changes
- MINOR: new modules, agents, skills, or workflows
- PATCH: clarifications and non-breaking corrections

Every change to this operating system should include a change note and review.
