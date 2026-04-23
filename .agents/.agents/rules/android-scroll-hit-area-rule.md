---
trigger: ui_scroll_hit_area
---

# Android Scroll Hit Area Rule

Apply this rule when a change touches any nested scroll container, `LazyColumn`, `RecyclerView`, picker, dialog list, carousel-with-list, or card collection where the intended drag-start area is narrower than the full visible child content.

## Why This Rule Exists

This rule prevents regressions like:

- a dialog list that should scroll only from gaps between cards, but starts scrolling when the user drags on a card body
- a decorative card surface accidentally becoming part of the parent list's drag-start area
- fixing visual spacing while leaving the gesture hit area unchanged
- validating only in preview or one emulator and missing Android touch routing on device

## Common Root Causes

1. The implementation defined visual layout but never defined touch or pointer layout.
2. A parent `LazyColumn`, `RecyclerView`, or `NestedScrollView` remained the effective gesture owner for full child bounds.
3. `Spacer`, margin, padding, blur shells, or rounded cards were treated as if they changed hit testing. They do not.
4. A regression check confirmed the list scrolls but did not confirm where scrolling is allowed to start.
5. Compose/View interop leaked into native work without a clear owner for drag start, tap, and cancellation.

## Non-Negotiable Rules

1. Treat scroll ownership and drag-start ownership as separate decisions.
2. If only part of a bounded area should begin scrolling, define that contract explicitly.
3. Do not assume visual whitespace or rounded corners reduce the Android gesture hit area.
4. If a child surface should not start parent scrolling, shield or consume that child touch area intentionally.
5. If a child surface is shielded, verify cancellation, nested-scroll handoff, and accessibility semantics still make sense.
6. Do not sign off after checking only that scrolling works. Check where scrolling starts.

## Implementation Guardrails

- Identify three gesture owners before editing:
  - scroll owner: which container actually moves
  - drag-start owner: which pixels are allowed to begin that movement
  - child-touch owner: which inner surfaces should absorb or redirect touch
- In Android UI, assume a parent scroller can begin from any descendant touch area unless you explicitly constrain it.
- If the intended behavior is "scroll only from gaps / non-card zones", add focused pointer/touch shielding on the child card surface so the parent does not start from that region.
- Prefer the smallest focused interception:
  - shield only the card or decorative body that should block drag start
  - do not disable the whole list unless the UX truly requires it
- When adding pointer or touch interception, decide whether termination/cancellation should be allowed and make that choice explicit.
- If the child surface later becomes clickable, selectable, or accessibility-focusable, re-evaluate the pointer contract instead of layering tap and drag behavior ad hoc.

## Review Checklist

1. What is the intended scroll owner?
2. What is the intended drag-start area?
3. Does dragging on the child card body behave differently from dragging in the gap?
4. Did the implementation explicitly encode that distinction, or is it accidental?
5. Did we verify Android touch behavior, not just visual spacing?
6. If pointer/touch capture was added, does it still release correctly when the UX needs it to?

## Known Failure Pattern

This rule exists to prevent regressions where:

- the list itself is the correct scroll owner
- the desired drag-start area is only spacing between item cards
- but the card body still participates in the parent list's drag hit area because no explicit pointer or touch boundary was added
