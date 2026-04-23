---
name: health-mgmt-android-project
description: Project guardrails for the HealthMgmtForParent native Android repository. Use when making Kotlin/Java, Jetpack Compose/View, Gradle, Android resources, i18n, CI, versioning, or git-workflow changes in this repo, especially when applying the Amber Sunstone design system or pairing repo rules with Android domain skills.
---

# Health Mgmt Android Project

## Overview

Apply the repository's standing project rules before changing files. This skill is an integration layer only: read source rules, workflows, and task-specific skills from `.agents/` instead of copying their content here.

## Quick Workflow

1. Classify the request:
   - UI or visual polish
   - feature logic, architecture, or refactor
   - Gradle, dependency, build, manifest, permission, resource, or API integration
   - versioning or git hygiene
2. Load only the relevant references:
   - UI work -> [`.agents/rules/designrule.md`](../../../.agents/rules/designrule.md)
   - health dashboard voice/chat agent entry, dock/orb/dialog, transcript UX, or assistant architecture -> [`.agents/rules/health-dashboard-voice-agent-integrity-rule.md`](../../../.agents/rules/health-dashboard-voice-agent-integrity-rule.md) and [`.agents/skills/health-dashboard-voice-agent/SKILL.md`](../../../.agents/skills/health-dashboard-voice-agent/SKILL.md)
   - primary CTA / button visual alignment work -> [`.agents/rules/ui-primary-cta-consistency-rule.md`](../../../.agents/rules/ui-primary-cta-consistency-rule.md)
   - top-floating Android overlay, status-bar-adjacent UI, or display-cutout placement -> [`.agents/rules/android-cutout-overlay-rule.md`](../../../.agents/rules/android-cutout-overlay-rule.md)
   - dashboard switching, Navigation Component / Compose Navigation, persistent tabs, shared overlay state, or transition ghosting -> [`.agents/rules/android-navigation-transition-integrity-rule.md`](../../../.agents/rules/android-navigation-transition-integrity-rule.md)
   - first-login, first-resume, or first-hydration UI mismatches -> [`.agents/rules/android-navigation-transition-integrity-rule.md`](../../../.agents/rules/android-navigation-transition-integrity-rule.md) and [`.agents/rules/ui-state-sync-and-picker-semantics-rule.md`](../../../.agents/rules/ui-state-sync-and-picker-semantics-rule.md)
   - bounded panel, dialog, bottom sheet, onboarding card, or inner-scroll layout work -> [`.agents/rules/android-scroll-ownership-rule.md`](../../../.agents/rules/android-scroll-ownership-rule.md)
   - nested scroller gesture routing, drag-start zones, or touch hit-area regressions -> [`.agents/rules/android-scroll-hit-area-rule.md`](../../../.agents/rules/android-scroll-hit-area-rule.md)
   - implementation patterns, config, data, i18n, dependencies -> [`.agents/rules/generalabstractsolutionideassummary.md`](../../../.agents/rules/generalabstractsolutionideassummary.md)
   - `.gitignore`, version bump, commit wording decisions -> [`.agents/rules/continousintergration.md`](../../../.agents/rules/continousintergration.md)
   - repo workflow expectations -> [`.agents/workflows/development.md`](../../../.agents/workflows/development.md)
   - performance, startup, memory, app-size, or threading work -> [`.agents/skills/android-best-practices/SKILL.md`](../../../.agents/skills/android-best-practices/SKILL.md)
   - legacy Android modernization or incremental architecture migration -> [`.agents/skills/android-modernization/SKILL.md`](../../../.agents/skills/android-modernization/SKILL.md)
   - Android/Gradle/Kotlin upgrades -> [`.agents/skills/upgrading-android/SKILL.md`](../../../.agents/skills/upgrading-android/SKILL.md)
3. Prefer the smallest safe change that preserves existing business logic unless the request explicitly requires deeper refactoring.
4. Verify in the lightest useful way:
   - Gradle/config/dependency work -> run the targeted Gradle task, lint, or build check when feasible
   - UI work -> inspect affected Compose/View screens for design-system and lifecycle compliance
   - first-login / first-hydration UI work -> verify first route entry after auth, empty-to-hydrated data transition, and measurement-driven widgets before and after real layout constraints arrive
   - bounded dialog/card/scroll work -> verify the height constraint chain, one explicit vertical scroll owner, any required nested-scroll contract, and that no overlay/touch handler steals intended drags
   - i18n work -> ensure new user-facing copy lives in Android string resources or the existing localization layer
   - screen-state work -> verify success, failure, cancel, process-death/recreation, and navigation re-entry states for transient flags
5. Make an explicit release-workflow decision:
   - bump Android `versionCode` / `versionName` only for meaningful user-facing capability changes or release-worthy behavior changes
   - do not bump for docs-only, tooling-only, skill-only, or internal refactor work
   - create a git commit only when the user asks or a checkpoint is clearly useful
   - if you write a commit message or version note, make it concise and bilingual (English + Chinese)

