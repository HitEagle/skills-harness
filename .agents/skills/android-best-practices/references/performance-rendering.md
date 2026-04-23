---
title: Android Performance and Rendering
impact: CRITICAL
tags: android, performance, rendering, compose, recycler-view, anr
---

# Android Performance and Rendering

## Quick Pattern

- Measure before editing with Android Studio Profiler, Perfetto, `adb shell dumpsys gfxinfo`, or Macrobenchmark.
- For Compose, inspect unnecessary recomposition, unstable parameters, expensive work during composition, and over-broad state reads.
- For Views, inspect overdraw, deep hierarchies, adapter churn, and main-thread work in bind/layout/draw.
- For lists, prefer `LazyColumn` / `RecyclerView` with stable keys, incremental loading, and lightweight item content.
- Treat ANRs as release blockers: collect traces, identify main-thread blocking, and move I/O or CPU work off the main thread.

## Verification

Re-run the same profiler or benchmark after the change. Keep screenshots or metric notes for before/after frame timing when the change is performance-motivated.
