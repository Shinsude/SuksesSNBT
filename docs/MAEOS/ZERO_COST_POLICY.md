# MAEOS Zero-Additional-Cost Policy

## Binding rule

MAEOS integration and SNBT engineering work must not create additional spend for the owner.

## Prohibited without a separately approved change

- New paid SaaS subscriptions or licenses.
- Paid AI model/API calls, token credits, or usage-based AI services.
- New VPS, cloud database, storage, queue, monitoring, or hosting services.
- Paid GitHub Actions runners or third-party CI services.
- Paid plugins/connectors or premium automation plans.
- Enabling billing, upgrading a plan, or increasing a quota.

## Preferred resources

1. Existing ChatGPT and connected app capabilities already available to the owner.
2. Existing GitHub repository and eligible included GitHub Actions capacity.
3. Existing Vercel and Supabase projects and their currently available plans.
4. Local development tools and open-source software.
5. Static Markdown/JSON/YAML documentation stored in this repository.

## Guardrails

- Do not assume a feature is free merely because a vendor advertises a free tier.
- Before using a metered service, verify the current account plan, quota, and billing behavior.
- Do not create or expose API keys as a workaround for missing connector capabilities.
- Do not add workflows that require paid runners, paid actions, or paid external services.
- Avoid unnecessary scheduled workflows and repeated jobs that consume included quotas.
- If a free-tier quota is exhausted or uncertain, stop and mark BLOCKED.
- Never change billing settings or accept a paid upgrade.

## Reporting

For each integration, record service, purpose, capabilities, scope, permission, risk, owner, and evidence. State **NO ADDITIONAL COST VERIFIED** only when current plan/quota evidence supports it. Otherwise use **COST NOT VERIFIED**.

## Cost acceptance criterion

The change is acceptable only if it introduces no new paid dependency and does not enable billing or a paid plan. Existing plan usage may still be subject to the vendor's current free-tier limits.
