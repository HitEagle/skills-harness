---
title: Android Dependency Upgrades
impact: HIGH
tags: android, dependencies, androidx, compose, firebase
---

# Android Dependency Upgrades

## Quick Pattern

- Update dependencies through version catalogs or centralized Gradle constants.
- Prefer BOM-managed families where appropriate: Compose, Firebase, OkHttp if the repo uses them.
- Review release notes for AndroidX, Compose, Material, Google Play services, Firebase, image, database, and networking libraries.
- Avoid broad R8 keep rules as a first response to dependency breakage.
- Remove abandoned dependencies when a maintained replacement is needed; do not stack compatibility shims indefinitely.

## Verification

Run build, lint, tests, and the affected runtime flow. For UI libraries, inspect at least one representative screen on device/emulator.
