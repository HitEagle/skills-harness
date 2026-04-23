---
description: HealthMgmtForParent Android Project Development Workflow
---

# HealthMgmtForParent Android Development Workflow

This workflow outlines the end-to-end process for developing Android features, from design implementation to deployment, while following the Amber Sunstone design system and Android-specific engineering standards.

## 1. Design Implementation: The Amber Sunstone

All UI components must strictly follow the **Amber Sunstone** design system rules.

- **Theme**: "The Translucent Gallery" (high-end, editorial, warm, and light).
- **Core Elements**:
  - **Glassmorphism**: Use Android-safe blur/translucency only where the platform and API level render it reliably; otherwise use opaque or near-opaque tokenized surfaces.
  - **Tonal Layering**: Use `surface_container_low` vs `surface` to define sections. Avoid hard `1px` solid borders for layout divisions.
  - **Ghost Borders**: If definition is needed, use `outline_variant` at low opacity.
- **Typography**: Use **Lexend** consistently.
- **Color Palette**:
  - Primary Accent: `#855300`
  - Signature Glow: `#f59e0b` (Amber/Orange)
  - Canvas Base: `#fbf9f5` (Off-white cream)

## 2. Android Development Standards

Follow these Android / Kotlin / Compose / View coding rules:

- **Component Organization**:
  - Organize imports in every file.
  - Extract business logic into ViewModels, use cases, repositories, or small pure helpers as appropriate.
  - Keep UI models and contracts close to the feature boundary.
  - Labels and display names must be in **Chinese** when that is the product language.
- **Animation & Performance**:
  - Use Compose animation APIs or AndroidX transition/animator APIs appropriate to the UI toolkit already in the feature.
  - Keep expensive work out of composition, layout, and draw.
  - For lists, prefer `LazyColumn` / `RecyclerView` with stable keys/IDs and lightweight rows.
  - For performance work, measure first with Android Studio Profiler, Perfetto, Macrobenchmark, or targeted logs, then re-measure after changes.
- **Code Quality Gates**:
  - Keep a fast staged-file quality gate in the repo. Prefer `ktlint`, `detekt`, `Spotless`, and focused Gradle checks when available.
  - Pre-commit checks must stay lightweight and focus on staged files only. Do not move full device builds into the local commit hook.
  - CI remains authoritative. Hooks may improve local safety, but the pipeline must rerun lint, formatting, tests, and build checks before release stages.
- **Android Layout and Interaction**:
  - Use shared theme tokens and Android resources for colors, typography, dimensions, and strings.
  - Use Android `WindowInsets`, edge-to-edge APIs, and display-cutout handling for status-bar/camera-adjacent UI.
  - Do not rely on preview-only auto layout. If a screen or panel must fill, stretch, or stay attached on device, declare the constraint chain explicitly.
  - In Compose, decide where `fillMaxSize`, `weight`, `heightIn`, `BoxWithConstraints`, `LazyColumn`, or `verticalScroll` belongs.
  - In Views/XML, decide where `match_parent`, `0dp` constraints, `NestedScrollView`, `RecyclerView`, and `CoordinatorLayout` responsibilities live.
  - Keep scroll ownership, drag-start ownership, and touch shielding explicit in dialogs, bottom sheets, pagers, and nested scrollers.
  - Avoid mixing View touch dispatch, Compose `pointerInput`, and nested-scroll interop casually in one bounded interaction chain.
  - Use simple scroll containers for small static bodies; for repeated collections, use `LazyColumn` or `RecyclerView`.
  - For top-floating overlays near the status bar or camera cutout, verify both "too low" and "overlapping the cutout" failure modes.
  - For onboarding, avatar, dialog-launcher, and picker work, keep control semantics exact: a button labeled for the system photo library must open the system photo library, while preset/avatar selection stays separate.
  - Treat transient loading state as lifecycle-aware state. If a screen can navigate away and back or be recreated, verify flags such as `isSaving`, `isSubmitting`, `isImporting`, or `isScanning` reset or reconcile correctly.

## 3. Internationalization (i18n)

Support multiple languages using Android resources or the existing localization layer.

- Add new Android strings to the correct `res/values*/strings.xml` files or existing localization source.
- Do not hard-code user-facing copy in Kotlin, Java, XML, or Compose.
- Keep accessibility labels and content descriptions localized.

## 4. Testing Procedures

Maintain focused test coverage with Android-appropriate standards:

- **Unit tests**: Use JUnit and the repo's existing assertion/mocking libraries.
- **UI tests**: Use Compose UI testing, Espresso, or Robolectric according to the surface being changed.
- **Pattern**: Prefer AAA (Arrange, Act, Assert) with clear setup and outcome.
- **Lifecycle**: For UI state work, cover recreation or navigation return where feasible.

## 4.1 Android Layout Verification

- For UI work, do not sign off based on preview appearance alone.
- Check whether layout depends on implicit content sizing or preview-only constraints. If it does, convert that dependency into explicit Android-safe layout rules.
- For stacked cards, bottom docks, sheets, dialogs, or full-height panels, verify the fill chain: Activity/window -> root -> screen -> shell -> visual surface -> content.
- When a surface should visually stay attached to another component, inspect the actual painted layer rather than only the outer wrapper.
- Prefer at least one emulator or device verification pass for layout-sensitive screens.
- For top capsules or camera-adjacent overlays, verify an Android hole-punch/display-cutout profile and check both visibility and modal suppression behavior.

## 4.2 Screen-State Regression Verification

- For screens with OCR, upload/import, save, submit, sync, or dialog actions, verify idle state after success, failure, cancellation, and navigation away/back.
- Check that the primary CTA label/icon/spinner reflects only its own in-flight action.
- When a route can be reopened from tabs, bottom navigation, drawer, or back stack, verify lifecycle/focus-time state explicitly.
- If a regression fix relies on lifecycle or navigation focus, keep the fix local to transient UI flags and avoid resetting persisted form data unless intentional.

## 5. Continuous Integration & Deployment

- **Versioning**: Decide if Android `versionCode` / `versionName` needs bumping based on feature significance.
- **Git Commits**:
  - Commit message must be concise and informative.
  - Format: `[Feature/Fix] <English Description> | <Chinese Description>`
- **Building**:
  - For significant updates, ask whether to trigger the relevant Android build, such as `./gradlew :app:assembleDebug`, `./gradlew :app:bundleRelease`, or the repo-specific CI build.
