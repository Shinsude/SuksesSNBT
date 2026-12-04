create policy "Public can read published learning materials" on public.learning_materials for select to anon, authenticated using (status = 'published');
create policy "Public can read published question banks" on public.question_banks for select to anon, authenticated using (status = 'published');
create policy "Public can read questions from published banks" on public.questions for select to anon, authenticated using (exists (select 1 from public.question_banks b where b.id = questions.bank_id and b.status = 'published'));
