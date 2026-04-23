---
title: AGP, Gradle, Kotlin, and JDK Alignment
impact: HIGH
tags: android, gradle, agp, kotlin, jdk
---

# AGP, Gradle, Kotlin, and JDK Alignment

## Quick Pattern

- Check the Android Gradle Plugin compatibility table before bumping Gradle or JDK.
- Upgrade Gradle wrapper and AGP as a compatible pair.
- Align Kotlin and Compose compiler/plugin versions with the chosen AGP and Compose BOM.
- Update wrapper files deliberately: `gradle-wrapper.properties` and the wrapper jar when needed.
- Keep version declarations centralized in version catalogs or shared build logic.

## Verification

```bash
./gradlew --version
./gradlew :app:assembleDebug
./gradlew :app:lintDebug
```

Use the repo's real module names.
