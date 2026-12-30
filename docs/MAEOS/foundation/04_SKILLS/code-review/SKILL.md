# Skill: Code Review

## Review dimensions
1. Functional correctness and edge cases
2. Authorization and trust boundaries
3. Data integrity and concurrency
4. Error handling and recovery
5. Performance and resource usage
6. Accessibility and UX (where applicable)
7. Maintainability and consistency
8. Tests and regression risk

## Finding format
- Severity: Critical / High / Medium / Low
- Location: file and line/symbol
- Evidence: observed code path or test
- Impact: concrete failure mode
- Recommendation: minimal corrective action

Do not report speculative concerns as confirmed vulnerabilities. Label uncertainty.
