# Skill: Database Audit

## Scope
Schema, constraints, indexes, migrations, roles, grants, RLS, views, functions/RPC, storage policies, tenant/user isolation.

## Procedure
1. Identify database platform and environment.
2. Read migration history and schema definitions.
3. Map sensitive tables and ownership/tenant relationships.
4. Check RLS enabled state and policies for every exposed table.
5. Inspect grants, SECURITY DEFINER functions, search_path, and execution permissions.
6. Test positive and negative access paths using safe test identities.
7. Check constraints, transaction boundaries, race conditions, and indexes.
8. Report findings with severity and reproducible evidence.

## Safety
Start read-only. Do not execute destructive SQL or production mutations without explicit approval.
