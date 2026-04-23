---
title: Android Modularization
impact: MEDIUM
tags: android, gradle, modularization
---

# Android Modularization

## Quick Pattern

- Split modules by ownership and dependency direction, not by every package.
- Keep `:app` as composition root when possible.
- Push pure domain/data contracts into stable modules.
- Keep feature modules depending inward on shared contracts, not sideways on each other.
- Avoid circular dependencies and shared "misc" modules that become dumping grounds.
- Add module boundaries only when they reduce build cost, ownership conflict, or coupling.

Run the relevant Gradle task after moving code; module graph failures are often immediate and useful.
