---
title: Startup and Baseline Profiles
impact: HIGH
tags: android, startup, baseline-profile, macrobenchmark
---

# Startup and Baseline Profiles

## Quick Pattern

1. Measure cold start separately from warm start.
2. Use Macrobenchmark for startup timing when the repo has benchmark modules.
3. Generate or update Baseline Profiles for core launch and first-navigation paths.
4. Keep Application `onCreate` small: defer non-critical SDK initialization and move blocking I/O out of startup.
5. Avoid measuring debug builds as release performance truth.

## Commands

```bash
./gradlew :app:assembleRelease
./gradlew :benchmark:connectedBenchmarkAndroidTest
./gradlew :app:generateBaselineProfile
```

Use the exact module names from the repository.
