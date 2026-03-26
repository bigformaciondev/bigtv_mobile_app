# Design System Strategy: The Elevated Editorial Profile

## 1. Overview & Creative North Star
The Creative North Star for this design system is **"The Architectural Monolith."** 

We are moving away from the cluttered, line-heavy aesthetic typical of legacy mobile interfaces. Instead of boxing content, we treat the profile page as a curated editorial layout. We achieve a premium feel through **intentional asymmetry**, where text-heavy sections are balanced by expansive whitespace (using our `16` or `20` spacing tokens). By utilizing a restricted, tonal palette of slate and mist, we shift the focus from the interface itself to the user’s content. The "Modern" feel is not just about rounded corners; it’s about the breathing room between elements that suggests confidence and high-end sophistication.

---

## 2. Colors: Tonal Depth & The "No-Line" Rule
Our palette is rooted in a professional, neutral foundation with a cool-toned primary accent (`#4e6073`).

### The "No-Line" Rule
To achieve a contemporary look, **1px solid borders for sectioning are strictly prohibited.** 
*   **The Concept:** Traditional dividers create visual "noise" that clutters the interface. 
*   **The Execution:** Define boundaries through background shifts. Place a profile information block using `surface-container-low` (`#f1f4f6`) against a main `background` (`#f8f9fa`). 

### Surface Hierarchy & Nesting
Treat the UI as physical layers of fine paper. 
*   **Base:** `background` (`#f8f9fa`).
*   **Secondary Content:** `surface-container` (`#eaeff1`).
*   **Floating Elements:** `surface-container-lowest` (`#ffffff`).
By nesting `lowest` (the brightest white) inside `low` (a soft gray), you create an organic sense of importance without needing a single stroke.

### Signature Textures
For primary actions, move beyond flat fills. Use a subtle linear gradient from `primary` (`#4e6073`) to `primary_dim` (`#425467`) to add "soul" and a sense of materiality to buttons.

---

## 3. Typography: Editorial Authority
We use a dual-typeface system to create an authoritative hierarchy.

*   **Display & Headlines (Manrope):** Use `display-md` or `headline-lg` for the user's name or section headers. Manrope’s geometric structure provides a "modern-brutalist" edge that feels premium.
*   **Body & Labels (Inter):** Use `body-md` for all data entry and `label-sm` for secondary metadata. Inter is chosen for its world-class legibility at small sizes.
*   **The Intent:** High contrast between a large, bold `headline-md` and a tiny, uppercase `label-md` creates an editorial rhythm often found in high-fashion magazines.

---

## 4. Elevation & Depth: Tonal Layering
Traditional drop shadows are often too heavy. In this system, we use light to define space.

### The Layering Principle
Stack your surfaces. An avatar container should sit on `surface-container-high`, while the edit icon floats on `surface-container-lowest`. 

### Ambient Shadows
If a "floating" element (like a bottom action sheet) requires a shadow, it must be:
*   **Color:** A tinted version of `on-surface` (`#2b3437`) at 5% opacity.
*   **Blur:** Minimum `24px` to simulate a soft, ambient light source rather than a hard edge.

### Glassmorphism & Depth
For persistent headers or navigation bars, use `surface` at 80% opacity with a `20px` backdrop blur. This allows the user's profile content to bleed through softly as they scroll, creating an integrated, high-end digital feel.

---

## 5. Components

### Input Fields
*   **Styling:** Remove the heavy black outlines seen in traditional designs. Use `surface-container-highest` for the background fill with `md` (0.75rem) rounded corners.
*   **States:** On focus, transition the background to `surface-container-lowest` and apply a "Ghost Border" using `outline-variant` at 20% opacity.

### Buttons
*   **Primary:** High-contrast `primary` fill with `on-primary` text. Use `full` (pill-shaped) rounding for a modern, friendly feel. 
*   **Secondary:** No fill. Use `surface-container-high` as the background.

### Cards & Lists
*   **Constraint:** Forbid divider lines.
*   **Separation:** Use the Spacing Scale `spacing-8` (2.75rem) to separate the "Account Settings" group from the "Security" group. Vertical whitespace is your primary separator.

### Additional: Profile Header
*   Instead of a centered avatar, try an asymmetrical layout: Avatar aligned left, with `display-sm` name text and `label-md` handle tucked tightly underneath, surrounded by `spacing-12` of whitespace.

---

## 6. Do’s and Don'ts

### Do:
*   **Use Generous Margins:** Ensure the main content container has at least `spacing-6` (2rem) of horizontal padding.
*   **Embrace Gray:** Use the subtle difference between `secondary` and `tertiary` tokens to create hierarchy in text without resorting to different colors.
*   **Soft Transitions:** All hover or press states should have a 200ms ease-in-out transition.

### Don’t:
*   **Don't use 100% Black:** Always use `on-surface` (`#2b3437`) for text to maintain a softer, professional contrast.
*   **Don't Cram Content:** If a profile page feels long, let it scroll. Never sacrifice whitespace to fit more fields "above the fold."
*   **Don't use Standard Shadows:** Avoid the default "Y-2, Blur-4" shadows. If it looks like a standard UI kit, it’s not following this system.