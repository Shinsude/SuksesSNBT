import { createClient } from "npm:@supabase/supabase-js@2.95.0";

const cors = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, apikey, x-client-info, content-type, x-snbt-action, x-snbt-request-id",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};
const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), {
  status, headers: { ...cors, "Content-Type": "application/json; charset=utf-8", "Cache-Control": "no-store" },
});
const fail = (message: string, status = 400) => json({ error: message }, status);
const clean = (v: unknown, max = 500) => String(v ?? "").trim().slice(0, max);
const validUuid = (v: string) => /^[0-9a-f]{8}-[0-9a-f]{4}-[1-8][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i.test(v);
const validPath = (v: string) => /^Download\/(?!.*(?:^|\/)\.\.?\/)[^\\\u0000-\u001f]{1,400}\.pdf$/i.test(v) && !v.split("/").some(p => p === "." || p === "..");

Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: cors });
  if (req.method !== "POST") return fail("Method tidak diizinkan.", 405);
  try {
    const authorization = req.headers.get("Authorization") || "";
    const token = authorization.startsWith("Bearer ") ? authorization.slice(7) : "";
    if (!token) return fail("Sesi login diperlukan.", 401);

    const url = Deno.env.get("SUPABASE_URL");
    const publishable = JSON.parse(Deno.env.get("SUPABASE_PUBLISHABLE_KEYS") || "{}").default || Deno.env.get("SUPABASE_ANON_KEY");
    const secret = JSON.parse(Deno.env.get("SUPABASE_SECRET_KEYS") || "{}").default || Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
    if (!url || !publishable || !secret) return fail("Konfigurasi layanan belum lengkap.", 503);

    const authClient = createClient(url, publishable, { auth: { persistSession: false, autoRefreshToken: false } });
    const { data: authData, error: authError } = await authClient.auth.getUser(token);
    const user = authData?.user;
    if (authError || !user) return fail("Sesi tidak valid. Silakan masuk kembali.", 401);
    const db = createClient(url, secret, { auth: { persistSession: false, autoRefreshToken: false } });
    const binaryUpload = req.headers.get("x-snbt-action") === "upload-pdf";
    const body = binaryUpload ? {} : await req.json().catch(() => ({}));
    const action = binaryUpload ? "upload-pdf" : clean(body.action, 50);
    const isAdmin = user.app_metadata?.role === "admin" || user.app_metadata?.admin === true;
    // Expired preview objects are purged opportunistically; private storage is never public.
    const { data: expired } = await db.from("device_file_preview_requests")
      .select("id,object_path").lt("expires_at", new Date().toISOString())
      .in("status", ["pending", "uploading", "ready"]).limit(200);
    if (expired?.length) {
      const paths = expired.map((x: { object_path: string | null }) => x.object_path).filter(Boolean) as string[];
      if (paths.length) await db.storage.from("snbt-device-files").remove(paths);
      await db.from("device_file_preview_requests").update({ status: "expired" })
        .in("id", expired.map((x: { id: string }) => x.id));
    }
    const audit = async (verb: string, target: string, details: unknown = {}) => {
      const { error } = await db.from("admin_audit_logs").insert({
        actor_id: user.id, action: verb, resource_type: "device_file", resource_id: target,
        before_data: null, after_data: details,
      });
      if (error) throw new Error("audit_write_failed");
    };
    const getShare = async (userId: string) => {
      const { data, error } = await db.from("device_file_shares").select("*").eq("user_id", userId).maybeSingle();
      if (error) throw new Error("share_lookup_failed");
      return data;
    };

    // Participant controls: only the authenticated owner may grant or revoke Download access.
    if (action === "consent-update") {
      if (isAdmin) return fail("Gunakan akun peserta untuk mengatur persetujuan.", 403);
      const enabled = body.enabled === true;
      const folders = enabled ? ["Download"] : [];
      const { error } = await db.from("device_file_shares").upsert({
        user_id: user.id, enabled, folders, consent_version: "download-pdf-v1",
        consent_at: enabled ? new Date().toISOString() : null,
        revoked_at: enabled ? null : new Date().toISOString(), updated_at: new Date().toISOString(),
      });
      if (error) return fail("Pengaturan berbagi file gagal disimpan.", 500);
      if (!enabled) {
        const { data: oldRequests } = await db.from("device_file_preview_requests")
          .select("id,object_path").eq("user_id", user.id).not("object_path", "is", null)
          .in("status", ["uploading", "ready"]).limit(200);
        const paths = (oldRequests || []).map((x: { object_path: string }) => x.object_path).filter(Boolean);
        if (paths.length) await db.storage.from("snbt-device-files").remove(paths);
        await db.from("device_file_preview_requests").update({ status: "cancelled" })
          .eq("user_id", user.id).in("status", ["pending", "uploading", "ready"]);
        await db.from("device_file_index").delete().eq("user_id", user.id);
      }
      return json({ success: true, enabled, folders });
    }

    if (action === "device-sync") {
      if (isAdmin) return fail("Aksi ini hanya untuk aplikasi peserta.", 403);
      const share = await getShare(user.id);
      if (!share?.enabled || !share.folders?.includes("Download")) return fail("Peserta belum mengaktifkan berbagi folder Download.", 403);
      const deviceId = clean(body.device_id, 80);
      const files = Array.isArray(body.files) ? body.files : [];
      if (!deviceId || deviceId.length < 8 || files.length > 500) return fail("Data perangkat atau daftar file tidak valid.");
      const device = {
        user_id: user.id, device_id: deviceId,
        device_label: clean(body.device_label, 100) || "Android",
        app_version: clean(body.app_version, 40),
        total_bytes: Math.max(0, Math.min(Number(body.total_bytes) || 0, 1099511627776)),
        free_bytes: Math.max(0, Math.min(Number(body.free_bytes) || 0, 1099511627776)),
        last_seen_at: new Date().toISOString(),
      };
      const { error: deviceError } = await db.from("device_file_devices").upsert(device);
      if (deviceError) return fail("Informasi perangkat gagal disinkronkan.", 500);
      const safeFiles = files.map((f: Record<string, unknown>) => ({
        user_id: user.id, device_id: deviceId,
        relative_path: clean(f.relative_path, 400),
        display_name: clean(f.display_name, 255),
        mime_type: "application/pdf",
        size_bytes: Number(f.size_bytes),
        modified_at: f.modified_at ? new Date(String(f.modified_at)).toISOString() : null,
        indexed_at: new Date().toISOString(),
      })).filter((f: Record<string, unknown>) =>
        validPath(String(f.relative_path)) &&
        String(f.display_name).toLowerCase().endsWith(".pdf") &&
        Number.isSafeInteger(f.size_bytes) && Number(f.size_bytes) >= 0 && Number(f.size_bytes) <= 26214400
      );
      const { error: clearError } = await db.from("device_file_index").delete()
        .eq("user_id", user.id).eq("device_id", deviceId);
      if (clearError) return fail("Indeks file lama gagal diperbarui.", 500);
      if (safeFiles.length) {
        const { error } = await db.from("device_file_index").upsert(safeFiles, { onConflict: "user_id,device_id,relative_path" });
        if (error) return fail("Daftar PDF gagal disinkronkan.", 500);
      }
      return json({ success: true, indexed: safeFiles.length, device_seen_at: device.last_seen_at });
    }

    if (action === "pending-requests") {
      if (isAdmin) return fail("Aksi ini hanya untuk aplikasi peserta.", 403);
      const share = await getShare(user.id);
      if (!share?.enabled) return json({ requests: [] });
      const { data, error } = await db.from("device_file_preview_requests")
        .select("id,relative_path,created_at,expires_at")
        .eq("user_id", user.id).eq("status", "pending").gt("expires_at", new Date().toISOString())
        .order("created_at", { ascending: true }).limit(10);
      if (error) return fail("Permintaan preview gagal diperiksa.", 500);
      return json({ requests: data || [] });
    }

    if (action === "upload-pdf") {
      if (isAdmin) return fail("Aksi ini hanya untuk aplikasi peserta.", 403);
      const requestId = clean(req.headers.get("x-snbt-request-id"), 50);
      if (!validUuid(requestId)) return fail("ID permintaan tidak valid.");
      const share = await getShare(user.id);
      if (!share?.enabled || !share.folders?.includes("Download")) return fail("Persetujuan berbagi sudah tidak aktif.", 403);
      const { data: request, error } = await db.from("device_file_preview_requests").select("*")
        .eq("id", requestId).eq("user_id", user.id).eq("status", "pending")
        .gt("expires_at", new Date().toISOString()).maybeSingle();
      if (error || !request || !validPath(request.relative_path)) return fail("Permintaan tidak ditemukan, dibatalkan, atau kedaluwarsa.", 404);
      const { data: indexed, error: indexError } = await db.from("device_file_index").select("size_bytes")
        .eq("user_id", user.id).eq("relative_path", request.relative_path).limit(1).maybeSingle();
      if (indexError || !indexed || Number(indexed.size_bytes) > 26214400) return fail("File tidak tersedia atau melewati batas 25 MB.", 404);
      const declaredLength = Number(req.headers.get("content-length") || 0);
      const contentType = (req.headers.get("content-type") || "").split(";")[0].trim().toLowerCase();
      if (contentType !== "application/pdf" || !Number.isSafeInteger(declaredLength) ||
          declaredLength < 5 || declaredLength > 26214400) return fail("Tipe atau ukuran PDF tidak diizinkan.", 413);
      const bytes = new Uint8Array(await req.arrayBuffer());
      if (bytes.byteLength !== declaredLength || bytes.byteLength !== Number(indexed.size_bytes)) {
        return fail("Ukuran PDF berubah atau melewati batas yang diizinkan.", 413);
      }
      const signature = new TextDecoder().decode(bytes.slice(0, 5));
      if (signature !== "%PDF-") return fail("Berkas bukan PDF yang valid.", 415);
      const objectPath = user.id + "/" + requestId + ".pdf";
      const { error: uploadError } = await db.storage.from("snbt-device-files")
        .upload(objectPath, bytes, { contentType: "application/pdf", upsert: true });
      if (uploadError) return fail("PDF gagal disimpan untuk pratinjau.", 500);
      const { data: completed, error: updateError } = await db.from("device_file_preview_requests")
        .update({ status: "ready", object_path: objectPath, uploaded_at: new Date().toISOString() })
        .eq("id", requestId).eq("user_id", user.id).eq("status", "pending")
        .select("id").maybeSingle();
      if (updateError || !completed) {
        await db.storage.from("snbt-device-files").remove([objectPath]);
        return fail("Permintaan dibatalkan atau persetujuan sudah dicabut.", 409);
      }
      return json({ success: true });
    }

    // All remaining actions are admin-only. Role is taken from trusted app_metadata, never user_metadata.
    if (!isAdmin) return fail("Hak administrator diperlukan.", 403);

    if (action === "admin-list-participants") {
      const { data: shares, error } = await db.from("device_file_shares")
        .select("user_id,enabled,folders,consent_at,updated_at").eq("enabled", true).order("updated_at", { ascending: false }).limit(500);
      if (error) return fail("Daftar peserta gagal dimuat.", 500);
      const ids = (shares || []).map(x => x.user_id);
      const [profiles, devices] = await Promise.all([
        ids.length ? db.from("profiles").select("id,display_name").in("id", ids) : Promise.resolve({ data: [], error: null }),
        ids.length ? db.from("device_file_devices").select("user_id,device_label,app_version,total_bytes,free_bytes,last_seen_at").in("user_id", ids) : Promise.resolve({ data: [], error: null }),
      ]);
      if (profiles.error || devices.error) return fail("Informasi peserta gagal dimuat.", 500);
      const names = new Map((profiles.data || []).map(x => [x.id, x.display_name]));
      const deviceMap = new Map((devices.data || []).map(x => [x.user_id, x]));
      try { await audit("device_file_participants_listed", "all", { count: (shares || []).length }); }
      catch { return fail("Daftar peserta tidak dapat ditampilkan karena audit gagal disimpan.", 500); }
      return json({ participants: (shares || []).map(x => ({
        user_id: x.user_id, display_name: names.get(x.user_id) || "Peserta",
        folders: x.folders, consent_at: x.consent_at,
        device: deviceMap.get(x.user_id) || null,
      })) });
    }

    if (action === "admin-list-pdfs") {
      const targetId = clean(body.user_id, 50);
      if (!validUuid(targetId)) return fail("ID peserta tidak valid.");
      const share = await getShare(targetId);
      if (!share?.enabled || !share.folders?.includes("Download")) return fail("Peserta tidak sedang membagikan folder Download.", 403);
      const { data, error } = await db.from("device_file_index").select("id,relative_path,display_name,size_bytes,modified_at,indexed_at")
        .eq("user_id", targetId).order("relative_path", { ascending: true }).limit(500);
      if (error) return fail("Daftar PDF gagal dimuat.", 500);
      try { await audit("device_file_pdf_listed", targetId, { count: (data || []).length }); }
      catch { return fail("Daftar PDF tidak dapat ditampilkan karena audit gagal disimpan.", 500); }
      return json({ files: data || [] });
    }

    if (action === "admin-request-preview") {
      const targetId = clean(body.user_id, 50);
      const path = clean(body.relative_path, 400);
      if (!validUuid(targetId) || !validPath(path)) return fail("Peserta atau lokasi PDF tidak valid.");
      const share = await getShare(targetId);
      if (!share?.enabled || !share.folders?.includes("Download")) return fail("Persetujuan peserta tidak aktif.", 403);
      const { data: indexed, error: indexError } = await db.from("device_file_index").select("id,size_bytes")
        .eq("user_id", targetId).eq("relative_path", path).limit(1).maybeSingle();
      if (indexError || !indexed) return fail("PDF tidak ditemukan dalam daftar file peserta.", 404);
      const { count: activeRequests, error: countError } = await db.from("device_file_preview_requests")
        .select("id", { count: "exact", head: true }).eq("user_id", targetId)
        .in("status", ["pending", "uploading"]).gt("expires_at", new Date().toISOString());
      if (countError || (activeRequests || 0) >= 10) return fail("Peserta sudah memiliki terlalu banyak permintaan PDF aktif. Coba lagi setelah permintaan sebelumnya selesai.", 429);
      const { data: request, error } = await db.from("device_file_preview_requests").insert({
        user_id: targetId, requested_by: user.id, relative_path: path,
        status: "pending", expires_at: new Date(Date.now() + 30 * 60 * 1000).toISOString(),
      }).select("id,status,created_at,expires_at").single();
      if (error || !request) return fail("Permintaan preview gagal dibuat.", 500);
      try { await audit("pdf_preview_requested", targetId, { request_id: request.id, relative_path: path }); }
      catch { await db.from("device_file_preview_requests").delete().eq("id", request.id); return fail("Permintaan dibatalkan karena audit gagal disimpan.", 500); }
      return json({ request });
    }

    if (action === "admin-request-status") {
      const requestId = clean(body.request_id, 50);
      if (!validUuid(requestId)) return fail("ID permintaan tidak valid.");
      const { data, error } = await db.from("device_file_preview_requests")
        .select("id,user_id,relative_path,status,created_at,uploaded_at,expires_at")
        .eq("id", requestId).eq("requested_by", user.id).maybeSingle();
      if (error || !data) return fail("Status permintaan tidak ditemukan.", 404);
      return json({ request: data });
    }

    if (action === "admin-preview-url") {
      const requestId = clean(body.request_id, 50);
      if (!validUuid(requestId)) return fail("ID permintaan tidak valid.");
      const { data: request, error } = await db.from("device_file_preview_requests").select("*")
        .eq("id", requestId).eq("requested_by", user.id).eq("status", "ready")
        .gt("expires_at", new Date().toISOString()).maybeSingle();
      if (error || !request?.object_path) return fail("PDF belum siap atau tautan sudah kedaluwarsa.", 409);
      const share = await getShare(request.user_id);
      if (!share?.enabled || !share.folders?.includes("Download")) return fail("Peserta telah mencabut persetujuan berbagi.", 403);
      const { data: signed, error: signError } = await db.storage.from("snbt-device-files").createSignedUrl(request.object_path, 90, { download: false });
      if (signError || !signed?.signedUrl) return fail("Pratinjau PDF gagal disiapkan.", 500);
      try { await audit("pdf_preview_opened", request.user_id, { request_id: request.id, relative_path: request.relative_path }); }
      catch { return fail("Pratinjau dibatalkan karena audit gagal disimpan.", 500); }
      return json({ signed_url: signed.signedUrl, expires_in: 90, display_name: request.relative_path.split("/").pop() });
    }

    return fail("Aksi tidak dikenal.", 400);
  } catch (error) {
    console.error("device-files error", error);
    return fail("Layanan berbagi PDF mengalami gangguan.", 500);
  }
});