---
trigger: always_on
---


```markdown
# Design System Documentation: The Amber Sunstone

## 1. Overview & Creative North Star: "The Translucent Gallery"
This design system moves away from the rigid, flat "web-standard" look into a high-end, editorial space characterized by warmth and light. Our Creative North Star is **"The Translucent Gallery."** Imagine a high-end physical space where information is etched onto sheets of warm, frosted glass, suspended in an airy, cream-toned environment.

We break the "template" look through:
*   **Intentional Asymmetry:** Using the wide range of our spacing scale (up to `24 / 8.5rem`) to create "breathing rooms" rather than rigid grids.
*   **Tonal Overlap:** UI elements should feel like they are floating in the same atmosphere, not boxed into separate compartments.
*   **Warmth as Logic:** We use the Amber/Orange palette not just for "clicks," but to guide the eye like a soft sunset glow across the interface.

---

## 2. Colors & Surface Philosophy

### The Palette
*   **Primary Accent (`#855300`):** Use sparingly for high-impact actions. 
*   **The Glow (`primary_container`: `#f59e0b`):** Our signature color for Glassmorphism highlights and vibrant CTA backgrounds.
*   **The Canvas (`background`: `#fbf9f5`):** A soft, off-white cream that acts as the base for all transparency.

### The "No-Line" Rule
**Explicit Instruction:** Junior designers are prohibited from using `1px` solid borders for sectioning or layout division. Boundaries must be defined solely through:
1.  **Tonal Shifts:** Placing a `surface_container_low` section against a `surface` background.
2.  **Glass Differentiation:** Using `backdrop-blur` to naturally "cut" the background.

### The "Glass & Gradient" Rule
To achieve a signature look, floating containers may use the **Glassmorphism Stack**, but only where the platform can render it reliably.
*   **Web:** translucent fills plus blur are acceptable for glass surfaces.
*   **Native:** prefer platform-aware shared surface styles for dialog shells, inner cards, selected sheet items, and blur-backed panels instead of Tailwind alpha background classes.
*   **Fallback:** if a panel should feel glassy on web but fully filled on device, keep the web glass effect and give native an explicit opaque or near-opaque fallback surface.
*   **The Signature Stroke:** Use a soft ghost edge or shared border token to simulate light catching the edge of a pane without relying on fragile alpha utility classes.
*   **Tokenization Rule:** Treat all production colors as design tokens or semantic named styles. Avoid one-off `bg-[...]`, `text-[...]`, and `border-[...]` utility colors in shipped UI when the value belongs in the shared palette.

---

## 3. Typography: Refined Readability
We use **Lexend** exclusively. To achieve an airy Android-native feel, we prioritize generous line-heights and comfortable display spacing while preserving Material-friendly readability.

*   **Display (lg/md):** Reserved for hero moments. Use `display-lg (3.5rem)` with `-0.02em` letter spacing to feel "tight" and editorial.
*   **Headline (lg/md/sm):** Use `headline-sm (1.5rem)` for card titles to maintain a friendly, approachable scale.
*   **Body (lg/md):** Our primary communication tool. Ensure `body-lg` is used for long-form reading to maintain the "premium" feel.
*   **Labels:** Use `label-md` in all-caps with `+0.05em` tracking for a sophisticated, functional metadata look.

---

## 4. Elevation & Depth: Tonal Layering

### The Layering Principle
Depth is achieved by "stacking" the surface-container tiers. 
*   **Base:** `surface` (#fbf9f5).
*   **Level 1 (Sections):** `surface_container_low` (#f5f3ef).
*   **Level 2 (Cards/Glass):** `surface_container_lowest` (#ffffff) with transparency + blur.

### Ambient Shadows
Forget "Drop Shadows." We use **Ambient Occulsion**.
*   **Blur:** `32px` to `64px`.
*   **Color:** Use a tinted shadow (`on_surface` at 5% opacity). It should feel like a soft glow, not a dark stain.

### The Ghost Border
If a container requires more definition, apply a **Ghost Border**: `outline_variant` (#d8c3ad) at **15% opacity**. This provides an accessible edge without the "boxed-in" feeling of traditional UI.

---

## 5. Components

### Buttons
*   **Primary:** A gradient transition from `primary` to `primary_container`. High-gloss finish. Roundedness: `full`.
*   **Secondary:** Glass-based. `surface_container_lowest` at 40% opacity with a `1px` ghost border.
*   **Tertiary:** Purely typographic using `primary` text with an icon. No container.
*   **Implementation note:** Use shared tokens or semantic styles for both solid and translucent colors. Do not treat solid fills as an exception.

### Cards & Lists
*   **Standard Card:** Roundedness `lg (2rem)`. No dividers. Use `3 (1rem)` spacing between items to create natural separation.
*   **Glass Card:** Use for floating overlays or high-priority dashboard widgets. On native, implement the surface with shared platform-aware styles instead of alpha utility classes when blur or nested translucency is involved.
*   **Dialog Shell Rule:** Any dialog container defined inside `StyleSheet.create` must explicitly include `borderRadius: 32` on both the outer dialog shell style and the inner blur/surface style so the shadow, clipping, and glass layer always match.
*   **Preview Panel Alignment Rule:** For side-by-side dashboard cards or other mirrored summary panels, define the exact alignment target first: outer card edge, inner section edge, chart baseline, or footer row. Do not claim "aligned" unless that exact target matches.
*   **Fixed Section Contract:** If two cards must align by an inner gray/tonal section, that section must own a shared explicit contract: same height, same vertical padding, same internal layout mode, and no variable footer copy that can push one bottom edge lower than the other.
*   **Regression Guard:** When tightening or simplifying preview cards, remove or isolate variable metadata before relying on visual parity. Text length, icon presence, and mixed footer structures are treated as alignment risks and must not be left to natural content flow.
*   **Review Habit:** For visual polish tasks, review the component by layers in this order: outer card, title block, preview section, preview-section bottom edge, then any footer/meta row. This prevents shipping a fix that aligns the wrong layer.

### Input Fields
*   **Soft Focus:** Instead of a heavy border on focus, use a subtle expansion of the shadow and a shift to `primary` for the label color.
*   **Background:** Use `surface_container_highest` at low opacity to create a "well" effect.

### Selection Chips
*   **Inactive:** `surface_container_high`.
*   **Active:** `primary_container` with `on_primary_container` text. This provides a warm, sunny "pop" that is instantly recognizable.

---

## 6. Do's and Don'ts

### Do
*   **Do** use asymmetrical margins (e.g., `8 / 2.75rem` on the left, `12 / 4rem` on the top) to create an editorial layout.
*   **Do** stack glass layers. A glass tooltip over a glass card creates a sophisticated "double-blur" effect.
*   **Do** use `Lexend` weights intentionally. Use "Light" for large display headers and "Regular/Medium" for body.

### Do
