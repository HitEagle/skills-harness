---
title: Gradle Build Performance
impact: MEDIUM
tags: android, gradle, build-performance
---

# Gradle Build Performance

## Quick Pattern

- Prefer Gradle configuration cache and build cache when compatible.
- Avoid eager task configuration; use lazy task APIs and version catalogs.
- Keep dependency versions centralized.
- Split modules by real ownership boundaries, not by every folder.
- Watch annotation processors and KSP/KAPT costs; prefer KSP where supported.

## Commands

```bash
./gradlew help --scan
./gradlew :app:assembleDebug --profile
```

Use build scans or profiles to identify the slowest configuration and execution phases before changing build logic.
