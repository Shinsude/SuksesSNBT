# PR #16 follow-up: reconciliation and QA

Audit date: 2026-12-04  
Production domain: https://suksessnbt.vercel.app/  
SEO branch: seo/technical-content-foundation-2026-12-04

## P0 repair: literal newline text

- Removed the two literal backslash-n sequences immediately after the H1 and introductory paragraph in `latihan.html`.
- Kept exactly one descriptive H1: `Latihan Soal SNBT Interaktif untuk 7 Subtes`.
- Retained title, meta description, canonical, Open Graph/Twitter metadata, JSON-LD, navigation, and `js/latihan.js`.
- Commit: `71899b88c541e7e30fba73efc978b822b1e99192`.
- Preview deployment: `suksessnbt-eszp26nsj-ai-ced3.vercel.app` (READY).
- Latest Preview smoke test returned HTTP 200, exactly one H1, canonical present, and no literal newline escape sequence.

## PR #12 reconciliation

- PR #12: base `integrasi-snbt-learning-center-2026-11`, head `feat/p0-seo-metadata-reconciliation`.
- PR #16: base `main`, head `seo/technical-content-foundation-2026-12-04`.
- Comparing the SEO head against the integration base reported `diverged`, 29 commits ahead and 298 behind; this is not a safe blind-merge or retarget candidate.
- PR #12's `latihan.html` is the integrated seven-package practice catalogue. PR #16's `latihan.html` is a standalone 28-question interactive practice flow and is not equivalent.
- Selectively updated only PR #12's practice page title, description, Open Graph title, and H1 to match the integrated catalogue. Removed the inaccurate 28-question claim; preserved all catalogue cards, navigation, CSS references and page content.
- Commit on PR #12 head: `b24c15163da010e73e170dfaa6068f36d5d0e52d`.
- No PR was merged or retargeted.

### Integration and rollback

1. Treat PR #12's integration branch as the source of truth for the integrated practice catalogue and its navigation/feature wiring.
2. Keep PR #16 as a separate SEO foundation proposal against `main`; port only independently reviewed metadata or documentation changes when they match the integration page's actual content.
3. Do not merge PR #16 into the integration branch wholesale. Resolve any later conflict file-by-file against the integration branch.
4. Roll back either selective change by reverting its single commit on its own branch. No database migration, auth change, or production deployment is involved.

## SEO dashboard CSV hardening

- Added UTF-8 BOM removal, delimiter detection for comma/semicolon/tab, quoted-field and escaped-quote parsing, CRLF/LF handling, header aliases, and localized number/percentage parsing.
- Added a date-based impressions trend when a `Date`/`Tanggal` column exists.
- Clicks, impressions and average position are aggregated from imported rows; CTR is recalculated from total clicks / total impressions. Average position is impressions-weighted.
- Indexing counts remain explicitly manual. No Search Console numbers are fabricated or automatically persisted.
- Dashboard keeps `noindex,nofollow`.
- Synthetic parser fixtures passed for BOM + quoted comma, semicolon + Indonesian number formatting, and tab-separated daily rows. This is a parser unit check, not proof against a real GSC export.
- Latest Preview smoke test: dashboard HTTP 200 and response header `X-Robots-Tag: noindex`.

## Production crawl and Lighthouse evidence

OpenSEO audit ID: `2007cb1d-a37e-42bc-a1d4-2efbddcc3b02`.

- Crawl completed 50 pages; crawl stopped at the configured 50-page cap with 12 discovered URLs not crawled.
- Findings: one missing H1 (Production `/latihan.html` at audit time), 50 heading-order skip notices, 41 long-title notices, and the crawl page-limit notice.
- The Production crawl happened before this branch's P0 repair; it is a baseline, not a post-fix Production verification.
- No sampled page fetch error was surfaced in the crawl results; a full 62-page crawl remains outstanding.

### Lighthouse sample (mobile)

| Page | Performance | Accessibility | Best practices | SEO | LCP ms | CLS |
|---|---:|---:|---:|---:|---:|---:|
| / | 94 | 98 | 96 | 100 | 2502 | 0.018 |
| /contoh-soal-snbt.html | 99 | 98 | 96 | 100 | 1611 | 0.029 |
| /latihan.html | 75 | 98 | 96 | 100 | 2622 | 0.504 |
| /materi.html | 99 | 98 | 96 | 100 | 1719 | 0.000 |
| /materi/literasi-indonesia.html | 89 | 98 | 96 | 100 | 1573 | 0.214 |
| /materi/literasi-inggris.html | 84 | 98 | 96 | 100 | 2497 | 0.206 |
| /materi/pbm.html | 82 | 98 | 96 | 100 | 2495 | 0.234 |
| /materi/penalaran-matematika.html | 95 | 98 | 96 | 100 | 1570 | 0.129 |
| /materi/penalaran-umum.html | 99 | 98 | 96 | 100 | 1590 | 0.014 |

Mobile LCP on homepage was 2.50 s. The largest mobile stability issue in this sample is `/latihan.html` (CLS 0.504); also investigate the three materi pages with CLS above 0.20. INP was not returned by this Lighthouse integration, so it is unknown, not zero.

### Lighthouse sample (desktop)

All ten sampled desktop pages scored 92–99 performance, 97–98 accessibility, 96 best practices, and 100 SEO. Desktop LCP ranged from 489–839 ms. Desktop CLS was highest on `/materi/literasi-indonesia.html` (0.199) and `/materi/lit-eng-pertemuan-1.html` (0.170). INP was not returned.

The required dedicated guide-page Lighthouse run is tracked separately because the first sample did not include `/panduan-snbt.html`.

## Google measurement access

