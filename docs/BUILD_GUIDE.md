# Build Guide

## Debug APK via GitHub Actions
See README.md. Artifact name: `eso-islamer-pothe-debug-apk`.

## Pinned versions (Phase 1)
Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Gradle 8.10.2, Compose BOM 2024.12.01, compileSdk/targetSdk 35, minSdk 24, JDK 17.
These are chosen as a known-compatible set. All versions are in `gradle/libs.versions.toml`.
Upgrading later is possible; change the catalog and re-run the build.

## Signed release APK (later)
1. Create a keystore: `keytool -genkeypair -v -keystore release.jks -alias eso -keyalg RSA -keysize 2048 -validity 10000`
2. Store it in GitHub Secrets (base64) with its passwords. Never commit the keystore.
3. Signing config and a release workflow will be added in Phase 8.

The current workflow produces an **unsigned** release APK, which cannot be installed until signed.
Use the debug APK for testing.

## Known issues
- Phase 1 was written without being compiled by the author's environment (no Android SDK/network there).
  The first GitHub Actions run is the first real build. Send any errors for fixing.
