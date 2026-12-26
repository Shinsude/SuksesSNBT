# Supabase migration history

The filenames in `supabase/migrations/` must match the versions recorded by the production project's `supabase_migrations.schema_migrations` history. Do not rename an applied migration or reuse an applied version.

## Applied in production

The following versions were verified against the production migration history on 2026-12-26:

| Version | Migration |
|---|---|
| 20261114100705 | snbt_user_progress |
| 20261115181922 | harden_snbt_table_permissions |
| 20261124014412 | create_admin_content_management |
| 20261124014622 | lock_content_tables_to_admin_and_index_owners |
| 20261124014643 | optimize_content_admin_rls_policies |
| 20261124020338 | publish_learning_content_read_access |
| 20261124020432 | keep_answer_keys_private |
| 20261124021643 | admin_audit_trail_and_content_indexes |
| 20261213163634 | materi_storage |
| 20261213163643 | practice_rate_limit |
| 20261222100753 | remove_duplicate_questions_bank_index |
| 20261222100758 | consolidate_content_read_rls |
| 20261222100910 | grant_public_learning_materials_read |
| 20261222101023 | optimize_content_rls_jwt_initplan |
| 20261223083751 | remote_download_pdf_viewer |
| 20261223084100 | harden_remote_pdf_access |
| 20261225053904 | add_submit_attempt_rpc |
| 20261225054445 | harden_submit_attempt_rpc |
| 20261225054642 | publish_safe_questions_rpc |
| 20261225055709 | reject_anonymous_submit_attempt |

The initial `add_submit_attempt_rpc` source file was restored during reconciliation. Its function is subsequently hardened by the following migrations in this sequence.

## Pending migration

`20261226000000_lock_progress_writes_to_rpc.sql` is intentionally present in source control but has **not** been applied to production. It revokes direct client insert/update/delete access to `progress_entries`, leaving scoring writes to the trusted `submit_attempt` RPC.

Apply it only after all supported clients have been updated and the native Android release is ready for distribution. Current web and Android source clients use the RPC, but no signed production APK has been published yet.

## Verification

Run:

```sh
node scripts/verify_migration_history.js
node scripts/verify_submit_attempt_rpc.js
```

The migration-history guard checks that all 20 applied production versions have source files, that obsolete provisional filenames are absent, and that the pending write-lock migration sorts after the latest applied production version.
