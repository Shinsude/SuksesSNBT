-- Cache the complete JWT once per statement so policy checks do not re-run auth.jwt() per row.
ALTER POLICY "Read learning materials" ON public.learning_materials
USING (
  status = 'published'
  OR ((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin'
  OR ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true'
);
ALTER POLICY "Admins insert learning materials" ON public.learning_materials
WITH CHECK (
  ((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin'
  OR ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true'
);
ALTER POLICY "Admins update learning materials" ON public.learning_materials
USING (
  ((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin'
  OR ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true'
)
WITH CHECK (
  ((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin'
  OR ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true'
);
ALTER POLICY "Admins delete learning materials" ON public.learning_materials
USING (
  ((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin'
  OR ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true'
);

ALTER POLICY "Read question banks" ON public.question_banks
USING (
  status = 'published'
  OR ((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin'
  OR ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true'
);
ALTER POLICY "Admins insert question banks" ON public.question_banks
WITH CHECK (
  ((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin'
  OR ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true'
);
ALTER POLICY "Admins update question banks" ON public.question_banks
USING (
  ((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin'
  OR ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true'
)
WITH CHECK (
  ((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin'
  OR ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true'
);
ALTER POLICY "Admins delete question banks" ON public.question_banks
USING (
  ((select auth.jwt()) -> 'app_metadata' ->> 'role') = 'admin'
  OR ((select auth.jwt()) -> 'app_metadata' ->> 'admin') = 'true'
);
