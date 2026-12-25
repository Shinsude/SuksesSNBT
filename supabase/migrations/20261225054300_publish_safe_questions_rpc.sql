-- Expose published question prompts without answer keys or explanations.
create or replace function public.get_published_questions(p_subject text default null)
returns table (
  id uuid,
  subject text,
  bank_title text,
  prompt text,
  options jsonb,
  difficulty text,
  sort_order integer
)
language sql
stable
security definer
set search_path = ''
as $function$
  select q.id, b.subject, b.title, q.prompt, q.options, q.difficulty, q.sort_order
  from public.questions q
  join public.question_banks b on b.id = q.bank_id
  where b.status = 'published'
    and (p_subject is null or upper(b.subject) = upper(p_subject))
  order by b.subject, q.sort_order, q.created_at, q.id;
$function$;

revoke all on function public.get_published_questions(text) from public;
grant execute on function public.get_published_questions(text) to anon, authenticated, service_role;
