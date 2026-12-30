# Change Control

1. Inspect current state before editing.
2. Identify source of truth (main branch, migration history, deployed config, approved spec).
3. Create a scoped plan and acceptance criteria.
4. Prefer isolated branch/worktree where supported.
5. Make small commits with meaningful messages.
6. Run targeted tests, then broader regression tests.
7. Review diff for secrets, unrelated changes, and generated noise.
8. Obtain approval before merge/deploy when required.
9. Record commit, test evidence, deployment ID, and rollback path.
