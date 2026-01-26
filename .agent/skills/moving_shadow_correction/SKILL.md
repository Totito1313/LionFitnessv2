---
name: Moving Shadow Correction
description: preventing shadow clipping during animations by inflating layout bounds and applying compensatory offsets.
---

# Moving Shadow Correction

This skill defines a technique to prevent shadows from being clipped (cut off) when an element is animated or moved within a tight container. This is particularly useful for buttons with shadows that need to float or animate near the edges of a container.

## The Problem

When you apply a custom shadow (like `advancedShadow`) to a Box, the shadow draws *outside* the bounds of the Box. If that Box is inside a container that has `clip = true` or is itself a `graphicsLayer`, the shadow will be clipped to the layer bounds.

This is common when animating elements, as `graphicsLayer` creates a new drawing layer which defaults to tight bounds.

## The Solution: Layout Inflation

To fix this, we "inflate" the drawing area of the container using the `layout` modifier, effectively giving the shadow more canvas to draw on without being cut.

### The Pattern

1.  **Define Inflation Amount**: Define a padding large enough to cover the shadow blur radius (e.g., `40.dp`).
2.  **Compensatory Offset**: Move the component in the *opposite* direction of the desired alignment to counteract the inflation.
3.  **Graphic Layer Config**: Explicitly set `clip = false`.
4.  **Layout Inflation**: Use the `.layout {}` modifier to increase the measured size of the component.

### Code Snippet

```kotlin
val shadowPadding = 40.dp // Roughly 1.5x - 2x the shadow radius

Box(
    modifier = modifier
        // 1. Compensatory Offset
        // If aligning TopEnd: Move LEFT (+x) and DOWN (-y) relative to the inflation
        // The logic depends on alignment. For TopEnd matches:
        .offset(x = shadowPadding, y = -shadowPadding) 
        
        // 2. Graphics Layer Config
        .graphicsLayer {
            translationY = scrollTranslationY
            alpha = scrollAlpha
            clip = false // CRITICAL
        }
        
        // 3. Layout Inflation
        .layout { measurable, constraints ->
            val paddingPx = shadowPadding.roundToPx()
            val placeable = measurable.measure(constraints)
            // Increase the layout size by padding on ALL sides
            layout(placeable.width + paddingPx * 2, placeable.height + paddingPx * 2) {
                // Place the content centered/offset within the new larger bounds
                placeable.place(paddingPx, paddingPx)
            }
        }
        
        // 4. Shadow Application (Must be on this outer/inflated layer)
        .advancedShadow(...) 
) {
    // Content
}
```

## Checklist

- [ ] **Inflation Size**: Is `shadowPadding` >= `shadowBlurRadius`?
- [ ] **Offset**: Is the `.offset()` correctly compensating for the added layout size so the element appears in the intended original position?
- [ ] **Clip**: Is `clip = false` set on the `graphicsLayer`?
- [ ] **Order**: Is `advancedShadow` applied *after* the layout inflation modifiers?
