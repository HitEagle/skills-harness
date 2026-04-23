---
title: Views to Compose
impact: HIGH
tags: android, compose, views, migration
---

# Views to Compose

## Quick Pattern

- Migrate one screen or component at a time.
- Keep state ownership outside the UI where possible, usually in a ViewModel.
- Use `ComposeView` inside legacy screens or `AndroidView` inside Compose only at deliberate boundaries.
- Set the correct composition disposal strategy for `ComposeView`.
- Keep navigation, permissions, activity results, and lifecycle collection explicit.
- Verify TalkBack labels, focus order, keyboard behavior, and configuration changes.

Do not rewrite shared design tokens locally. Map the existing visual system into Compose theme tokens.
