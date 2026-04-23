---
name: upgrading-android
description: Upgrades native Android apps by coordinating Android Gradle Plugin, Gradle wrapper, Kotlin, JDK, AndroidX, Compose BOM, compile/target SDK, manifest behavior, dependencies, and verification. Use when bumping Android platform/toolchain versions or resolving upgrade-related build/runtime breakage.
license: MIT
metadata:
  tags: android, upgrade, gradle, agp, kotlin, compose, target-sdk
---

# Upgrading Android

## Overview

Covers native Android upgrade workflow: Gradle wrapper, Android Gradle Plugin, Kotlin, Compose, AndroidX, compile/target SDK, Play policy, dependency compatibility, and post-upgrade verification.

## Typical Upgrade Sequence

1. **Route**: choose the upgrade scope via [android-upgrade-routing.md][android-upgrade-routing]
2. **Toolchain**: align Gradle wrapper, Android Gradle Plugin, Kotlin, and JDK via [agp-gradle-kotlin.md][agp-gradle-kotlin]
3. **SDK**: update compile/target SDK and behavior changes via [target-sdk-play-policy.md][target-sdk-play-policy]
4. **Dependencies**: update AndroidX, Compose BOM, Google/Firebase, and third-party libraries via [dependency-upgrades.md][dependency-upgrades]
5. **Verify**: run targeted build, lint, tests, and device checks via [upgrade-verification.md][upgrade-verification]

```bash
# Discover current versions
./gradlew --version
grep -R 'com.android.application\|com.android.library\|kotlin(' . -n --include='*.gradle' --include='*.gradle.kts'
grep -R "compileSdk\\|targetSdk\\|minSdk" . -n --include='*.gradle' --include='*.gradle.kts'

# Verify after upgrade, using the repo's real module names
./gradlew :app:assembleDebug
./gradlew :app:lintDebug
./gradlew testDebugUnitTest
```

## When to Apply

Reference these guidelines when:

- Moving Android Gradle Plugin, Gradle, Kotlin, Compose, or AndroidX to newer versions
- Raising `compileSdk` or `targetSdk`
- Responding to Play policy or SDK compatibility deadlines
- Resolving upgrade-related manifest, permission, R8, test, or dependency breakage

## Quick Reference

| File | Description |
|---|---|
| [android-upgrade-routing.md][android-upgrade-routing] | Router: classify upgrade scope and risk |
| [agp-gradle-kotlin.md][agp-gradle-kotlin] | Gradle wrapper, AGP, Kotlin, JDK, and Compose compiler alignment |
| [target-sdk-play-policy.md][target-sdk-play-policy] | target SDK behavior changes and Play policy checks |
| [dependency-upgrades.md][dependency-upgrades] | AndroidX, Compose BOM, Firebase/Google, and third-party compatibility |
| [upgrade-verification.md][upgrade-verification] | Manual and automated post-upgrade checks |

## Problem -> Skill Mapping

| Problem | Start With |
|---|---|
| Need to plan an Android upgrade | [android-upgrade-routing.md][android-upgrade-routing] |
| Gradle/AGP/Kotlin versions conflict | [agp-gradle-kotlin.md][agp-gradle-kotlin] |
| Need to raise target SDK | [target-sdk-play-policy.md][target-sdk-play-policy] |
| Dependencies break after upgrade | [dependency-upgrades.md][dependency-upgrades] |
| Need post-upgrade validation | [upgrade-verification.md][upgrade-verification] |

[android-upgrade-routing]: references/android-upgrade-routing.md
[agp-gradle-kotlin]: references/agp-gradle-kotlin.md
[target-sdk-play-policy]: references/target-sdk-play-policy.md
[dependency-upgrades]: references/dependency-upgrades.md
[upgrade-verification]: references/upgrade-verification.md
