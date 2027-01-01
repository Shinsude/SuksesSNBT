# Android release signing

The native Android release workflow builds and publishes a signed APK when a semantic version tag such as `v1.1.0` is pushed, or when manually dispatched with an existing tag.

## Required GitHub Actions secrets

Configure these repository secrets under **Settings → Secrets and variables → Actions**:

- `ANDROID_KEYSTORE_BASE64`: base64-encoded upload/release keystore file.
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

The release tag must match the Android `versionName` in `android/app/build.gradle`. For example, tag `v1.1.0` requires `versionName '1.1.0'`. Increment `versionCode` for every app update before creating the next release.

Push the tag after the version and signing secrets are ready:

```sh
git tag v1.1.0
git push origin v1.1.0
```

The workflow refuses to publish if any signing secret is missing, verifies the application ID, version and APK signature, then attaches the APK and SHA-256 file to the GitHub Release. The in-app update checker only offers stable releases that contain an APK asset.

The debug APK uses a different application ID and debug key. It is not an in-place update for the production application.
