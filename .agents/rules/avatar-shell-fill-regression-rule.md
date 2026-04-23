---
trigger: avatar_shell_fill_consistency
---

# Avatar Shell Fill Regression Rule

Apply this rule when a change touches avatar presets, circular avatar shells, member portraits, preset pickers, profile hero images, switcher chips, or any request that says an icon/avatar looks too small, too padded, or not fully filling its circle.

## Why this rule exists

This rule prevents a repeated UI regression:

- the avatar subject is scaled up
- the circular shell still uses a generic background
- the square icon corners remain visible inside the circle
- the result still reads as "not fully filled" even though the image itself is larger

## Common root causes

1. The fix treated the avatar as a bitmap-only problem instead of a shell-plus-image composition problem.
2. Presentation logic such as zoom or offset was centralized, but shell chrome such as background color was not.
3. Review focused on the center subject and missed the corner mismatch between square art and circular mask.
4. One screen was patched locally, but sibling avatar surfaces kept different shell behavior.
5. New preset assets were added without registering both their presentation metadata and their shell fill metadata.

## Non-negotiable rules

1. In this repo, a circular avatar shell is part of the avatar component contract, not a neutral wrapper.
2. For square or app-icon-style artwork shown inside a circular mask, the shell background must be explicitly considered during implementation and review.
3. Do not sign off after only changing image scale, crop, or translation if shell corners still show a mismatched fill.
4. Do not solve this regression with one-off screen-local shell colors when the same asset family appears elsewhere.
5. Asset-family-specific avatar behavior must live in shared registry logic under [`services/avatarPresets.ts`](../../../services/avatarPresets.ts).
6. Shared avatar rendering must go through [`components/shared/AvatarImage.tsx`](../../../components/shared/AvatarImage.tsx) or the equivalent shared owner, not duplicated local `AppImage` patterns.

## Implementation guardrails

- Treat avatar rendering as three owned layers:
  - source resolution
  - presentation adjustment
  - shell chrome
- When a new preset is introduced, define both:
  - `resolveAvatarPresentation()` behavior
  - `resolveAvatarChrome()` or `getAvatarContainerStyle()` behavior
- Prefer stable matching keys in this order:
  - preset URI
  - known basename
- Keep screen components responsible for layout and border treatment.
- Keep asset-family-specific fill decisions in the shared registry, not inline on screens.
- If a user photo is involved, do not blindly inherit app-icon shell colors.
- If the asset is square and decorative, test shell color matching before increasing scale.

## Prevention protocol

When touching avatar assets or avatar shells, follow this order:

1. Inspect whether the problem is caused by:
   - transparent padding
   - compositional negative space
   - shell/background mismatch
2. Add shared shell fill metadata first if the visible problem is in the circular corners.
3. Add shared scale/offset metadata second if the subject is still too small.
4. Update all avatar-heavy surfaces that should share the behavior.
5. Verify the same asset family in at least three shell sizes before sign-off.

## Review checklist

1. Did we inspect both the image layer and the shell layer?
2. Did we add shared metadata instead of only a local style tweak?
3. Does the circular shell background visually merge with the square icon background?
4. Was the asset checked in:
   - large profile hero
   - medium dialog/list shell
   - small chip/switcher shell
5. Did we verify at least one preset picker or gallery tile where the square corners are easy to see?
6. Did we avoid over-scaling the image to compensate for a shell-color problem?
7. If the fix was motivated by one screenshot, did we check sibling avatar surfaces using the same asset family?

## Known failure pattern

This regression usually happens in this sequence:

1. A new icon-style avatar family is added.
2. The image looks small inside a circular shell.
3. The implementation increases image scale.
4. The shell keeps a default light background.
5. The corners still look like gaps.
6. Another screen reuses the same asset and the issue appears again.

## Repo anchors

- [`services/avatarPresets.ts`](../../../services/avatarPresets.ts)
- [`components/shared/AvatarImage.tsx`](../../../components/shared/AvatarImage.tsx)
- [`components/FamilyProfileDialog.tsx`](../../../components/FamilyProfileDialog.tsx)
- [`components/FamilyMemberSwitcher.tsx`](../../../components/FamilyMemberSwitcher.tsx)
- [`screens/ProfileDashboard.tsx`](../../../screens/ProfileDashboard.tsx)
- [`screens/SettingsScreen.tsx`](../../../screens/SettingsScreen.tsx)
- [`screens/Login.tsx`](../../../screens/Login.tsx)
