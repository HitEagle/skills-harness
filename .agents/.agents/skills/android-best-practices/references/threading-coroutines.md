---
title: Android Threading and Coroutines
impact: HIGH
tags: android, kotlin, coroutines, flow, threading
---

# Android Threading and Coroutines

## Quick Pattern

- UI state updates belong on the main thread; I/O and CPU work do not.
- Prefer structured concurrency with `viewModelScope`, `lifecycleScope`, and repository-owned scopes only when lifetime is explicit.
- Make suspend functions main-safe: callers should not need to guess the dispatcher for ordinary repository calls.
- Use `repeatOnLifecycle` for collecting Flows from UI.
- Avoid `GlobalScope`, blocking calls on main, and unbounded parallel work.
- Treat cancellation as normal; clean up in `finally` only when needed and avoid swallowing cancellation exceptions.

## Verification

Exercise success, failure, cancel, and navigation-away paths. Confirm no work keeps updating a destroyed or backgrounded UI owner.
