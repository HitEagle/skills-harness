---
trigger: ui_state_sync_and_picker_semantics
---

# UI State Sync And Picker Semantics Rule

Apply this rule when a change touches any profile photo flow, avatar preset picker, onboarding card, dialog launcher, CTA rename, or cross-platform input control where the user expects an immediately visible UI result.

## Why this rule exists

This rule prevents regressions like:

- tapping an avatar variant and not seeing the profile preview update
- changing a CTA from "choose from library" to "open picker" while silently changing what it actually opens
- keeping one behavior on web and another on mobile without re-validating the user journey
- adding a new dialog or picker path while leaving the original page-level action inaccessible

## Common root causes

1. Render closures became stale because `useCallback`, `useMemo`, or render helpers did not include the state that drives the visible preview.
2. A single control was made to represent two different intents, such as system image picking vs preset/avatar choosing.
3. Platform branches changed the feature contract instead of only changing the presentation.
4. Verification stopped at "state changed" instead of checking the actual user-visible owner surface.

## Non-negotiable rules

1. Keep action semantics single-purpose.
2. If two user intents are different, give them different controls.
3. If a picker opens presets, label it as avatar/preset picker, not image picker.
4. If a control opens the system photo library, keep that action directly reachable from the page unless the user explicitly asked to hide or move it.
5. When a preview is expected to update immediately, verify the preview owner reads the latest state in the same render path.
6. Do not trust internal state updates alone; confirm the visible preview, label, or selected card actually changes.
7. Treat web/mobile branches as presentation differences by default. Do not let them drift into different user journeys without an explicit product decision.

## Implementation guardrails

- Identify the three UI ownership points before editing:
  - action owner: which button or gesture starts the flow
  - state owner: which state value stores the selected result
  - preview owner: which rendered surface must reflect the result immediately
- If a render helper is memoized, include every state value that changes the visible output in its dependency list.
- If the UI contains both a page-level launcher and a dialog-level picker, define each action clearly:
  - page-level launcher for external/system selection flows
  - dialog-level picker for internal preset or variant selection flows
- When renaming CTAs, check that the destination still matches the label exactly.
- For avatar or preset updates, verify all three surfaces when relevant:
  - current preview
  - selected preset state
  - summary or downstream card using the same avatar
- For numeric onboarding controls, preserve business ranges and defaults explicitly in named constants rather than scattering magic numbers.

## Review checklist

1. Does each button still open what its text says it opens?
2. Is the system image picker still reachable where the user expects it?
3. If a preset is tapped, does the visible preview update immediately?
4. If a render callback is memoized, does it include the preview-driving state in dependencies?
5. Did any platform branch accidentally remove or replace a user-facing capability?
6. Are min/max/default values expressed as named constants and re-used across hydration and rendering?
7. Was the final behavior checked at the actual user-visible surface instead of only in state or logs?

## Repo anchors

- `screens/Login.tsx`
- `components/AvatarPresetPicker.tsx`
- `components/FamilyProfileDialog.tsx`
- `services/avatarPresets.ts`
- `hooks/useImagePicker.ts`

