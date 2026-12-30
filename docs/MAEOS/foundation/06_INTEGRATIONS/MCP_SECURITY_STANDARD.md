# MCP Security Standard

Before connecting an MCP server:
1. Verify publisher, source repository, domain, and maintenance history.
2. Review tools and schemas, especially write/delete/execute operations.
3. Identify data sent to the server and data returned.
4. Review authentication, OAuth scopes, token storage, and revocation.
5. Check for arbitrary shell, filesystem, browser, or network access.
6. Test in a low-risk environment.
7. Grant least privilege and require approval for consequential writes.
8. Monitor actions and retain audit evidence.
9. Define disconnect and incident-response procedure.

Do not connect an untrusted MCP server merely because it appears in a directory.