## Non-Negotiable Rules

- Keep the repository healthy as a git project.
- Update `.gitignore` deliberately when new generated, secret, or machine-local files appear.
- Avoid unnecessary version-control churn.
- Preserve core business logic during copy-only or presentation-only requests.
- Prefer extension points, pure helpers, and adapters over invasive rewrites.
- Centralize configuration instead of scattering hard-coded values.
- Put sensitive values in env/config files, not source code or checked-in Gradle properties.
- Replace abandoned dependencies properly instead of stacking temporary hot-fixes.
- Route user-facing text through Android string resources or the existing i18n system.
- Follow the project design system instead of default Android styling.
- Keep transient UI state scoped to the action that owns it. Do not reuse one loading flag across unrelated OCR, import, save, submit, or sync flows unless the UX intentionally locks the whole screen.
- For mobile navigation flows, assume the screen may remain in the back stack and may also be recreated by Android. Reconcile transient UI state on lifecycle/focus instead of assuming a fresh instance.
- For measurement-driven UI such as charts, segmented controls, pagers, and carousels, do not rely on a zero-width first layout pass. Provide a constraint-safe fallback, then reconcile once real constraints arrive.
- Keep scroll ownership, drag-start ownership, and touch shielding explicit. Do not treat them as the same concern in dialogs, sheets, pickers, pagers, or nested card layouts.
- Avoid mixing View touch dispatch, Compose `pointerInput`, and nested scroll interop casually in one bounded interaction chain. If mixed intentionally, verify the contract on device and document why.
- Keep a fast staged-file quality gate active in the repo. `ktlint` / `detekt` / `Spotless` plus focused Gradle checks are preferred when the repo supports them.
- Do not rely on local hooks alone. CI must rerun lint, formatting, and targeted build checks before downstream release stages.

## Design-System Shortcuts

- Use warm amber/cream surfaces and glass-like layering, not flat boxed sections.
- Do not introduce hard `1px` section borders for layout separation.
- Prefer tonal separation, blur where platform-safe, and soft ghost edges.
- Use Lexend consistently for display, headline, body, and label text.
- Keep shadows soft and ambient, never heavy and muddy.

## Android Surface Rule

- Avoid relying on fragile translucent layers for dialog shells, bottom sheets, selected items, or blur-backed panels. Android GPU composition, OEM skins, and API-level blur support can make stacked alpha surfaces visually unstable.
- Tokenize colors in shared theme objects, Compose `ColorScheme`, XML resources, or named style helpers. Avoid ad-hoc one-off color literals in production UI unless they are being moved into a token immediately.
- Prefer Material/Compose surfaces or shared View styles such as `dialogSurface`, `surfaceCard`, `surfaceCardSelected`, `surfaceNotice`, and `inputSurface`.
- When a panel should look glass-like but must remain reliable on device, use an opaque or near-opaque Android fallback surface with a soft ghost edge.
- Keep the painted surface, clipping layer, and shadow/elevation owner explicit. Rounded corners, blur, and elevation must live on compatible layers.

## Android Layout Rule

- Do not rely on preview-only, web-only, or design-tool auto-layout behavior for production Android UI.
- If a screen, card, dialog, sheet, or panel must fill or stay attached to another surface, declare the full Android layout chain explicitly.
- In Compose, decide where `fillMaxSize`, `weight`, `heightIn`, `BoxWithConstraints`, `LazyColumn`, or `verticalScroll` belongs before editing.
- In Views/XML, decide where `match_parent`, `0dp` with constraints, `NestedScrollView`, `RecyclerView`, and `CoordinatorLayout` responsibilities live before editing.
- For bounded cards, dialogs, sheets, and onboarding panels, keep the fixed shell and vertical scroll owner separate. Put the scroll container inside the shell instead of wrapping the whole shell with page-level scrolling.
- Prefer one explicit inner vertical scroll owner for each bounded panel or dialog.
- When parent and child need same-axis scrolling, declare `nestedScroll` / `NestedScrollingChild` / `NestedScrollingParent` behavior intentionally instead of assuming touch routing will work by accident.
- Use simple scroll containers for small static bodies. For repeated collections, prefer `LazyColumn` / `RecyclerView`.
- When debugging intermittent scroll failure, inspect outer click handlers, modal scrims, pointer input, gesture modifiers, and intercepting parents before changing the list itself.
- For top overlays near the status bar or camera cutout, verify both failures: too low below the cutout and too high overlapping system UI.

## Decision Notes

- When a task spans categories, read more than one reference file.
- When repo guardrails are not enough, pair this skill with the most relevant Android skill from `.agents/skills/` instead of adding copied guidance here.
- When you choose not to bump version or not to commit, state the reason briefly.
- Treat `.agents/skills/`, `.agents/rules/`, and `.agents/workflows/` as the single source of truth.
