---
title: Android 16 KB Page-Size Compatibility
impact: CRITICAL
tags: android, google-play, native-libraries, page-size
---

# Android 16 KB Page-Size Compatibility

## Quick Pattern

- Treat Google Play 16 KB native library alignment warnings as release blockers.
- Identify all bundled `.so` files from app and third-party SDKs.
- Prefer upgrading dependencies to versions that publish compatible native libraries.
- Avoid repackaging native libraries manually unless the vendor guidance explicitly supports it.

## Commands

```bash
./gradlew :app:assembleRelease
find app/build -name '*.so' -print
```

Use Android Studio APK Analyzer, Play Console pre-launch checks, or vendor tooling to confirm compatibility after dependency updates.
