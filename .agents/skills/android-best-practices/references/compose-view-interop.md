---
title: Compose and View Interop
impact: MEDIUM
tags: android, compose, view, interop, lifecycle
---

# Compose and View Interop

## Quick Pattern

- Choose one owner for state, lifecycle, scrolling, focus, and back handling before mixing Compose and Views.
- Use `AndroidView` / `ComposeView` only where interop is necessary; avoid wrapping whole screens without an ownership reason.
- Set a disposal strategy for `ComposeView` that matches the host lifecycle.
- Keep nested scrolling explicit across Compose/View boundaries.
- Do not duplicate accessibility labels or click handlers across host and child layers.

## Verification

Verify configuration change, navigation away/back, keyboard focus, accessibility traversal, and nested scroll behavior on device or emulator.
