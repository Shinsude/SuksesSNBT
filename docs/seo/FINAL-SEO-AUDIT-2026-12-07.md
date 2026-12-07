# SEO Final Audit — 7 December 2026

## Scope and current refs

Repository: `Shinsude/SuksesSNBT`

| Pull request | Base | Head | Compare | State |
|---|---|---|---|---|
| #12 | `integrasi-snbt-learning-center-2026-11` @ `396b7d39fd0b995481b5b21f93c7cdf591321cb5` | `feat/p0-seo-metadata-reconciliation` @ `e42ed7f0c2c81728bc80eb2c3b7bccb3dbd8f5d1` | 48 ahead / 0 behind | Open, non-Draft, mergeable |
| #16 | `main` @ `e457737d8f9a946b63b6172516f6b675bb7e2a67` | `seo/technical-content-foundation-2026-12-04` @ `2672abfdbe3a9dd6892f95ea633deecef02d8d1f` | 37 ahead / 0 behind | Open, Draft, mergeable |

No formal reviews are recorded on either PR. Neither PR is merged.

## Exact-head automation

- PR #12: GitHub Actions run #359, ID `47711646467`, exact head `e42ed7f0c2c81728bc80eb2c3b7bccb3dbd8f5d1`, completed/success. Job steps passed: internal links/manifest/PWA, canonical/social metadata, Android TWA config, JavaScript syntax, question bank/packages, interaction smoke tests, DB security, progress/offline, auth redirects, Admin contracts.
- PR #16: GitHub Actions run #39, ID `47711862496`, exact head `2672abfdbe3a9dd6892f95ea633deecef02d8d1f`, completed/success. Steps passed: Node syntax and `scripts/verify_seo_foundation.js` contracts.

## Vercel Preview

- PR #12: READY; deployment `dpl_9ar5tYupbi2QAL2yUieJ6YsNmBFS`; commit `e42ed7f0c2c81728bc80eb2c3b7bccb3dbd8f5d1`; https://suksessnbt-5dfo14266-ai-ced3.vercel.app
- PR #16: READY; deployment `dpl_2CRfPmQEEziaNU4GQmz7nN1JLgqv`; commit `2672abfdbe3a9dd6892f95ea633deecef02d8d1f`; https://suksessnbt-583atkwqx-ai-ced3.vercel.app

READY confirms deployment availability, not browser QA.

## PR #16 file audit

All 11 changed paths were enumerated and inspected:
- `.github/workflows/seo-foundation.yml`
- `scripts/verify_seo_foundation.js`
- `docs/seo/fixtures/gsc-api-snapshot-2026-12-07.csv`
- `docs/seo/keyword-map.csv`
- `seo-dashboard.html`
- `index.html`
- `latihan.html`
- `materi.html`
- `docs/seo/PR16-RECONCILIATION-AND-QA.md`
- `docs/seo/PREVIEW-VALIDATION.md`
- `docs/seo/SEO-AUDIT-STRATEGY.md`

Source checks:
- The workflow runs Node 22 syntax checks for `js/latihan.js` and `js/main.js`, then the SEO verifier on branch pushes, PRs to main, and manual dispatch.
- The verifier checks title, description, canonical, one H1, OG title/description/image, Twitter card/title/description for homepage, `materi.html`, and `latihan.html`; quiz wiring; dashboard noindex and CSV parser contracts; robots and sitemap structure; and exclusion of login/dashboard/offline URLs.
- Dashboard declares `noindex,nofollow`; it processes CSV in-browser and does not upload or persist the file.
- The fixture parser tests cover seven rows, quoted CSV with BOM, semicolon/localized numeric input, malformed quote rejection, and invalid numeric rejection.
- Metadata verifier coverage in PR #16 is limited to three top-level public pages. PR #12's metadata verifier covers the integrated public metadata set (11 pages). Structured-data semantics and live rendering are not established by the PR #16 CI contract alone.

## GSC data integrity

The file `docs/seo/fixtures/gsc-api-snapshot-2026-12-07.csv` is a **test fixture normalized from seven Search Console API query/page rows**, not an original Google Search Console CSV export and not a live dashboard feed.

The underlying API snapshot previously retrieved for the verified property `https://suksessnbt.vercel.app/` covers 6 Nov–3 Dec 2026, query+page dimensions:
- 7 query/page rows, all pointing to `/materi/ppu.html`
- 10 impressions, 0 clicks, 0% CTR
- impression-weighted average position 42.31

These are sparse property data and must not be generalized to all pages or interpreted as ranking growth. The fixture's seven rows and aggregates are test expectations only. Browser import of an original GSC export remains untested.

The keyword map labels volume sources explicitly:
- DataForSEO Indonesia estimates dated 7 Dec 2026: `materi SNBT` 1,600/month; `latihan soal SNBT` 880/month; `belajar SNBT dari nol` 10/month; `tryout SNBT online` 10/month.
- Other map rows are marked unverified.
These are third-party estimates, not Search Console impressions or actual search demand guarantees.

## Technical SEO audit findings

- Canonical/title/description/OG/Twitter metadata are source-checked by CI. PR #12 also validates canonical/social metadata on the integrated public pages.
- `robots.txt` contains a wildcard user-agent and canonical sitemap URL.
- `sitemap.xml` has at least 50 URL entries by source verifier; login, dashboard, SEO dashboard, and offline are asserted absent.
- The SEO dashboard has noindex/nofollow.
- The homepage includes JSON-LD source markup; this audit did not perform a live Rich Results Test or validate every schema property against rendered production output.
- Internal link/manifest/PWA checks pass in PR #12 CI. PR #16 itself does not add a full site-wide crawler.
- Material page content, indexability, and canonical metadata are source-level checks, not proof of Google indexing.
- No ranking, indexing coverage, traffic uplift, or conversion claim is made.

## Browser, mobile, Lighthouse and Preview limitations

Earlier browser automation for this branch was redirected to Vercel team SSO for `/`, `/latihan.html`, and `/seo-dashboard.html`. Authenticated E2E interaction remains NOT TESTED: quiz start/timer/answer/navigation/submit/score/review/retry, dashboard CSV upload/clear/metrics/trend, and mobile layout.

The Preview Lighthouse attempt measured Vercel SSO pages and is invalid as a site measurement. Available Production baseline is limited to one mobile homepage sample (Performance 94, Accessibility 98, Best Practices 96, SEO 100, LCP 2504 ms, CLS 0.018); no post-fix practice-page CLS or desktop score is available. This is not a complete Lighthouse audit.

## Recommendation

- PR #12: keep open and request formal review. Its source/CI/Preview checks are green; authenticated browser QA remains a release caveat.
- PR #16: keep Draft. Exact-head CI and Preview are green, but authenticated browser E2E, original GSC CSV import, mobile/desktop page-specific Lighthouse, and rendered structured-data checks remain open.
- Do not merge or deploy Production based only on CI or Vercel READY.
