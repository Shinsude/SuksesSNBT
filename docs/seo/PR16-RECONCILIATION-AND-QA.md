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


## Sinkronisasi Tahap 1 — 5 Desember 2026 (supersedes)

Pemeriksaan ulang langsung terhadap GitHub pada 2026-12-05. Bagian ini menggantikan angka/status yang berbeda pada catatan sebelumnya; riwayat audit lama dipertahankan untuk jejak audit.

| Item | Status | Bukti terkini |
|---|---|---|
| PR #16 lifecycle | PASS (status tercatat) | Open, Draft, not merged. Base `main` SHA `e457737d8f9a946b63b6172516f6b675bb7e2a67`; head `seo/technical-content-foundation-2026-12-04` SHA `fbb97f7642887b8aabebfe6b0bfc5cf29d5ad8e4`; updated 2026-12-05T05:14:20Z. |
| PR #16 compare | PASS | Head is 10 commits ahead, 0 behind `main`; merge base equals main SHA `e457737d8f9a946b63b6172516f6b675bb7e2a67`. Changed files: this report, PREVIEW-VALIDATION.md, SEO-AUDIT-STRATEGY.md, keyword-map.csv, latihan.html, seo-dashboard.html. |
| PR #16 GitHub Actions | BLOCKED / NOT RUN | Query for event `pull_request` at exact head `fbb97f7642887b8aabebfe6b0bfc5cf29d5ad8e4` returned zero workflow runs. Vercel Preview status is a separate deployment signal and is not CI. |
| PR #16 latihan source | PASS | Current branch `latihan.html`: one H1 (`Latihan Soal SNBT Interaktif untuk 7 Subtes`), canonical `https://suksessnbt.vercel.app/latihan.html`, descriptive title and meta description, OG title/description, Twitter card, and `js/latihan.js` reference. Source contains zero literal backslash-n sequences. |
| PR #16 28-question claim | NOT TESTED | Page metadata title/OG description state 28 questions. `js/latihan.js` contains the questionSets source; a fresh automated count of actual rendered questions was not run. Do not use this audit as runtime proof of the exact count. |
| PR #12 lifecycle | PASS (status tercatat) | Open, non-Draft, not merged. Base `integrasi-snbt-learning-center-2026-11` SHA `09f44f2d7b7c32755d54970e0d10eec19062082e`; head `feat/p0-seo-metadata-reconciliation` SHA `58417980029c3c53005a7ed7952e50525da2e164`; updated 2026-12-05T05:14:29Z. |
| PR #12 compare | BLOCKED for merge | Diverged: 34 commits ahead, 1 behind. Base tip SHA `396b7d39fd0b995481b5b21f93c7cdf591321cb5`; merge base `09f44f2d7b7c32755d54970e0d10eec19062082e`. Do not merge before reconciling the one-commit base drift. |
| PR #12 GitHub Actions | PASS | Latest queried `pull_request` workflow at exact head `58417980029c3c53005a7ed7952e50525da2e164`: “Verify SuksesSNBT”, run #342, completed, conclusion success. This is GitHub Actions, not Vercel. |
| PR #12 latihan catalogue | PASS (source) | The seven cards/links remain: PU, PPU, PBM, PK, PenMat, LI, LE, each routes to `paket-latihan.html?subtest=<key>`. H1 is `Latihan Soal SNBT untuk 7 Subtes`; title and description describe choosing seven-subtest packages. No `js/latihan.js` interactive quiz reference is present, as expected for the catalogue. |
| PR #12 metadata | PASS with note | Canonical is self-referencing `https://suksessnbt.vercel.app/latihan.html`; OG title/description match the seven-package catalogue; Twitter card is `summary_large_image`. Explicit `twitter:title` and `twitter:description` tags are absent (platform fallback to OG may apply); record this as absent, not as explicit tags. The inaccurate “28 soal” OG description has been corrected in head `5841798`. |
| PR #12 Vercel Preview | PASS (deployment only) | Vercel bot comment reports Preview deployment READY at `https://suksessnbt-git-feat-p0-seo-metadata-reconciliation-ai-ced3.vercel.app`, deployment `4RahUc4XxMtj8JeB3RE3xUgzntiX`, updated 2026-12-05T05:14:28.729Z. This does not replace GitHub Actions or browser QA. |
| PR #16 Preview/browser QA and CLS | BLOCKED / NOT TESTED | No current-head authenticated browser run or post-fix CLS measurement was available. Prior Preview audit was redirected to Vercel SSO. Do not claim runtime interaction, console/network, or post-fix CLS success. |
| Real GSC CSV import | NOT TESTED | No authentic exported CSV was supplied or imported in this re-check. Synthetic parser checks recorded earlier are not real-export validation. |

### File-level change inventories