- OpenSEO project created: `a8e2d295-9cf6-4c51-b803-9a7c98b14808`.
- Search Console query returned `not_connected`; no clicks, impressions, CTR, average position, indexing or sitemap submission status could be verified.
- No GA4 properties were visible to the connected OpenSEO project. No GA4 traffic or event data is claimed.
- Connect the verified Search Console property and GA4 property through the project Integrations page before using URL Inspection or performance reporting.
- No Google settings, sitemap submission, DNS, production deployment, or Production configuration were changed.

## Browser and CI limits

- Preview HTTP smoke checks were performed for homepage, practice page, dashboard, robots.txt and sitemap.xml.
- Browser interaction QA (start, answer selection, submit, timer, score, explanations), physical mobile QA, and real-device testing were not run. HTTP checks do not execute JavaScript.
- No GitHub Actions workflow run was returned for the two updated commits in the queried pull_request event; CI status must be checked on the PR checks tab.
- No Production deployment or merge was performed.


## Re-check and execution status — 5 December 2026

This section supersedes stale connection/CI statements above where they conflict.

| Work item | Status | Evidence / limitation |
|---|---|---|
| Literal newline repair | PASS (source check) | Commit 71899b88c541e7e30fba73efc978b822b1e99192 is included in PR #16 history. Current SEO-branch `latihan.html` contains one H1 and the cleaned intro markup. No full browser rendering assertion was available in this run. |
| PR #16 CI | BLOCKED / NOT RUN | No GitHub Actions run was returned for head ee124fab42ee65e60094740a32679fbbf0aecc70 on pull_request event. This is not a passing check. |
| PR #12 CI | PASS | Workflow “Verify SuksesSNBT”, run #341, conclusion success, for head b24c15163da010e73e170dfaa6068f36d5d0e52d. |
| PR #12 branch relation | BLOCKED for merge recommendation | GitHub compare now reports diverged: 33 commits ahead and 1 behind relative to integration base. Changed files are 11 HTML metadata targets, offline.html, workflow and metadata verifier. No blind merge performed. |
| PR #12 practice page content | PASS (source comparison) | Base and PR head retain the same seven-subtest catalogue cards, routes and page structure. Only page heading and metadata were adjusted in the inspected portion. The OG description still says “28 soal” although this branch is a seven-package catalogue; review/correct that mismatch before merge. |
| PR #16 vs integration compatibility | BLOCKED | SEO branch page is a separate 28-question interactive experience, while integration branch is a seven-package catalogue linked to paket-latihan routes. Do not port/replace the full HTML. |
| Preview Lighthouse / CLS | BLOCKED | OpenSEO audit 16a7ab2f-4855-4bda-8f7c-c98bfae2f861 was started against Preview, but the crawler was redirected to Vercel SSO login before reading pages (0/10 pages; 0/20 Lighthouse runs at first status check). No post-fix CLS/LCP result is available. |
| Interactive browser QA | NOT TESTED | No browser automation session or authenticated Preview access was available. Timer, seven subtests, answer, submit, scoring, explanations, retry and back-to-material flows remain unverified end-to-end. |
| CSV parser synthetic tests | PASS (prior evidence only) | Existing three synthetic fixtures are recorded above. This re-check did not rerun the fixtures against the exact current browser runtime. |
| Real GSC CSV import | NOT TESTED | No original GSC export file was supplied in this session. |
| Search Console connection | PASS | OpenSEO project connection now reports connected for https://suksessnbt.vercel.app/. GA4 remains disconnected. |
| Search Console performance | PASS (data retrieval; sparse) | 28-day window 2026-11-05 to 2026-12-02: returned page row is /materi/ppu.html, 10 impressions, 0 clicks, CTR 0%, avg position 42.3. Country dimension: IDN, 10 impressions. Device dimension: DESKTOP, 10 impressions. Seven query rows in both 90-day and 16-month calls total 10 impressions and 0 clicks. These are returned rows, not proof of total lifetime/site-wide demand. |
| Search Console date series | PASS (data retrieval) | 26 daily rows returned for 2026-11-07 to 2026-12-02; impressions are concentrated on 2026-11-18 to 2026-11-24. No clicks in returned rows. |
| GA4 | BLOCKED | No connected GA4 property; traffic acquisition and conversion events unavailable. |
| Sitemap processing in Google | NOT TESTED | No verified sitemap submission/processing status in this execution. |

### PR and branch decisions

- PR #16 remains Draft. It is 9 commits ahead of main and 0 behind. Its latest head has no returned pull_request workflow run. Keep Draft because the interactive browser QA, preview Lighthouse, post-fix CLS and real GSC CSV validation are not complete.
- PR #12 remains open and non-draft. Its latest workflow run #341 passed, but the branch has diverged (33 ahead, 1 behind), and the catalogue OG description contains a likely inaccurate 28-question claim. Do not recommend merge until the single-behind base commit is reconciled and metadata is checked against visible content.
- No merge, Production deployment, DNS, Vercel Production configuration, Supabase, Auth, or Edge Function changes were made.

### Next safe actions

1. Make the Preview deployment accessible to the audit/browser runner or provide an authorized Preview URL/session; then rerun desktop/mobile interaction QA and Lighthouse on the exact current commit.
2. Inspect the source of CLS on /latihan.html with a browser performance trace before making CSS changes. Do not apply speculative layout changes.
3. Supply a genuine Search Console Performance CSV export (Queries, Pages, and Date) to validate the CSV parser against actual headers and values.
4. Reconcile PR #12's one-behind base commit with a file-by-file comparison, then correct its OG description so it describes the seven-package catalogue rather than 28 questions.
5. Keep PR #16 Draft until all P0 acceptance criteria have evidence.

Rollback: revert only the specific commit on its originating branch. Do not revert shared integration history or use a blind merge.
