# Android release signing

The native Android release workflow builds and publishes signed APKs for both the participant and Admin applications when a semantic version tag such as `v1.2.0` is pushed, or when manually dispatched with an existing tag.

## Required GitHub Actions secrets

Configure these repository secrets under **Settings → Secrets and variables → Actions**:

- `ANDROID_KEYSTORE_BASE64`: base64-encoded release keystore file.
- `ANDROID_KEYSTORE_PASSWORD`: keystore password.
- `ANDROID_KEY_ALIAS`: key alias.
- `ANDROID_KEY_PASSWORD`: key password.

Create and retain the keystore securely outside the repository. Back it up in a secure password manager or offline vault. Never commit the keystore or place passwords in source code, workflow inputs, issue comments, or chat.

Example local encoding (run on a trusted machine; do not paste the output into chat):

```sh
base64 -w 0 release.keystore
```

On macOS, use `base64 < release.keystore | tr -d '\\n'`.

## Versioning and publishing

The release tag must match the Android `versionName` in both Gradle modules. The current candidate is versionName `1.2.0` / versionCode `3`; a tag `v1.2.0` is valid only while both modules retain that version. Increment versionCode for every app update before creating the next release.

Push the tag only after the version, signing secrets, physical-device QA and owner release approval are ready:

```sh
git tag v1.2.0
git push origin v1.2.0
```

The workflow refuses to publish if any signing secret is missing, verifies both application IDs, versions and APK signatures, then attaches the APKs and SHA-256 files to the GitHub Release. The in-app participant updater only recognizes stable participant release assets and ignores the Admin APK.

The debug APK uses a different application ID and debug key. It is not an in-place update for the production application. Do not replace public website APKs with fresh debug artifacts: CI runners generate debug signing identities that are not a stable release identity.
