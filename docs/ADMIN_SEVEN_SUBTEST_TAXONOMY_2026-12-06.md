# Admin Seven-Subtest Taxonomy — 2026-12-06

The bank editor now offers the seven SNBT subtest identifiers used by the student practice bank:
- PU — Penalaran Umum
- PPU — Pengetahuan dan Pemahaman Umum
- PBM — Pemahaman Bacaan dan Menulis
- PK — Pengetahuan Kuantitatif
- PM — Penalaran Matematika
- LI — Literasi Bahasa Indonesia
- LE — Literasi Bahasa Inggris

The Admin API independently validates the subject identifier, so a caller cannot bypass the UI and save an arbitrary subject label.

Verification is through static regression contracts and CI. Existing legacy bank rows with a noncanonical subject identifier are not migrated by this change and may need manual review before editing. No database writes or Production changes were made.
