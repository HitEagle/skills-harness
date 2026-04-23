---
trigger: ui_primary_cta_consistency
---

# UI Primary CTA Consistency Rule

Apply this rule when a change touches any primary CTA, onboarding CTA, save/import CTA, floating action popup CTA, or any request that says "make this button match that button" across mobile and web.

## Why this rule exists

This rule prevents regressions like:

- one screen using the repo's amber gradient CTA while another semantically equivalent action still uses a flat `bg-primary`
- matching a screenshot on one surface but forgetting the same action family on other screens
- fixing the visual on web while leaving native with a different button treatment
- reintroducing style drift because the same CTA look is implemented in multiple files by hand

## Common root causes

1. The visual treatment lived as duplicated local styles instead of a shared component or shared style primitive.
2. The edit was scoped by current screen instead of by CTA role or design intent.
3. Validation stopped after comparing one screenshot instead of checking all equivalent primary actions.
4. The team searched by copy or file name only and missed other semantically related CTAs such as popup actions, sticky save bars, or onboarding finish buttons.
5. The code mixed layout classes with one-off color/fill decisions, so later edits only updated spacing/text and forgot the paint layer.

## Non-negotiable rules

1. If two actions are meant to feel like the same primary CTA family, they must share the same paint system.
2. Prefer one shared component or one shared style primitive for gradient, shadow, radius, and label color.
3. Do not duplicate primary CTA gradient values inline across multiple screens unless there is a documented visual exception.
4. Treat "make button B align to button A" as a semantic consistency task, not a single-file styling task.
5. When a CTA style changes, review all high-salience primary actions in the same journey on both mobile and web.
6. Keep typography and spacing overridable, but centralize the core visual identity:
   - gradient colors
   - shadow family
   - radius
   - foreground label color
7. If a CTA is visually primary on one platform, do not silently downgrade it to a flat fill on another platform without an explicit product/design reason.

## Implementation guardrails

- Identify these ownership points before editing:
  - semantic owner: which actions belong to the same CTA family
  - paint owner: which shared component/style controls gradient, shadow, and fill
  - layout owner: which screen decides width, min height, icon gap, and local spacing
- Search by intent, not only by text:
  - onboarding start/continue/finish CTA
  - save/import/submit CTA
  - floating popup primary action
  - sticky bottom dock CTA
- If an existing primary CTA already matches design, use it as the source of truth and extract the shared treatment instead of cloning its inline styles again.
- Keep the shared CTA primitive narrow:
  - it should own paint and base alignment
  - callers may own width, placement, icon/text composition, and local padding tweaks
- When replacing flat fills such as `bg-primary`, verify the surrounding shell still works with the new gradient wrapper:
  - overflow clipping
  - rounded corners
  - shadow layering
  - disabled/loading state
- For cross-platform UI, confirm the shared CTA renders acceptably in native and web rather than assuming the same wrapper behaves identically everywhere.

## Review checklist

1. Did we update the shared CTA primitive instead of only one local screen style?
2. If not, is there a clear documented reason this CTA is intentionally different?
3. Did we search for other primary CTAs in the same user journey and compare them?
4. Are gradient colors, radius, and foreground text color centralized?
5. Does the button still look correct in loading and disabled states?
6. Was the result checked on both mobile and web surfaces?
7. If the request came from screenshot alignment, did we verify all sibling CTAs that should match, not just the one shown?

## Known failure pattern

This rule exists to prevent regressions like:

- onboarding "Start setup" using the correct amber gradient
- popup "Record Health Data" and sticky "Save Record" remaining flat brown fills
- a later visual tweak updating only one of those surfaces
- the product slowly drifting away from a single recognizable primary CTA language

## Repo anchors

- `screens/*.tsx`
- `components/shared/*.tsx`
