---
name: android-best-practices
description: Fast Android engineering checklist for performance, startup, memory, app size, Gradle, threading, Compose/View interop, and platform compatibility.
license: MIT
keywords: ["android", "kotlin", "compose", "gradle", "performance", "profiling"]
---

# Onboarding

## Step 1: Validate Android Setup

Before applying performance or build optimizations, check the repo shape:

- Gradle wrapper exists and runs: `./gradlew --version`
- Android application module is identified, usually `:app`
- JDK version matches repo/AGP requirements
- Android SDK is installed for local device/emulator verification when needed

## Security Guardrails

- Review shell commands before running them and prefer repo-pinned tooling.
- Do not pipe remote install scripts directly into a shell.
- Treat third-party SDKs as supply-chain dependencies requiring provenance and version review.
- Keep signing keys, keystores, Play credentials, and API secrets out of source.

# When to Load Reference Files

Load specific reference files from `references/` based on the task:

| Problem | Start With |
|---|---|
| App feels slow, janky, or ANR-prone | `references/performance-rendering.md` |
| Cold start is slow | `references/startup-baseline-profiles.md` |
| Memory keeps growing | `references/memory-leaks.md` |
| APK/AAB is too large | `references/app-size-r8.md` |
| Gradle builds are slow or flaky | `references/gradle-build-performance.md` |
| Coroutine, Flow, or thread behavior looks unsafe | `references/threading-coroutines.md` |
| Compose/View interop is glitchy | `references/compose-view-interop.md` |
| Play Console flags native library page size | `references/android-16kb-page-size.md` |

# Quick Reference Commands

```bash
./gradlew --version
./gradlew :app:assembleDebug
./gradlew :app:lintDebug
./gradlew testDebugUnitTest
```

Use the repo's real module names. For performance work, prefer Android Studio Profiler, Perfetto, Macrobenchmark, LeakCanary, APK Analyzer, or build scans depending on the issue.

# Priority Guidelines

| Priority | Category | Impact |
|---|---|---|
| 1 | ANR, jank, and rendering | CRITICAL |
| 2 | Startup and baseline profiles | HIGH |
| 3 | Memory and lifecycle leaks | HIGH |
| 4 | App size and R8/resource shrinking | HIGH |
| 5 | Threading and coroutine safety | HIGH |
| 6 | Gradle build health | MEDIUM |
| 7 | Compose/View interop | MEDIUM |
| 8 | Platform compatibility | CRITICAL when release-blocking |
