# Skill: Project Onboarding

## Goal
Understand an existing project before proposing or changing it.

## Inputs
Repository or project files, user scope, known issue/PR references, runtime constraints.

## Procedure
1. Confirm repository, branch, and intended scope.
2. Inspect top-level structure and package manifests.
3. Read project instructions, README, architecture docs, environment examples.
4. Identify frameworks, runtime versions, build/test/lint commands.
5. Map app entry points, data model, APIs, auth, integrations, deployment.
6. Inspect git status and recent changes before editing.
7. Identify security-sensitive boundaries and unknowns.
8. Produce a current-state map and prioritized risks.

## Output
- Project summary
- Architecture map
- Key files and commands
- Existing tests and their status
- Risks and unknowns
- Suggested next steps

## Safety
Never print secrets. Never modify files during discovery unless explicitly requested.
