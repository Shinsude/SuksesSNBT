# SEO Audit & Growth Plan — SNBT Learning Center

Audit date: 4 December 2026  
Production baseline: `main` / `e457737d8f9a946b63b6172516f6b675bb7e2a67`  
Production host checked: `https://suksessnbt.vercel.app/`  
Scope: public HTML pages and static SEO assets in the canonical GitHub repository.

## Executive summary

The live homepage is crawlable (HTTP 200), has Indonesian language markup, a unique title and meta description, self-referencing canonical, index/follow robots directive, Open Graph metadata, and JSON-LD for EducationalOrganization + WebSite. `robots.txt` returns HTTP 200 and allows crawling; it references the live sitemap. `sitemap.xml` returns HTTP 200 and contains 58 URLs. The sitemap URLs correspond to repository HTML paths (the root URL maps to `index.html`); authentication pages `login.html` and `dashboard.html` are excluded from the sitemap and already use `noindex, follow`.

This is a positive technical baseline, not proof that Google has indexed the URLs or assigned rankings. Search Console and Analytics property data were not accessible in this audit, so clicks, impressions, CTR, average position, indexing coverage, and query demand remain unverified.

### Verified positives

- Live homepage and sampled public pages returned HTTP 200.
- Homepage title: “SNBT Learning Center — Belajar UTBK-SNBT dari Nol Gratis”; meta description is 155 characters.
- Core pages have distinct titles, descriptions, canonicals, H1s, Open Graph and JSON-LD.
- Sampled subtest page has a descriptive title, description, canonical, and one H1.
- `robots.txt` is valid and points to `https://suksessnbt.vercel.app/sitemap.xml`.
- Sitemap has 58 URLs and no sitemap entry was found without a corresponding HTML file in the current main tree.
- Login and dashboard pages are noindex and excluded from the sitemap.
- Production deployment currently serves commit `e457737...`, which matches GitHub `main` at audit time.

### Issues and opportunities

| Priority | Finding | Impact / action |
|---|---|---|
| P1 | `latihan.html` had no H1 | Added one descriptive H1 and introductory copy on the SEO branch; verify layout and quiz flow in Preview. |
| P1 | Search Console / GA4 metrics unavailable | Connect verified property data before claiming indexed count, CTR, rankings, or keyword winners. |
| P1 | Sitemap `lastmod` values are all 2026-11-26 | Do not mass-update dates. Update each URL's lastmod only when its content materially changes; regenerate sitemap from actual source dates. |
| P1 | Broad homepage claim “150+ soal” vs interactive page says 28 questions | Validate the count against the complete accessible content inventory and make claims consistent; don't inflate counts. |
| P2 | Many lesson pages are discoverable only through parent/category paths | Strengthen contextual links between lesson pages, subtest hubs, examples, and practice pages. |
| P2 | 2027 guide includes time-sensitive admissions details | Cite official SNPMB sources and review dates/rules on every cycle; separate stable study advice from changing policy. |
| P2 | No public evidence of field Core Web Vitals or mobile usability reports | Run Lighthouse/PageSpeed on representative mobile pages and use GSC CWV report when access is available. |
| P2 | Search competitor pages offer fuller timed simulations, score context, and learning routes | Differentiate through beginner-friendly worked examples, original explanations, transparent practice scope, and a clear route from lesson → practice → review. |

## Public-page technical inventory

The repository tree contains 58 sitemap URLs, plus private/noindex and support pages. Sitemap URL coverage was compared with the HTML paths on `main`; all listed sitemap URLs have a matching HTML source path. The root sitemap URL maps to `index.html`.

All 58 sitemap URLs were fetched from Production and returned HTTP 200 (10 + 10 + 10 + 10 + 10 + 8 checks). This verifies response status for the submitted sitemap set, not Google's indexed state.

Pages sampled live:
- `/` — HTTP 200; title, description, canonical, robots, H1, WebSite + EducationalOrganization JSON-LD.
- `/panduan-snbt.html` — HTTP 200; title, description, canonical, H1, article/webpage/breadcrumb/FAQ structured data.
- `/materi/pu-pertemuan-1.html` — HTTP 200; descriptive title, description, canonical, H1.
- `/latihan.html` — HTTP 200; before this branch it had title, description, canonical and FAQ/WebPage JSON-LD but no H1. This branch adds the H1 and clearer introduction.
- `/robots.txt` — HTTP 200; allow-all plus sitemap reference.
- `/sitemap.xml` — HTTP 200; 58 URLs.

Representative metadata inventory:
- Homepage: title 56 chars, description 155 chars, one H1.
- Materi hub: title 49 chars, description 115 chars, one H1.
- Panduan: title 92 chars, description 147 chars, one H1 (consider shortening the title for clarity, not to hit a rigid character target).
- Kamus: title 77 chars, description 136 chars, one H1.
- Contoh soal: title 78 chars, description 136 chars, one H1.
- Latihan: title 70 chars, description 131 chars, zero H1 before branch change.
- Seven subtest hub pages: each sampled page has a unique title, description, canonical, and one H1.

Note: snippets can be rewritten by Google. Character counts are editorial diagnostics, not ranking rules.

## Keyword strategy and intent map

No exact monthly search volumes or difficulty scores are asserted because no verified keyword-data source/property was connected. The attached `keyword-map.csv` is a prioritized intent hypothesis to validate with Search Console and a keyword research tool.

