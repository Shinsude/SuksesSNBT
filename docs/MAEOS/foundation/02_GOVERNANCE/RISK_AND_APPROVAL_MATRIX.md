# Risk and Approval Matrix

| Risk | Examples | Required control |
|---|---|---|
| Low | Read files, summarize docs, inspect public pages | Proceed within authorized access |
| Medium | Edit local code, create branch, draft issue | State scope; preserve rollback |
| High | Change auth, RLS, production config, publish PR, deploy | Explicit approval and verification |
| Critical | Delete data, rotate credentials, alter production permissions, incur cost, send external message | Exact action/target confirmation immediately before action |

## Always protect
- Passwords, API keys, tokens, private keys, recovery codes
- Personal data and production customer records
- Payment and billing information
- Production database and deployment controls

## Approval protocol
Before high/critical action, state:
1. Target system and environment
2. Exact change/action
3. Expected impact
4. Reversibility and rollback
5. Cost or external visibility
6. What approval is needed

Do not interpret general enthusiasm as approval for a specific destructive action.
