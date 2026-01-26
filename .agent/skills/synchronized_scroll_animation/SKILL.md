---
name: Synchronized Scroll Animation
description: Standard for implementing Apple-style scroll-driven animations (Title & Buttons) in TopBars.
---

# Synchronized Scroll Animation

This skill defines the standard formula and implementation pattern for creating synchronized scroll animations in TopBars, ensuring that titles and action buttons move and fade in unison as the user scrolls.

## The Formula

To achieve the "Apple-style" collapsing header effect where elements slide up and fade out:

1.  **Translation Y**: Moves the element up at half the speed of the scroll (parallax effect).
    *   Formula: `-(scrollOffset * 0.5f).coerceIn(0f, maxTranslation)`
    *   *Note*: `maxTranslation` is typically `200f` pixels.

2.  **Alpha (Fade)**: Fades the element out over a specific distance.
    *   Formula: `(1f - (scrollOffset / fadeDistance)).coerceIn(0f, 1f)`
    *   *Note*: `fadeDistance` MUST be consistent across all elements (Title, Left Buttons, Right Buttons) to ensure synchronization. The standard value is `300f`.

## Implementation Pattern

### 1. Define Animation State

Use `remember(scrollOffset)` to calculate values efficiently.

```kotlin
// Translation: Parallax (moves up slower than scroll)
val scrollTranslationY = remember(scrollOffset) { 
    -(scrollOffset * 0.5f).coerceIn(0f, 200f) 
}

// Alpha: Fade out over 300px of scroll
// CRITICAL: Use 300f divisor to match TitleContainer standard
val scrollAlpha = remember(scrollOffset) {
     (1f - (scrollOffset / 300f)).coerceIn(0f, 1f)
}
```

### 2. Apply to Modifier

**CRITICAL**: Use `graphicsLayer` for translation to ensure pixel-perfect rendering. DO NOT use `.offset(y = value.dp)` as this interprets pixels as Dp, causing speed mismatches on different density screens.

```kotlin
Box(
    modifier = modifier
        .graphicsLayer {
            translationY = scrollTranslationY // Pixels
            alpha = scrollAlpha
        }
) {
    // Content (Icon, Button, Title)
}
```

### 3. Separation of Concerns (Left Actions)

If an element has a static offset (e.g., sliding entry animation), separate it from the dynamic scroll translation.

```kotlin
Box(
    modifier = modifier
        .offset(x = entryOffsetX, y = staticPadding) // Static/Entry positioning
        .graphicsLayer {
            translationY = scrollTranslationY // Dynamic Scroll movement
            alpha = scrollAlpha
        }
)
```

## Checklist for Implementation

- [ ] **Divisor Check**: Is `fadeDistance` set to `300f` (or consistent shared constant)?
- [ ] **Unit Check**: Is `translationY` applied in `graphicsLayer` (pixels) and NOT `.offset(y = x.dp)`?
- [ ] **Consistency**: Do Left Actions, Right Actions, and Title all use the exact same formulas?
