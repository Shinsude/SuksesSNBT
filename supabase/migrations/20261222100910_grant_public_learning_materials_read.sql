-- The public materials page uses the publishable key directly.
-- RLS already limits anon reads to published rows; grant only the required table privilege.
GRANT SELECT ON public.learning_materials TO anon;
