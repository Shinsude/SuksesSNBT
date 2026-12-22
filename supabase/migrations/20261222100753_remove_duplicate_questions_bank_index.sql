-- Remove the duplicate (bank_id, sort_order) index flagged by Supabase Database Linter.
-- Keep questions_bank_order_idx, which was created by the original content-management migration.
DROP INDEX IF EXISTS public.questions_bank_sort_idx;
