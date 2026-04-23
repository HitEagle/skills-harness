---
trigger: ui_scroll_ownership
---

# Android Scroll Ownership Rule

Apply this rule when a change touches any bounded panel, onboarding card, dialog, bottom sheet, glass card, pager page, or other layout where the surface should stay visually fixed while only body content scrolls.

For drag-start zones inside nested scrollers, pair this rule with [`.agents/rules/android-scroll-hit-area-rule.md`](./android-scroll-hit-area-rule.md).

## Non-Negotiable Constraints

1. The intended scroll owner must be explicit.
2. If the design shows a fixed panel with overflowing content, the panel shell must stay fixed and only the inner content may scroll.
3. A horizontal pager or route container must not accidentally become the vertical scroll owner for long card content.
4. Height/constraint ownership must be declared across the full layout chain; do not rely on preview or web-style auto-height behavior.
5. Do not stack multiple same-axis scroll owners unless there is a documented reason and a tested gesture plan.
6. If a same-axis inner control is intentional, declare its nested-scroll contract with the parent explicitly.
7. Keep the gesture system explicit. Do not casually mix View nested scrolling, Compose pointer input, and Compose/View interop in the same dialog or sheet chain.
8. Do not use an empty clickable/touchable shell only to block backdrop presses around a scroll owner. If touch shielding is needed, prefer the smallest focused responder or pointer boundary.

## Implementation Guardrails

- Identify three responsibilities before editing:
  - which layer owns the painted surface
  - which layer owns constraints or height
  - which layer owns scrolling
- Identify the gesture system before editing:
  - Compose `verticalScroll`, `LazyColumn`, `nestedScroll`, and `pointerInput`
  - View `NestedScrollView`, `RecyclerView`, `ViewPager2`, `CoordinatorLayout`, and touch interception
  - any Compose/View interop boundary that could steal or terminate scroll
- For same-axis nested scrolling, start by declaring nested scroll ownership before adding stronger gesture interception.
- For bounded cards and panels, place the vertical scroll container inside the panel surface, not around the entire panel.
- In onboarding or horizontally paged screens, keep each slide fixed and move vertical overflow into the slide card body.
- If a panel is meant to fill available viewport height, declare the chain explicitly with Android-safe constraints such as `fillMaxSize`, `weight`, `heightIn`, `match_parent`, or `0dp` constrained height where appropriate.
- For dialogs and bottom sheets, clamp the shell with max height, then bound the inner scroll area inside that shell.
- For repeated or unbounded collections inside a bounded panel, prefer `LazyColumn` / `RecyclerView` over letting the outer page scroll.
- If the dialog body or sheet body only needs to block backdrop-close propagation, do not wrap it in a broad no-op clickable. Use the smallest boundary that protects the scrim without competing for drag ownership.
- If you intentionally keep View touch interception and Compose pointer input in the same flow, document which layer owns tap, drag start, drag continuation, and cancellation before sign-off.
- If a new block of content causes the whole page to start moving, inspect which ancestor gained natural height and reclaim scroll ownership at the intended inner surface.

## Nested Child Scroller Rule

When a picker, inner list, or dialog body scrolls inside a parent scroll container:

1. Keep nested scroll behavior explicit on parent and child.
2. Verify the child can consume drags inside its own hit area before adding more coordination.
3. Only if the parent still steals gestures, let the child report interaction state upward with a focused callback such as `onInteractionChange`.
4. Only if needed, temporarily disable or gate the parent scroll while the child is being touched or dragged.
5. Restore parent scrolling on touch end, cancel, fling/momentum end, and disposal/unmount cleanup.
6. If the parent still steals gestures after that, bias pointer or touch interception toward the child touch area explicitly.

## Review Checklist

1. Identify the one intended vertical scroll owner.
2. Confirm the panel shell still fills its allotted space and does not expand with content.
3. Confirm the scroll container is inside the panel shell, not wrapping the whole panel.
4. Confirm long content, added cards, or extra form sections only move the inner content area.
5. Confirm gesture behavior still feels correct in nested cases such as horizontal pager plus vertical card scroll.
6. Confirm nested child controls move themselves first and do not drag the whole parent panel.
7. Confirm the layout was reasoned about for Android constraints, not just preview behavior.
8. Confirm no scrim handler, broad clickable shell, overlay, or pointer input modifier is intermittently stealing child scroll gestures.
9. Confirm the chosen scrolling primitive still matches the content shape: small static body -> simple scroll; repeated collection -> `LazyColumn` / `RecyclerView`.

## Sign-Off Requirement

Do not sign off on bounded-panel UI changes until you have checked one overflow case where content is taller than the visible panel body.
