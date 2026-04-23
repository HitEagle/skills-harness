---
trigger: ui_route_transition_integrity
---

# Android Navigation Transition Integrity Rule

Apply this rule when a change touches dashboard switching, persistent bottom navigation, Navigation Component / Compose Navigation flows, shared floating overlays, or any screen transition that combines navigation changes with glass or blur-heavy surfaces.

## Why This Regression Happens

This class of regression usually appears when more than one condition is true:

1. sibling dashboards are switched by rebuilding the wrong navigation layer instead of changing the active destination inside the owning graph
2. the destination screen relies on translucent cards or blur surfaces, so the previous scene can show through transition frames
3. a shared overlay keeps its own expanded state and is not told that the underlying page has started scrolling or changed destination
4. back-stack semantics are left implicit, so Back follows incidental history instead of the product's intended tab or dashboard destination
5. the destination screen contains measurement-driven UI, such as charts, carousels, or segmented controls, and first composition happens before final constraints or hydrated data are ready

If the navigation contract is wrong, remote data timing can make the artifact more visible, but the root cause is usually navigation ownership plus translucent rendering.

## Non-Negotiable Constraints

1. Sibling dashboards must switch inside their owning navigation graph unless the product explicitly requires rebuilding the task or graph.
2. Persistent tab or dashboard controls must have explicit destination semantics; do not rely on incidental back-stack history.
3. Shared floating overlays must react to destination and scroll context, not just their own local expanded state.
4. Glass, blur, or translucent content must sit on top of a stable scene background so previous destinations cannot bleed through during transition frames.
5. Remote sync or async state updates must refresh data only; they must not indirectly recreate or resurrect the wrong scene.
6. Measurement-driven widgets must render a stable first-entry layout on initial launch, auth return, and hydration transitions instead of collapsing to placeholder geometry while waiting for real constraints.

## Implementation Guardrails

- For sibling tab, drawer, or dashboard destinations, prefer the route-switch primitive inside the active graph: Navigation Component actions, `NavController.navigate`, Compose Navigation `navigate`, or selected-tab state, as appropriate.
- Use `popUpTo`, graph replacement, Activity recreation, or task rebuild only when you intentionally want to rebuild history.
- In persistent dashboard areas, wire back actions and bottom-tab actions to explicit route targets instead of generic Back when the screen is conceptually a peer, not a child flow.
- Keep destination roots visually filled. Do not assume translucent cards alone will hide transition artifacts.
- For charts, pill selectors, pagers, and other measurement-driven UI inside a newly-entered destination, define both:
  - a safe fallback layout contract for first composition, usually derived from screen constraints or a stable shell contract
  - a reconciliation path that swaps to the measured width/height once the destination finishes layout
- If a shared top capsule can expand, give destinations a shared control channel so they can request collapse on vertical scroll start, route change, dialog/sheet presentation, or lifecycle pause.
- Treat async refresh as independent from navigation. A repository or flow update may change state, but it should not own which dashboard is visible.
- When a screen can appear immediately after auth or member-scope hydration, verify first composition, hydrated data arrival, first resume/focus, and any layout recalculation that affects visible geometry.

## Fast Debug Playbook

If you see ghosting or previous-screen residue during dashboard switching:

1. check whether the route switch is rebuilding the root graph when the screens are siblings
2. check whether the destination root paints an opaque or near-opaque base background
3. check whether a shared overlay or bottom chrome is visually persisting in the wrong state
4. check whether the reported data race is only amplifying a transition bug rather than causing it

If a chart, selector, or carousel is misaligned only on first login or first entry:

1. check whether the widget falls back to tiny placeholder dimensions before constraints arrive
2. check whether the destination composes before async hydration supplies real data
3. check whether measurement reads an unstable shell size on the first pass
4. add a stable first-entry fallback, then re-run the flow with data arriving after composition

If a floating top overlay feels wrong after scrolling:

1. verify whether expanded state is local-only and unaware of parent scroll
2. collapse the overlay on scroll begin unless product explicitly requires sticky expansion
3. verify that route changes also normalize overlay state

## Review Checklist

1. Identify which graph or controller truly owns the destinations being switched.
2. Confirm the switch uses route-change semantics, not history rebuild, unless rebuild is intentional.
3. Confirm peer-dashboard back actions are explicit and do not depend on incidental history.
4. Confirm destination roots paint a stable Android-safe background underneath glass content.
5. Confirm shared overlays collapse or normalize on scroll and route change.
6. Confirm quick repeated switching does not show the previous destination through the new one.
7. Confirm data refresh after navigation does not reintroduce stale visual state.
8. Confirm first-login / first-hydration entry does not leave charts, segmented controls, or measured widgets stuck in placeholder geometry.

## Sign-Off Requirement

Do not sign off on dashboard or peer-route switching changes until you have checked:

- one quick repeated route switch between the affected destinations
- one scroll interaction after expanding any shared floating overlay
- one async refresh path after the route transition completes
