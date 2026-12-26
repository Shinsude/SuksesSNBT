-- Bootstrap the trusted scoring RPC. Later migrations harden this function and reject anonymous-auth users.
create or replace function public.submit_attempt(
  p_client_id uuid,
  p_activity_type text,
  p_question_ids uuid[],
  p_answers jsonb default '{}'::jsonb,
  p_label text default 'Aktivitas SNBT'
)
returns jsonb
language plpgsql
security definer
set search_path = ''
as $function$
declare
  v_uid uuid := auth.uid();
  v_row public.progress_entries;
  v_ids uuid[] := p_question_ids;
  v_answers jsonb := coalesce(p_answers, '{}'::jsonb);
  v_total int;
  v_found int;
  v_correct int;
  v_blank int;
  v_subtests jsonb;
  v_subtest text;
begin
  if v_uid is null then
    raise exception 'login diperlukan' using errcode = '42501';
  end if;
  if p_client_id is null then
    raise exception 'client_id wajib' using errcode = '22023';
  end if;
  if p_activity_type not in ('latihan', 'tryout') then
    raise exception 'jenis aktivitas tidak valid' using errcode = '22023';
  end if;

  select * into v_row
  from public.progress_entries
  where user_id = v_uid and client_id = p_client_id;

  if v_row.id is null then
    v_total := coalesce(cardinality(v_ids), 0);
    if v_total < 1 or v_total > 200 then
      raise exception 'jumlah soal harus 1-200' using errcode = '22023';
    end if;
    if jsonb_typeof(v_answers) <> 'object' then
      raise exception 'jawaban harus objek' using errcode = '22023';
    end if;

    select count(*) into v_found
    from public.questions q
    join public.question_banks b on b.id = q.bank_id and b.status = 'published'
    where q.id = any(v_ids);

    if v_found <> v_total then
      raise exception 'soal tidak valid atau ganda' using errcode = '22023';
    end if;

    with graded as (
      select b.subject,
        nullif(btrim(v_answers ->> q.id::text), '') as answer,
        upper(btrim(q.correct_answer)) as answer_key
      from public.questions q
      join public.question_banks b on b.id = q.bank_id
      where q.id = any(v_ids)
    ),
    per_subject as (
      select subject,
        count(*) as question_count,
        count(*) filter (where upper(answer) = answer_key) as correct_count,
        count(*) filter (where answer is null) as blank_count
      from graded
      group by subject
    )
    select sum(correct_count), sum(blank_count),
      jsonb_object_agg(lower(subject), round(correct_count * 100.0 / question_count)),
      case when count(*) = 1 then min(subject) end
    into v_correct, v_blank, v_subtests, v_subtest
    from per_subject;

    insert into public.progress_entries (
      user_id, client_id, activity_type, label, score, correct_count,
      wrong_count, blank_count, total_count, completed_at, details
    )
    values (
      v_uid, p_client_id, p_activity_type,
      left(coalesce(nullif(btrim(p_label), ''), 'Aktivitas SNBT'), 200),
      round(v_correct * 100.0 / v_total),
      v_correct, v_total - v_correct - v_blank, v_blank, v_total, now(),
      jsonb_build_object(
        'subtest', v_subtest,
        'subtestScores', v_subtests,
        'question_ids', to_jsonb(v_ids),
        'answers', v_answers,
        'source', 'rpc'
      )
    )
    on conflict (user_id, client_id) do nothing;

    select * into v_row
    from public.progress_entries
    where user_id = v_uid and client_id = p_client_id;
  end if;

  -- Never return answer keys or explanations from this scoring endpoint.
  return jsonb_build_object(
    'score', v_row.score,
    'correct', v_row.correct_count,
    'wrong', v_row.wrong_count,
    'blank', v_row.blank_count,
    'total', v_row.total_count,
    'subtestScores', v_row.details -> 'subtestScores'
  );
end
$function$;

revoke all on function public.submit_attempt(uuid, text, uuid[], jsonb, text) from public, anon;
grant execute on function public.submit_attempt(uuid, text, uuid[], jsonb, text) to authenticated, service_role;
