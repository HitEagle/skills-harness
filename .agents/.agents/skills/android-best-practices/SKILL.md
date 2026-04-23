---
name: android-best-practices
description: Provides native Android engineering guidance for performance, startup, memory, app size, Gradle build health, threading, Compose/View UI, and platform compatibility. Use when diagnosing Android jank, ANRs, slow cold start, leaks, APK/AAB size, dependency risk, or device-specific behavior.
license: MIT
metadata:
  tags: android, kotlin, compose, performance, optimization, gradle, profiling
---

# Android Best Practices

## Overview

Performance and reliability guide for native Android applications, covering Compose/View rendering, startup, memory, threading, Gradle/build performance, app size, and platform compatibility.

## When to Apply

Reference these guidelines when:

- Debugging slow or janky Android UI, dropped frames, ANRs, or touch latency
- Investigating memory leaks or lifecycle retention
- Optimizing cold start, first meaningful render, or baseline profiles
- Reducing APK/AAB size
- Reviewing coroutine/threading behavior
- Writing Compose/View UI that must remain stable across devices
- Updating Android platform requirements such as target SDK or 16 KB page-size support

## Security Notes

- Treat shell commands in references as local developer operations. Review them before running.
- Pin dependencies and Gradle plugins through the repo's normal review process.
- Avoid remote build scripts that pipe directly into a shell.
- Treat signing configs, keystores, API keys, and Play credentials as secrets; keep them out of source.

## Priority-Ordered Guidelines

| Priority | Category | Impact | Start With |
|---|---|---|---|
| 1 | Jank, ANR, and rendering | CRITICAL | [performance-rendering.md][performance-rendering] |
| 2 | Startup and baseline profiles | HIGH | [startup-baseline-profiles.md][startup-baseline-profiles] |
| 3 | Memory and lifecycle leaks | HIGH | [memory-leaks.md][memory-leaks] |
| 4 | App size and shrinking | HIGH | [app-size-r8.md][app-size-r8] |
| 5 | Threading and coroutines | HIGH | [threading-coroutines.md][threading-coroutines] |
| 6 | Gradle build health | MEDIUM | [gradle-build-performance.md][gradle-build-performance] |
| 7 | Compose/View interop | MEDIUM | [compose-view-interop.md][compose-view-interop] |
| 8 | Platform compatibility | CRITICAL when release-blocking | [android-16kb-page-size.md][android-16kb-page-size] |

## Quick Workflow

Use this cycle for any performance or platform issue: **Measure -> Change -> Re-measure -> Validate**.

1. Capture a baseline with Android Studio Profiler, Perfetto, Macrobenchmark, APK Analyzer, LeakCanary, or the relevant Gradle task.
2. Apply one targeted fix from the matching reference.
3. Re-run the same measurement.
4. Keep the change only if it improves the target metric or fixes a verified release blocker.

## Problem -> Skill Mapping

| Problem | Start With |
|---|---|
| App feels slow, janky, or ANR-prone | [performance-rendering.md][performance-rendering] |
| Cold start is slow | [startup-baseline-profiles.md][startup-baseline-profiles] |
| Memory keeps growing | [memory-leaks.md][memory-leaks] |
| APK/AAB is too large | [app-size-r8.md][app-size-r8] |
| Gradle builds are slow or flaky | [gradle-build-performance.md][gradle-build-performance] |
| Coroutine, Flow, or thread behavior looks unsafe | [threading-coroutines.md][threading-coroutines] |
| Compose and View interop is glitchy | [compose-view-interop.md][compose-view-interop] |
| Play Console flags native library page size | [android-16kb-page-size.md][android-16kb-page-size] |

## References

| File | Description |
|---|---|
| [performance-rendering.md][performance-rendering] | Frame timing, Compose recomposition, RecyclerView/LazyColumn, ANR triage |
| [startup-baseline-profiles.md][startup-baseline-profiles] | Cold-start measurement and Baseline Profile workflow |
| [memory-leaks.md][memory-leaks] | LeakCanary, lifecycle, context, coroutine, and listener cleanup |
| [app-size-r8.md][app-size-r8] | R8/resource shrinking, assets, ABI splits, APK Analyzer |
| [gradle-build-performance.md][gradle-build-performance] | Configuration cache, build scans, module boundaries, dependency hygiene |
| [threading-coroutines.md][threading-coroutines] | Dispatchers, structured concurrency, cancellation, main-safety |
| [compose-view-interop.md][compose-view-interop] | Compose/View ownership, state, lifecycle, nested scroll interop |
| [android-16kb-page-size.md][android-16kb-page-size] | Native library alignment and Google Play compatibility |

[performance-rendering]: references/performance-rendering.md
[startup-baseline-profiles]: references/startup-baseline-profiles.md
[memory-leaks]: references/memory-leaks.md
[app-size-r8]: references/app-size-r8.md
[gradle-build-performance]: references/gradle-build-performance.md
[threading-coroutines]: references/threading-coroutines.md
[compose-view-interop]: references/compose-view-interop.md
[android-16kb-page-size]: references/android-16kb-page-size.md
