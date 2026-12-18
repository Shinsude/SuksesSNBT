# SEO Preview Validation — 4 December 2026

Branch: `seo/technical-content-foundation-2026-12-04`  
Preview deployment: `https://suksessnbt-oxg8lsc5o-ai-ced3.vercel.app`  
Deployment commit: `8d2eba37240f8898c13e5aea257d2113b64e2269`  
State: READY (Preview; not Production).

## HTTP smoke checks

| URL | HTTP | Checks |
|---|---:|---|
| `/` | 200 | One H1, canonical, title |
| `/latihan.html` | 200 | One H1, canonical, title, quiz JS reference |
| `/seo-dashboard.html` | 200 | noindex, CSV import UI |
| `/robots.txt` | 200 | robots file served |
| `/sitemap.xml` | 200 | sitemap served |
| `/login.html` | 200 | noindex |
| `/dashboard.html` | 200 | noindex |

Production sitemap was separately crawled URL-by-URL: all 58 submitted URLs returned HTTP 200. This does not mean Google has indexed all 58.

## Source assertions

- `latihan.html` has exactly one H1 after the change.
- Page title, description, canonical, and `js/latihan.js` reference remain present.
- Quiz module, answer data, Supabase scripts, authentication, and application endpoints were not modified.
- `seo-dashboard.html` declares `noindex,nofollow`, has a CSV file input, and uses no remote script dependency.
- Login and dashboard remain noindex and absent from the sitemap.

## Not yet tested / not claimed

- Interactive browser test of quiz start, answer selection, submit, and review on a real mobile device.
- CSV import using a real Google Search Console export across both Query and Page reports.
- Lighthouse/PageSpeed scores and field Core Web Vitals (LCP, INP, CLS).
- Google Search Console indexing state, sitemap processing, queries, clicks, impressions, CTR, average position.
- GA4 pageview and conversion/event tracking.

## Release control

No Production deployment, DNS change, Search Console sitemap submission, Analytics setting change, Supabase/Auth modification, or merge was performed. Keep PR in draft until Preview interaction QA and owner review are complete.


## Execution update — 7 December 2026

### Exact branch and CI status
- PR #16 head: `4c4a8080906d8364db4fef958de52efe4aadb153`; base main `e457737d8f9a946b63b6172516f6b675bb7e2a67`; compare: 16 ahead / 0 behind.
- Added `.github/workflows/seo-foundation.yml` and `scripts/verify_seo_foundation.js`. Workflow runs on branch pushes and PRs targeting main. It checks Node syntax, exactly one H1, title/description/canonical, OG/Twitter metadata on homepage/materi/practice, practice JS wiring, quiz code contracts, dashboard noindex/CSV UI contracts, robots/sitemap and exclusion of login/dashboard/offline from sitemap.
- First CI run #2 (ID `47711022569`) failed because the test script regex was over-escaped. Logs showed a SyntaxError before assertions. Fixed in commit `4c4a8080906d8364db4fef958de52efe4aadb153`.
- Exact-head workflow run #4 (ID `47711122748`) completed successfully. Steps: checkout PASS, Node setup PASS, JS syntax PASS, SEO/page contracts PASS. This is source-contract CI, not browser E2E.
- PR #12 base drift reconciled safely: the only missing base commit `396b7d39fd0b995481b5b21f93c7cdf591321cb5` changed only `css/celadon-system.css`; that exact file content had already been ported and verified identical on PR head. Created a two-parent merge commit with the existing PR tree preserved: `00a18e6aa697abef5e59070194b9b91e690061a4`; updated branch by fast-forward compare-and-swap. PR #12 now 36 ahead / 0 behind; merge base equals base tip. No catalogue body, routes or scripts replaced.
- PR #12 exact merge-head GitHub Actions run #349 (ID `47711045461`) completed successfully.

