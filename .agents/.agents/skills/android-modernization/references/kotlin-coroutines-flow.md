---
title: Kotlin Coroutines and Flow Migration
impact: HIGH
tags: android, kotlin, coroutines, flow, rxjava, callbacks
---

# Kotlin Coroutines and Flow Migration

## Quick Pattern

- Convert one boundary at a time: callback -> suspend, stream -> Flow, or Rx -> Flow.
- Keep suspend functions main-safe.
- Use `viewModelScope` and `repeatOnLifecycle` for UI collection.
- Preserve cancellation and error semantics from the old API.
- Do not wrap blocking I/O in `runBlocking` on Android.
- Keep dispatcher decisions near the work, not scattered through every caller.

Verify success, failure, cancellation, and lifecycle stop/start behavior.
