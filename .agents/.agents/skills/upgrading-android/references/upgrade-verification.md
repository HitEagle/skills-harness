---
title: Android Upgrade Verification
impact: CRITICAL
tags: android, upgrade, verification, testing
---

# Android Upgrade Verification

## Checklist

- Build debug and release variants that matter for the task.
- Run Android lint and unit tests.
- Run instrumented or Compose UI tests when touched areas have coverage.
- Launch the app cold and verify first screen, navigation, login/auth return, and one data-backed flow.
- Verify permission prompts and background behavior on the new target SDK.
- Check R8/minified release build if dependencies or keep rules changed.
- Check app size and native-library compatibility when release artifacts changed.

## Commands

```bash
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
./gradlew :app:lintDebug
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

Run only feasible tasks locally, and state any tasks that could not be run.
