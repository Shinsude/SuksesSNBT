#!/usr/bin/env python3
"""Validate the native Kotlin Android application structure and identity."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ANDROID = ROOT / "android"
APP = ANDROID / "app"
ADMIN = ANDROID / "admin-app"
errors = []

build = (APP / "build.gradle").read_text(encoding="utf-8")
root_build = (ANDROID / "build.gradle").read_text(encoding="utf-8")
manifest = (APP / "src" / "main" / "AndroidManifest.xml").read_text(encoding="utf-8")
source = APP / "src" / "main" / "java" / "id" / "suksessnbt" / "app" / "MainActivity.kt"
repo_source = APP / "src" / "main" / "java" / "id" / "suksessnbt" / "app" / "SnbtRepository.kt"

if not re.search(r"applicationId\s+['\"]id\.suksessnbt\.app['\"]", build):
    errors.append("Native applicationId must remain id.suksessnbt.app")
if "org.jetbrains.kotlin.android" not in root_build or "org.jetbrains.kotlin.plugin.compose" not in root_build:
    errors.append("Kotlin Android and Compose compiler plugins must be configured")
if "android:name=\".MainActivity\"" not in manifest:
    errors.append("Launcher activity must be the native MainActivity")
if not source.is_file() or not repo_source.is_file():
    errors.append("Native Kotlin Activity and repository source files are required")
if "com.google.androidbrowserhelper" in build or "androidbrowserhelper" in build.lower():
    errors.append("Android Browser Helper/TWA dependency must not be present")
if "LauncherActivity" in manifest or "android.webkit.WebView" in manifest:
    errors.append("Manifest must not declare TWA or WebView launcher")
if "android.permission.MANAGE_EXTERNAL_STORAGE" not in manifest:
    errors.append("Manifest must declare MANAGE_EXTERNAL_STORAGE")
unnecessary_permissions = (
    "android.permission.CAMERA",
    "android.permission.RECORD_AUDIO",
    "android.permission.ACCESS_COARSE_LOCATION",
    "android.permission.ACCESS_FINE_LOCATION",
    "android.permission.ACCESS_BACKGROUND_LOCATION",
    "android.permission.READ_CONTACTS",
    "android.permission.WRITE_CONTACTS",
    "android.permission.READ_PHONE_STATE",
    "android.permission.CALL_PHONE",
    "android.permission.READ_CALL_LOG",
    "android.permission.READ_SMS",
    "android.permission.RECEIVE_SMS",
    "android.permission.SEND_SMS",
    "android.permission.BLUETOOTH_CONNECT",
    "android.permission.BLUETOOTH_SCAN",
    "android.permission.NFC",
    "android.permission.REQUEST_INSTALL_PACKAGES",
    "android.permission.SYSTEM_ALERT_WINDOW",
    "android.permission.ACCESS_NOTIFICATION_POLICY",
    "android.permission.SCHEDULE_EXACT_ALARM",
)
for permission in unnecessary_permissions:
    if permission in manifest:
        errors.append(f"Unnecessary Android permission declared: {permission}")
main_source = source.read_text(encoding="utf-8")
if "Environment.isExternalStorageManager()" not in main_source or "ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION" not in main_source:
    errors.append("Native app must check all-files access and provide the Android settings flow")
if "ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION" not in main_source or "allFilesAccessLauncher.launch(target)" not in main_source:
    errors.append("Native app must retain a general all-files settings fallback")
if "Pengaturan akses semua file tidak tersedia di perangkat ini." not in main_source:
    errors.append("Native app must handle unavailable settings activities without crashing")
if not (APP / "src" / "main" / "res" / "mipmap-hdpi" / "ic_launcher.png").is_file():
    errors.append("Native launcher icon is missing")

admin_build = (ADMIN / "build.gradle").read_text(encoding="utf-8") if (ADMIN / "build.gradle").is_file() else ""
admin_manifest_path = ADMIN / "src" / "main" / "AndroidManifest.xml"
admin_source_path = ADMIN / "src" / "main" / "java" / "id" / "suksessnbt" / "admin" / "AdminActivity.kt"
admin_repo_path = ADMIN / "src" / "main" / "java" / "id" / "suksessnbt" / "admin" / "AdminRepository.kt"
if not re.search(r"applicationId\s+['\"]id\.suksessnbt\.admin['\"]", admin_build):
    errors.append("Separate native Admin APK must use id.suksessnbt.admin")
if not admin_source_path.is_file() or not admin_repo_path.is_file() or not admin_manifest_path.is_file():
    errors.append("Separate native Admin Activity, repository and manifest are required")
if not (ADMIN / "src" / "main" / "res" / "drawable" / "ic_admin_launcher.xml").is_file():
    errors.append("Native Admin launcher icon resource is missing")
else:
    admin_manifest = admin_manifest_path.read_text(encoding="utf-8")
    admin_source = admin_source_path.read_text(encoding="utf-8")
    if 'android:name=".AdminActivity"' not in admin_manifest:
        errors.append("Admin APK launcher must be native AdminActivity")
    if "FLAG_SECURE" not in admin_source:
        errors.append("Admin APK must prevent screenshots of participant/admin data")
    if "admin-api" not in admin_repo_path.read_text(encoding="utf-8"):
        errors.append("Admin APK must use the canonical Supabase admin-api")
    if "android.webkit.WebView" in admin_source or "androidbrowserhelper" in admin_build.lower():
        errors.append("Admin APK must be native Kotlin, not WebView/TWA")
if ':admin-app' not in (ANDROID / "settings.gradle").read_text(encoding="utf-8"):
    errors.append("Android Gradle must include the separate admin-app module")

if errors:
    print("\n".join("ERROR: " + item for item in errors))
    raise SystemExit(1)
print("OK: Native Kotlin Activity, Compose plugins, application identity, and launcher resources are present.")
