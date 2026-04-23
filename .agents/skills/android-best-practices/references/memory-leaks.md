---
title: Android Memory Leaks
impact: HIGH
tags: android, memory, leakcanary, lifecycle
---

# Android Memory Leaks

## Quick Pattern

- Use LeakCanary or Android Studio Memory Profiler to prove the leak before refactoring.
- Check Activity, Fragment, View, and Composable lifecycle ownership.
- Do not hold Activity contexts in singletons, repositories, static objects, or long-lived coroutines.
- Cancel work with `viewModelScope`, `lifecycleScope`, `repeatOnLifecycle`, or structured coroutine ownership.
- Unregister listeners, callbacks, broadcast receivers, observers, and adapters at the matching lifecycle boundary.
- In Compose, avoid retaining stale lambdas or state holders across a disposed screen; use `DisposableEffect` for cleanup.

## Verification

Reproduce navigation away/back or configuration change after the fix and confirm the previous screen instance can be collected.
