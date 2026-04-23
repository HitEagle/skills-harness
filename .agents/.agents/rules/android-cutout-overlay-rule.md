---
trigger: ui_top_overlay
---

# Android Cutout Overlay Rule

Apply this rule when a change touches any floating top capsule, status pill, top banner, assistant affordance, or shared overlay chrome near the Android status bar, display cutout, or hole-punch camera.

## Non-Negotiable Constraints

1. The overlay must not overlap the status bar, display cutout, or hole-punch camera.
2. The overlay must not drift visibly too far below the top cutout area.
3. Shared dashboard overlays belong in shared navigation chrome unless there is a documented exception.
4. Dialogs or sheets that rely on glass, blur, or translucent scrims must suppress conflicting top overlays.
5. A top capsule must read as one intentional visual unit, not disconnected pieces split around the camera.
6. The collapsed overlay must remain reliably tappable and expandable; do not shrink the hit target to preserve the silhouette.
7. If the underlying screen begins scrolling, an expanded overlay must collapse unless product explicitly requires sticky expansion.

## Implementation Guardrails

- Never ship a top overlay positioned from raw status-bar height or raw `WindowInsets` alone.
- Convert Android inset and cutout values into a clamped visual offset.
- Treat hole-punch and waterfall/notch-style devices as distinct verification targets.
- Use OEM/device-family adjustments only after a generic anchor and clamp already exist.
- Do not solve overlay placement by adding unrelated padding to the whole screen.
- If the overlay width is dynamic or animated, the overlay owner must explicitly own horizontal position. In Compose, prefer a measured parent box and deterministic alignment; in Views, avoid relying on incidental parent centering.
- If the design references the camera cutout, reserve a real center lane for the cutout so text, icons, and metrics stay to its left and right.
- Treat shell centering and content centering as two separate problems. The shell can be centered while the visual mass inside still leans.
- Do not mix a fixed-width side segment on one side with a flexible side segment on the other unless asymmetry is intentional and visually verified.
- Keep the reserved center lane wide enough for the Android camera family being targeted.
- Prefer outer-edge alignment for flanking content. Left payload should bias left, right payload should bias right, so the center lane stays visually empty.
- Default the resting state to a compact collapsed layout unless there is an explicit product reason to auto-expand on launch or refresh.
- If expanded content needs more horizontal room than one side segment can provide, switch to a stacked or simpler payload instead of forcing wide chips under the camera area.
- Xiaomi / Redmi / Mi devices are a known high-risk family for top drift. When they regress, tune the Android top correction first before changing unrelated screen padding.
- Preserve a forgiving touch target with explicit hit slop, minimum touch target, or equivalent spacing.
- Prefer a shared overlay controller so screens can request collapse on scroll, route change, dialog presentation, or lifecycle changes without duplicating overlay logic.

## Regression Pattern

This family of regressions usually comes from solving only one axis of the problem at a time.

- Positioning is tuned for one device and is not clamped as a visual band, so another Android cutout family regresses.
- Horizontal centering and cutout protection are treated separately, so the shell may be centered while real content drifts back under the camera lane.
- Width math comes from more than one source, so the capsule body and its visual center disagree after device changes or font scaling.
- Review is based on one emulator screenshot, so the opposite failure mode is missed: too low on some devices, too high or content-under-cutout on others.

## Prevention Protocol

When touching a top cutout overlay, follow this order:

1. Derive one top anchor from Android inset inputs: status bars, display cutout, waterfall insets when relevant, plus a small visual correction.
2. Clamp the anchor into a narrow visual band rather than letting raw system insets fully determine the visible position.
3. Derive horizontal center from one width source only: the measured container constraints in Compose or the root view/window width in Views.
4. Reserve a real center lane for the camera area before tuning payload layout.
5. Bias left payload left and right payload right so wider metrics do not creep back into the camera lane.
6. Verify both opposite failures before sign-off: no content under the cutout, and the overlay is not pushed visibly too low.
7. If Xiaomi / Redmi / Mi devices drift, adjust the Android top correction first. Do not fix the issue by adding unrelated header or screen padding.

## Review Checklist

1. Identify the true owner of the overlay.
2. Confirm route-level visibility rules are explicit.
3. Confirm modal, dialog, or sheet visibility can suppress the overlay.
4. Confirm Android display-cutout and hole-punch layouts were considered.
5. Check for two opposite failures: too low, and too high/colliding with system UI.
6. Check structural failures: split visual unit, tiny hit target, or collapsed overlay that no longer expands reliably.
7. Check center-lane contamination: no text or metrics rendered beneath the camera slot.
8. Check interaction-state integrity: scrolling and route changes collapse or normalize the overlay.
9. Check horizontal centering and width-source consistency.
10. Check clamp discipline: top offset comes from insets plus correction plus clamp, not ad-hoc per-screen padding.

## Sign-Off Requirement

Do not sign off based only on preview, browser, or one emulator profile.

At minimum, visually verify one Android hole-punch or display-cutout case. If exact device testing is unavailable, document which cutout family is most at risk and what fallback clamp or gap was chosen.