- PR #16 (6 files): `docs/seo/PR16-RECONCILIATION-AND-QA.md`, `docs/seo/PREVIEW-VALIDATION.md`, `docs/seo/SEO-AUDIT-STRATEGY.md`, `docs/seo/keyword-map.csv`, `latihan.html`, `seo-dashboard.html`.
- PR #12 (14 files): `.github/workflows/verify.yml`, `index.html`, `latihan.html`, `materi.html`, `materi/literasi-indonesia.html`, `materi/literasi-inggris.html`, `materi/pbm.html`, `materi/penalaran-matematika.html`, `materi/penalaran-umum.html`, `materi/pk.html`, `materi/ppu-pertemuan-1.html`, `materi/ppu.html`, `offline.html`, `scripts/verify_seo_metadata.js`.

### SUPERSEDED notes

- SUPERSEDED: PR #16 was 9 commits ahead; current compare is 10 ahead, 0 behind.
- SUPERSEDED: PR #16 CI check against head `ee124fab...`; current head is `fbb97f7...` and has no returned pull_request workflow run.
- SUPERSEDED: PR #12 CI run #341 / head `b24c151...`; latest exact-head run is #342 on `5841798...` and succeeded.
- SUPERSEDED: PR #12 was 33 commits ahead; current compare is 34 ahead, 1 behind.
- SUPERSEDED: PR #12 OG description still said “28 soal”; current head's OG description now accurately describes seven packages.
- SUPERSEDED: Search Console was not connected; latest OpenSEO project context reports it connected. GA4 remains disconnected (see project context / measurement notes).

### Tahap 1 disposition

No application source, authentication, quiz logic, Supabase, Edge Function, DNS, Vercel Production setting, or Production deployment was changed in this documentation synchronization. Neither PR was merged. Keep PR #16 Draft pending browser QA, post-fix CLS and real CSV validation. Keep PR #12 unmerged until its 1-commit base drift is reconciled and reviewed. Stop here pending coordinator instruction for Tahap 2.


## Pembaruan lanjutan — 5 Desember 2026

Audit tambahan setelah sinkronisasi Tahap 1:

- PR #16: dokumentasi ini sudah berada di branch SEO setelah commit dokumentasi `84a1dd87e321d111d8fab110630e76591be6dbfa`. Pemeriksaan head tersebut menemukan 11 commits ahead dan 0 behind dari `main`. Commit dokumentasi ini sendiri menambah satu commit di atas snapshot tersebut. Tidak ada workflow `pull_request` atau `push` yang dikembalikan untuk SHA `84a1dd87e321d111d8fab110630e76591be6dbfa`; status CI untuk head sesudah update tetap harus diverifikasi lagi.
- PR #12: dibuat commit `52f3b27d34821441fb44e49f1616d47609e1e86f` untuk menyamakan isi `css/celadon-system.css` dengan perubahan CSS yang ada pada base commit `396b7d39fd0b995481b5b21f93c7cdf591321cb5`. Ini hanya sinkronisasi konten file, bukan merge atau rebase commit base.
- Setelah commit tersebut, GitHub compare PR #12 masih melaporkan 35 commits ahead dan 1 behind karena commit ancestry base belum masuk ke riwayat head. File CSS kini identik pada kedua branch, tetapi status behind **belum terselesaikan secara ancestry**. Jangan menganggap branch sudah up-to-date atau merge-ready.
- Query Actions untuk event `pull_request` pada commit `52f3b27d34821441fb44e49f1616d47609e1e86f` mengembalikan nol run. CI exact-head belum terverifikasi; run #342 pada SHA sebelumnya tidak membuktikan commit ini lulus.
- Perubahan CSS yang dipindahkan hanya selector visual untuk katalog materi dan komponen terkait. Tidak ada perubahan logika aplikasi, latihan, atau autentikasi.

Status tindakan: PASS untuk sinkronisasi isi file CSS; BLOCKED untuk rekonsiliasi ancestry PR #12; NOT RUN untuk CI exact-head setelah commit sinkronisasi.


### Hasil CI susulan — PR #12 (5 Desember 2026)

- GitHub Actions kemudian mengembalikan workflow run **#345**, ID `47547494741`, pada exact head `52f3b27d34821441fb44e49f1616d47609e1e86f`.
- Status run: completed / success. Job `verify` sukses pada seluruh langkah: internal links/PWA, canonical dan social metadata, Android TWA, JavaScript syntax, question bank/packages, tryout/subtest interactions, student question-bank security, progress ownership/offline retention, auth redirect wiring, serta Admin authorization/CRUD/audit contracts.
- Ini memperbarui status sebelumnya yang menyatakan belum ada run pada exact head; hasil terkini **PASS untuk GitHub Actions PR #12**.
- Branch relation PR #12 tetap 35 ahead / 1 behind; CI sukses tidak menyelesaikan ancestry drift. Browser QA dan Vercel runtime tetap terpisah dari CI.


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