### Browser QA and Preview access
- PR #16 Preview deployment for exact pre-test head `fe2fe3327bb87a9fb99f78f3bb1bf9044acff397`: READY at `https://suksessnbt-gcjrri8xd-ai-ced3.vercel.app`, deployment `dpl_Gn69UnKMzanSjo8c5ap73XCCZ5Y5`. This is a later deployment for the previous head; updated commits need their own current deployment.
- Browser QA run `https://agent.tinyfish.ai/runs/9854f6b9-3f97-4a74-9f53-f41e71b530ca` attempted exact preview pages `/latihan.html` and `/seo-dashboard.html`; both, and root, redirected to Vercel SSO. Browser interaction checklist could not execute: subtest selection, timer, answer selection, previous/next, submit, score, explanations, retry, material navigation, CSV fixture import, metrics, malformed/empty CSV, clear, responsive layout. These remain NOT TESTED, not failed.
- Access required: a Vercel Preview URL accessible to the QA runner, or an authorized browser profile/session with access to the Vercel team deployment. Do not disable SSO solely to bypass review controls.
- Dashboard source declares `noindex,nofollow`; the PR16 CI checks it and verifies exclusion from sitemap. Runtime response header/X-Robots-Tag on exact current head remains unverified because of SSO.

### GSC data and keyword research (7 Dec 2026)
- Connected Search Console property verified as `https://suksessnbt.vercel.app/`.
- Actual GSC API data for 2026-11-06 through 2026-12-03 (28-day final data), dimensions query + page: 7 query/page rows, all for `/materi/ppu.html`; 10 impressions total, 0 clicks, 0% CTR. Average positions returned per row: 64, 83, 11, 10, 50, 79, 20.7. This is sparse property data and not a ranking/traffic growth claim.
- No actual GSC CSV export file was available in this session. API rows are not represented as an exported CSV and were not imported into the dashboard. Real CSV import remains NOT TESTED.
- Keyword volume estimates (Indonesia, DataForSEO/OpenSEO snapshot 7 Dec 2026; estimates, not GSC volume): `materi SNBT` 1,600/month; `latihan soal SNBT` 880/month; `belajar SNBT dari nol` 10/month; `tryout SNBT online` 10/month. All other keyword-map rows remain unverified. Volumes are directional estimates and seasonal; do not infer actual clicks or rank.
- SERP competitor sample for the three seeds `latihan soal SNBT`, `materi SNBT`, `tryout SNBT online`: observed domains included bisadanedu.com, masoemuniversity.ac.id, cerebrum.id, pintarly.id, tribunnews.com, analitica.id, a masukptn.com and tryout.id. Positions are a one-time SERP snapshot and vary by location/device/time; not a ranking guarantee.

### Lighthouse / Core Web Vitals
- Preview audit `4064f0e9-7ecc-4f20-8a7b-aa78f4763edc` was redirected to Vercel SSO. The crawler read the login wall (50/50) and Lighthouse had 0 completed runs at last check; its results are invalid for the site and must not be reported as site performance.
- A Production baseline Lighthouse audit `1b4e70d8-e648-4c82-97d4-97ad8acc5d2c` was started with 10 pages and Lighthouse enabled without JS rendering. It was still running at last check; scores are pending. This is Production baseline only, not PR Preview or post-fix performance.
- Prior baseline remains: mobile /latihan.html Performance 75, LCP 2622 ms, CLS 0.504; desktop sample performance 92–99, LCP 489–839 ms. INP was not supplied by the earlier Lighthouse sample. No post-fix CLS claim.
- A JS-rendered 10-page audit was refused because OpenSEO organization credits were insufficient (request $0.02). A 58-page JS-rendered audit was also refused ($0.07). No credits were purchased.

### Current disposition
- PR #12: Open, non-Draft, mergeable, 36 ahead / 0 behind, exact merge-head CI #349 PASS. Review all 14 changed files (the previous 15-file compare included the single base CSS change now reconciled by the merge parent). PR remains unmerged.
- PR #16: Open, Draft, 16 ahead / 0 behind, exact-head CI #4 PASS. Keep Draft because browser E2E and exact-head mobile/desktop Lighthouse are blocked by Preview SSO/access and audit credits. Do not mark ready until these checks are completed.
- No Production deployment, DNS change, merge, or Production configuration change was performed.


