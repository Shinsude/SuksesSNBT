#!/usr/bin/env python3
"""Validate the native Kotlin Android application structure and identity."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ANDROID = ROOT / "android"
APP = ANDROID / "app"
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
main_source = source.read_text(encoding="utf-8")
if "Environment.isExternalStorageManager()" not in main_source or "ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION" not in main_source:

if "ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION" not in main_source or "allFilesAccessLauncher.launch(target)" not in main_source:
    errors.append("Native app must retain a general all-files settings fallback")
if "Pengaturan akses semua file tidak tersedia di perangkat ini." not in main_source:
    errors.append("Native app must handle unavailable settings activities without crashing")
    errors.append("Native app must check all-files access and provide the Android settings flow")
if not (APP / "src" / "main" / "res" / "mipmap-hdpi" / "ic_launcher.png").is_file():
    errors.append("Native launcher icon is missing")

if errors:
    print("\n".join("ERROR: " + item for item in errors))
    raise SystemExit(1)
print("OK: Native Kotlin Activity, Compose plugins, application identity, and launcher resources are present.")
