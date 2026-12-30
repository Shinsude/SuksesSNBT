# Test Strategy

Testing pyramid:
1. Unit tests — deterministic business logic and utilities.
2. Integration tests — APIs, database, auth, queues, external adapters.
3. End-to-end tests — critical user journeys in realistic conditions.
4. Security tests — negative authorization, tenant isolation, abuse cases.
5. Smoke tests — production health after release.

For every critical journey, test:
- Happy path
- Invalid input
- Unauthorized user
- Forbidden resource
- Empty/missing data
- Retry/duplicate submission
- Timeout/network failure
- Recovery/resume where relevant

Record environment, command, exit code, and test summary.
