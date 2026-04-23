---
name: android-modernization
description: Provides an incremental modernization strategy for existing Android apps, including Java-to-Kotlin migration, XML/View-to-Compose adoption, modularization, coroutines/Flow, dependency injection, feature flags, and staged rollout. Use when planning or executing brownfield Android refactors without rewriting the whole app.
license: MIT
metadata:
  tags: android, modernization, brownfield, kotlin, compose, modularization, migration
---

# Android Modernization

## Overview

Prescriptive workflow for modernizing an existing Android codebase incrementally. Use this for brownfield Android work where safety, staged rollout, and compatibility with existing screens matter more than a clean-room rewrite.

## Modernization Strategy

1. Assess the current app shape: language mix, UI toolkit, architecture, Gradle modules, DI, persistence, network stack, and release constraints.
2. Choose one modernization axis for the task: Kotlin, Compose, modularization, coroutines/Flow, DI, navigation, testing, or release rollout.
3. Add an adapter or bridge at the boundary instead of rewriting unrelated surfaces.
4. Migrate one feature/screen/module behind a testable boundary.
5. Verify behavior, performance, accessibility, and rollback path.
6. Repeat by feature, not by sweeping cross-repo conversion.

## Guardrails

- Do not convert Java to Kotlin, XML to Compose, callbacks to Flow, and architecture boundaries in the same pass unless the user explicitly asks for a larger migration.
- Preserve public contracts for modules consumed by other app areas.
- Keep migration boundaries explicit: adapters, facades, mappers, and feature flags are preferable to leaking old and new patterns everywhere.
- Do not introduce dependency injection, navigation, or database changes only because a new screen uses them; tie each framework change to a concrete boundary.
- Keep rollout reversible when product risk is high.

## When to Apply

Reference this skill when:

- Planning an incremental Android modernization
- Moving a screen from XML/View to Compose
- Migrating Java code to Kotlin
- Introducing coroutines/Flow into callback or Rx-heavy code
- Splitting a large app into Gradle modules
- Adding Hilt/Koin/manual DI boundaries
- Designing staged rollout or rollback for a refactor

## Quick Reference

| File | Description |
|---|---|
| [incremental-modernization.md][incremental-modernization] | Triage, scoping, and safety gates |
| [views-to-compose.md][views-to-compose] | XML/View to Compose migration patterns |
| [modularization.md][modularization] | Gradle module boundaries and dependency direction |
| [kotlin-coroutines-flow.md][kotlin-coroutines-flow] | Java/callback/Rx migration to Kotlin coroutines and Flow |
| [release-rollout.md][release-rollout] | Feature flags, staged rollout, metrics, and rollback |

## Problem -> Skill Mapping

| Problem | Start With |
|---|---|
| Need a modernization plan | [incremental-modernization.md][incremental-modernization] |
| Need to migrate one screen to Compose | [views-to-compose.md][views-to-compose] |
| Need to split app into modules | [modularization.md][modularization] |
| Need to migrate callbacks/Rx to coroutines | [kotlin-coroutines-flow.md][kotlin-coroutines-flow] |
| Need safe rollout for migrated code | [release-rollout.md][release-rollout] |

[incremental-modernization]: references/incremental-modernization.md
[views-to-compose]: references/views-to-compose.md
[modularization]: references/modularization.md
[kotlin-coroutines-flow]: references/kotlin-coroutines-flow.md
[release-rollout]: references/release-rollout.md
