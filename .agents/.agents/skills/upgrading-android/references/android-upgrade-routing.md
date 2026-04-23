---
title: Android Upgrade Routing
impact: HIGH
tags: android, upgrade, routing
---

# Android Upgrade Routing

## Quick Pattern

Classify the upgrade before editing:

- Toolchain-only: Gradle wrapper, AGP, Kotlin, JDK
- Platform SDK: compile SDK, target SDK, permissions, manifest behavior
- UI toolkit: Compose BOM, Material, compiler/plugin alignment
- Dependency/security: AndroidX, Google/Firebase, third-party libraries
- Release policy: Play deadline, native page size, privacy, SDK index

Upgrade the smallest coherent set. Do not combine target SDK behavior changes with large architecture refactors unless the user explicitly asks.