Primary clusters:
1. Learn from zero: persiapan SNBT, belajar SNBT dari nol, cara belajar UTBK-SNBT.
2. Practice: latihan soal SNBT, contoh soal SNBT dan pembahasan, soal SNBT per subtes.
3. Simulation: tryout SNBT online, simulasi UTBK SNBT, latihan SNBT dengan timer.
4. Curriculum: materi UTBK-SNBT, materi Penalaran Umum/PPU/PBM/PK, Literasi Indonesia/Inggris, Penalaran Matematika.
5. Decision support: jadwal belajar SNBT, strategi belajar SNBT, istilah SNBT.

Map one dominant intent to each landing page. Avoid creating many near-duplicate pages for slight keyword variations.

## Content roadmap (people-first)

| Sequence | Proposed content | Search intent | Unique value / evidence |
|---|---|---|---|
| 1 | Panduan belajar SNBT dari nol: diagnostic → weekly plan | Informational | Original 4-week starter plan with realistic study blocks and self-checks |
| 2 | Latihan Penalaran Umum: pola, silogisme, evaluasi argumen | Practice | New original questions with step-by-step reasoning and common distractors |
| 3 | Latihan PPU & PBM berbasis teks | Practice | Annotated reading examples, evidence tracking, and answer elimination |
| 4 | Pengetahuan Kuantitatif: konsep inti + worked examples | Learning | Fully worked calculations, alternative methods, and error analysis |
| 5 | Literasi Indonesia/Inggris: inference and main idea | Learning | Original short passages and explain-why-not explanations |
| 6 | Penalaran Matematika berbasis data | Learning | Original tables/graphs and multi-step modelling walkthroughs |
| 7 | Cara mengevaluasi hasil latihan | Informational | A repeatable error log and next-session plan; no unsupported score predictions |

Every article must include a named reviewer/editor only when real, sources for changing facts, original examples, last-reviewed date, and relevant links to the actual learning tool. Never fabricate credentials, testimonials, score claims, or official status.

## Competitor observations (public search sample, 4 Dec 2026)

- Ruangguru SNBT Center promotes a broad study ecosystem: learning materials, drill questions, scheduled tryouts, campus simulation, and editorial content. Source: `https://app.ruangguru.com/utbk-center/`.
- AmbisPTN's tryout landing page foregrounds a full-length 7-subtest simulation, timing, explanations, and score/rank context. Source: `https://ambisptn.com/tryout-snbt`.
- SIAPPTN highlights an ongoing tryout calendar and archive of previous sessions. Source: `https://siapptn.com/`.
- Pintarly's tryout pages explain simulation, follow-up practice, and learning from results. Source: `https://www.pintarly.id/tryout`.
- UTBKGratis separates free materials and free tryout pages, with a clear seven-subtest learning route. Sources: `https://utbkgratis.com/materi`, `https://utbkgratis.com/tryout`.

This is a qualitative sample of publicly visible landing pages, not a complete market census or proof of their traffic/rankings. SNBT Learning Center should compete on clarity for beginners, original explanations, trustworthy sourcing, and a coherent learning loop—not keyword stuffing or copied feature claims.

## Search Console / Analytics checklist

When the owner connects the correct Google account/property:
- Verify the exact Domain property and URL-prefix property for `https://suksessnbt.vercel.app/` (and the eventual canonical domain if ownership changes).
- Confirm the submitted sitemap is the live URL and inspect its “Success” status, discovered URLs, and last read date.
- Review Page indexing: indexed/not indexed reasons, duplicate canonical, crawled/discovered currently not indexed, blocked, redirect, and 404 samples.
- Performance: last 3 months and 16 months; query/page/country/device; clicks, impressions, CTR, average position; branded vs non-branded query split.
- Inspect key URLs with URL Inspection and request indexing only after meaningful fixes.
- GA4: confirm correct web stream, page_view, consent behavior, referral exclusions, and key events (registration start/completion and learning CTA) without sending personal data.
- Annotate releases and content updates to compare before/after periods.

## Measurement cadence and decision rules

- Weekly: sitemap/indexing errors, new 404s, top queries/pages, CTR shifts, and release annotations.
- Monthly: content refresh decisions, query clusters with impressions but weak CTR, pages with impressions but low engagement, and device split.
- Use 28-day and 90-day comparisons; avoid drawing conclusions from one-day fluctuations.
- Prioritize pages with impressions but low CTR for title/snippet testing; pages with impressions but weak position need better intent coverage and internal links; pages with no impressions need indexing/technical checks before content expansion.
- Average position is an aggregate metric and not a stable per-user rank. Do not promise first-page placement.

## Validation plan for this PR

- Preserve existing Supabase/auth scripts, application JS, quiz data, and navigation.
- Confirm only `latihan.html` is modified in the application surface.
- Verify HTML structure (one H1 on practice page), title/description/canonical, and no change to quiz module or endpoints.
- After Preview deployment, test HTTP 200, mobile layout, quiz start/answer/submit/review, login state, and browser console.
- Run Lighthouse/PageSpeed for homepage, guide, practice, and one lesson page; capture LCP, INP, CLS and accessibility. No field metrics are claimed from source inspection.
- Verify sitemap/robots and inspect key URLs in Search Console after merge/deploy approval.

## Access and evidence limitations

- Google Search Console and Google Analytics account/property reports were not available to this audit session. No indexing count, clicks, impressions, CTR, position, or GA4 traffic values are fabricated.
- Floot visitor analytics for the prototype are not relevant to the Vercel production website and require a paid Floot plan; no Floot analytics were used as a substitute.
- No DNS, domain, Production deployment, Search Console submission, or Analytics configuration was changed.