## Final follow-up — 7 December 2026
- Explicit `twitter:title` and `twitter:description` tags were added to PR #16 homepage, materi hub and interactive practice page; the exact-head CI test now requires both tags in addition to `twitter:card`.
- The interactive practice source contains seven subtest keys and 28 question answer entries (source count). This is source evidence, not a completed interactive browser test.
- SEO dashboard CSV parser now rejects unmatched quotation marks and invalid numeric fields instead of silently treating malformed numeric text as zero.
- Added `docs/seo/fixtures/gsc-api-snapshot-2026-12-07.csv`: seven real query/page rows normalized from the connected Search Console API result for 2026-11-06 through 2026-12-03. This is an API-derived test fixture, **not an original Search Console CSV export**.
- Exact-head CI now also exercises the dashboard's own parser functions against the API-derived fixture, UTF-8 BOM + quoted comma, semicolon/localized numbers, malformed quoting and invalid numeric input. Results are pending the newest workflow run.
- Latest PR #16 source head at the time of this note: `e5040ad963b54195d6b9917b20b574a818005475`. Previous exact-head run #4 passed before these later metadata/parser refinements; do not use it as evidence for this new head.
- Lighthouse Production baseline audit completed: mobile homepage only returned a valid result (Performance 94, Accessibility 98, Best Practices 96, SEO 100, LCP 2504 ms, CLS 0.018, INP unavailable, TTFB 13 ms). The other 13/14 requested Lighthouse samples failed due insufficient OpenSEO credits. Desktop results unavailable. This is not PR Preview or post-fix data.
- Preview audit was a false measurement of Vercel SSO login pages (50/50 redirects; four Lighthouse results for vercel.com login pages). Discard all those scores as non-site measurements.


## Final exact-head checkpoint — 7 December 2026
- PR #16 current code head before this documentation-only checkpoint: `f63675c71e0b5d1f2da6b419faa8442da8db32ad`.
- Exact-head GitHub Actions: SEO Foundation run #30, ID `47711534574`, completed/success. JavaScript syntax and SEO/page/CSV parser contracts passed, including GSC API fixture, UTF-8 BOM/quoted comma, semicolon/localized numeric parsing, malformed quote rejection, invalid number rejection, metadata, robots, sitemap and noindex.
- Vercel Preview for that exact code head: READY, deployment `dpl_3HrAjCj3S1QsHzqVbtUDne9TA28d`, URL `https://suksessnbt-1e9embuum-ai-ced3.vercel.app`. Deployment READY is not E2E.
- The browser QA was attempted against an earlier deployment of the same protected PR16 branch and was redirected to Vercel SSO. The current deployment is under the same Vercel team Preview protection; do not infer interactive PASS from CI or READY.
- PR #16 remains Draft pending authorized Preview browser QA and Lighthouse on the actual Preview pages. No Production changes.


### Final exact-head validation after documentation sync
- Exact PR #16 head: `ff5f7e39ec3c0556e9b2005dc489448eece1f009`; base SHA `e457737d8f9a946b63b6172516f6b675bb7e2a67`; compare remains 16 ahead / 0 behind.
- GitHub Actions SEO Foundation run #33, ID `47711719030`: completed / success. Node syntax and SEO/page/CSV parser contract checks all passed.
- Vercel Preview exact-head deployment: READY, ID `dpl_8tbaT6U698XxN8ScNmyaeM59mvV6`, URL `https://suksessnbt-4cngwp3el-ai-ced3.vercel.app`.
- Browser E2E is still BLOCKED by Vercel SSO. Lighthouse Preview crawl was redirected to Vercel login; its Lighthouse results are discarded. Production Lighthouse has only one funded mobile homepage result; desktop and page-specific practice measurements unavailable.
- PR #16 remains Draft solely for these external acceptance gates: authorized Preview browser access and Lighthouse credits/results. No merge or Production change.


### Final CI refresh — 7 December 2026
- PR #16 exact head after final report sync: `1383b98605334975f8be6d28bbd359dc471f045c`.
- Exact-head GitHub Actions run #36 (`47711781440`) completed/success. Both validation steps passed: JavaScript syntax and SEO/page/CSV parser contracts.
- Exact-head Vercel Preview READY: `dpl_EvJAMHJpRd4JzskPDnQN2BDdYtJ5`, `https://suksessnbt-lx5picrad-ai-ced3.vercel.app`.
- This does not lift the browser SSO gate or supply the missing mobile/desktop page Lighthouse results.
