---
title: Android App Size and R8
impact: HIGH
tags: android, r8, app-size, apk, aab
---

# Android App Size and R8

## Quick Pattern

- Measure with APK Analyzer or bundletool before changing dependencies.
- Keep `minifyEnabled` and resource shrinking enabled for release builds when supported.
- Prefer dependency removal or feature modularization over broad keep rules.
- Audit large assets, duplicate densities, unused raw resources, and bundled ML/model files.
- Use ABI/resource splits only when they match the distribution strategy.

## Commands

```bash
./gradlew :app:assembleRelease
./gradlew :app:bundleRelease
```

Open the generated APK/AAB in Android Studio APK Analyzer and compare before/after size by package and resource group.
