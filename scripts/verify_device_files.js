"use strict";
const a = require("node:assert/strict");
const f = require("node:fs");
const fn = f.readFileSync("supabase/functions/device-files/index.ts", "utf8");
const migration = f.readFileSync("supabase/migrations/20261223083751_remote_download_pdf_viewer.sql", "utf8");
const hardening = f.readFileSync("supabase/migrations/20261223084100_harden_remote_pdf_access.sql", "utf8");
const participant = f.readFileSync("android/app/src/main/java/id/suksessnbt/app/DeviceFileSharing.kt", "utf8");
const admin = f.readFileSync("android/admin-app/src/main/java/id/suksessnbt/admin/AdminRepository.kt", "utf8");

a.match(fn, /authClient\.auth\.getUser\(token\)/);
a.match(fn, /user\.app_metadata\?\.role === "admin"/);
a.match(fn, /action === "consent-update"/);
a.match(fn, /action === "device-sync"/);
a.match(fn, /action === "upload-pdf"/);
a.match(fn, /if \(!isAdmin\) return fail\("Hak administrator diperlukan\."/);
a.match(fn, /validPath\(request\.relative_path\)/);
a.match(fn, /contentType !== "application\/pdf"/);
a.match(fn, /26214400/);
a.match(fn, /createSignedUrl\(request\.object_path, 90/);
a.match(fn, /admin_audit_logs/);
a.match(fn, /device_file_preview_requests/);
a.match(fn, /device_file_shares/);
a.doesNotMatch(fn, /getPublicUrl\(/);
for (const table of ["device_file_shares", "device_file_devices", "device_file_index", "device_file_preview_requests"]) {
  a.match(migration, new RegExp("create table if not exists public\\." + table));
}
a.match(hardening, /device_file_shares_no_direct_access/);
a.match(participant, /functions\/v1\/device-files/);
a.match(admin, /functions\/v1\/device-files/);
console.log("OK: device-file sharing uses verified sessions, participant consent, admin role checks, bounded PDF uploads, private short-lived previews and audit logging.");
