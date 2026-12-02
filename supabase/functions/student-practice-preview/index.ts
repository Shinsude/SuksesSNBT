import { createClient } from "npm:@supabase/supabase-js@2.95.0";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "apikey, authorization, x-client-info, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
  "Access-Control-Expose-Headers": "Retry-After",
};
const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), {
  status, headers: { ...corsHeaders, "Content-Type": "application/json; charset=utf-8", "Cache-Control": "no-store" },
});
const fail = (message: string, status = 400) => json({ error: message }, status);
const clean = (value: unknown, max = 200) => String(value ?? "").trim().slice(0, max);
const uuid = (value: unknown) => /^[0-9a-f]{8}-[0-9a-f]{4}-[1-8][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i.test(clean(value, 64));

async function digestBucket(value: string, secret: string): Promise<string> {
  const key = await crypto.subtle.importKey(
    "raw", new TextEncoder().encode(secret), { name: "HMAC", hash: "SHA-256" }, false, ["sign"],
  );
  const digest = await crypto.subtle.sign("HMAC", key, new TextEncoder().encode(value));
  return [...new Uint8Array(digest)].map((byte) => byte.toString(16).padStart(2, "0")).join("");
}

async function enforceLimit(
  db: ReturnType<typeof createClient>,
  identity: string,
  secret: string,
  bankId: string,
  questionId: string,
  scope: "bank" | "question",
  limit: number,
): Promise<{ allowed: boolean; retryAfter: number }> {
  const key = await digestBucket(`practice-v1|${scope}|${identity}|${bankId}|${scope === "question" ? questionId : "*"}`, secret);
  const { data, error } = await db.rpc("consume_practice_rate_limit", {
    p_bucket_hash: key, p_limit: limit, p_window_seconds: 300,
  });
  if (error) {
    console.error("Practice rate-limit service failed.", error);
    throw new Error("rate_limit_unavailable");
  }
  const row = Array.isArray(data) ? data[0] : data;
  if (!row || typeof row.allowed !== "boolean") throw new Error("rate_limit_invalid_response");
  return { allowed: row.allowed, retryAfter: Math.max(1, Number(row.retry_after_seconds) || 300) };
}

Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: corsHeaders });
  if (req.method !== "POST") return fail("Method not allowed.", 405);
  try {
    const raw = await req.text();
    if (raw.length > 12000) return fail("Permintaan terlalu besar.", 413);
    const body = JSON.parse(raw || "{}");
    const action = clean(body.action, 40);
    const url = Deno.env.get("SUPABASE_URL");
    const secrets = JSON.parse(Deno.env.get("SUPABASE_SECRET_KEYS") || "{}");
    const secret = secrets.default || Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
    if (!url || !secret) return fail("Layanan latihan belum dikonfigurasi.", 503);
    const db = createClient(url, secret, { auth: { persistSession: false, autoRefreshToken: false } });

    if (action === "catalog") {
      const { data, error } = await db.from("question_banks")
        .select("id,title,subject,description").eq("status", "published")
        .order("updated_at", { ascending: false }).limit(100);
      if (error) {
        console.error("Practice catalog query failed.", error);
        return fail("Bank soal belum dapat dimuat.", 500);
      }
      const banks = data || [];
      const counts = banks.length ? await db.from("questions").select("bank_id").in("bank_id", banks.map((bank) => bank.id)) : { data: [], error: null };
      if (counts.error) return fail("Jumlah soal belum dapat dimuat.", 500);
      const countMap = new Map<string, number>();
      for (const row of counts.data || []) countMap.set(row.bank_id, (countMap.get(row.bank_id) || 0) + 1);
      return json({ banks: banks.map((bank) => ({ ...bank, question_count: countMap.get(bank.id) || 0 })) });
    }

    if (!uuid(body.bank_id)) return fail("Bank soal tidak valid.");
    const bankId = clean(body.bank_id, 64);
    const { data: bank, error: bankError } = await db.from("question_banks")
      .select("id,title,subject,description,status").eq("id", bankId).eq("status", "published").maybeSingle();
    if (bankError) return fail("Bank soal belum dapat diperiksa.", 500);
    if (!bank) return fail("Bank soal tidak tersedia atau belum dipublikasikan.", 404);

    if (action === "question") {
      const { data, error } = await db.from("questions")
        .select("id,bank_id,prompt,options,difficulty,sort_order")
        .eq("bank_id", bankId).order("sort_order").order("created_at").limit(200);
      if (error) return fail("Soal belum dapat dimuat.", 500);
      const questions = (data || []).map((item) => ({
        id: item.id, prompt: item.prompt, difficulty: item.difficulty,
        options: Array.isArray(item.options) ? item.options.map((text: string, index: number) => ({
          id: String.fromCharCode(65 + index), text: String(text).replace(/^[A-H](?:[.)\s:-]+)?/i, "").trim() || String(text),
        })) : [],
      })).filter((item) => item.options.length >= 2 && item.options.length <= 8);
      return json({ bank: { id: bank.id, title: bank.title, subject: bank.subject, description: bank.description }, questions });
    }

    if (action === "check-answer") {
      if (!uuid(body.question_id)) return fail("Soal tidak valid.");
      const answer = clean(body.answer, 8).toUpperCase();
      if (!/^[A-H]$/.test(answer)) return fail("Pilih salah satu jawaban yang tersedia.");
      // Cloudflare ingress supplies CF-Connecting-IP for ordinary proxied requests. Never trust client-supplied X-Forwarded-For.
      const clientIp = clean(req.headers.get("cf-connecting-ip"), 100);
      if (!clientIp) return fail("Identitas permintaan tidak tersedia. Coba kembali.", 503);
      const questionId = clean(body.question_id, 64);
      const limits = await Promise.all([
        enforceLimit(db, clientIp, secret, bankId, questionId, "question", 15),
        enforceLimit(db, clientIp, secret, bankId, questionId, "bank", 80),
      ]);
      const denied = limits.find((result) => !result.allowed);
      if (denied) {
        return new Response(JSON.stringify({ error: "Terlalu banyak percobaan. Coba kembali setelah jeda." }), {
          status: 429,
          headers: { ...corsHeaders, "Content-Type": "application/json; charset=utf-8", "Cache-Control": "no-store", "Retry-After": String(denied.retryAfter) },
        });
      }
      const { data: question, error } = await db.from("questions")
        .select("id,options,correct_answer,explanation").eq("id", questionId).eq("bank_id", bankId).maybeSingle();
      if (error) return fail("Jawaban belum dapat diperiksa.", 500);
      if (!question || !Array.isArray(question.options)) return fail("Soal tidak ditemukan.", 404);
      const index = answer.charCodeAt(0) - 65;
      if (index < 0 || index >= question.options.length) return fail("Pilihan jawaban tidak tersedia.");
      const storedAnswer = clean(question.correct_answer, 1000).toUpperCase();
      const correctIndex = question.options.findIndex((option: string, optionIndex: number) => {
        const optionText = String(option).trim();
        const optionLabel = optionText.match(/^([A-H])(?:[.)\s:-]|$)/i)?.[1]?.toUpperCase();
        return storedAnswer === String.fromCharCode(65 + optionIndex) ||
          storedAnswer === optionLabel || storedAnswer === optionText.toUpperCase();
      });
      if (correctIndex < 0) return fail("Kunci jawaban soal belum valid.", 500);
      return json({ is_correct: index === correctIndex, explanation: clean(question.explanation, 30000) });
    }
    return fail("Aksi tidak dikenal.", 404);
  } catch (error) {
    if (error instanceof Error && error.message.startsWith("rate_limit_")) {
      return fail("Proteksi percobaan jawaban sedang tidak tersedia. Coba kembali.", 503);
    }
    console.error("Student practice request failed.", error);
    return fail("Permintaan latihan tidak dapat diproses.", 400);
  }
});
