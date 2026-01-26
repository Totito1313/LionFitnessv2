---
name: TabBar Creation & Consistency
description: Standards and patterns for creating animated TabBars in LionFitness using BiasAlignment.
---

# TabBar Creation & Consistency

To ensure a cohesive and premium user experience across LionFitness, all TabBars should follow the "Sliding Pill" animation pattern. This pattern uses `BiasAlignment` to smoothly animate the selection indicator, avoiding the complexity of `TabRow`'s `indicatorOffset` for simple pill layouts.

## The "Sliding Pill" Pattern

### Core Concept

Instead of calculating absolute offsets, we use a `Box` container and align the indicator using `BiasAlignment(horizontalBias, verticalBias)`.

-   **Horizontal Bias**: Ranges from `-1f` (start) to `1f` (end).
-   **Formula**: `Bias = (Index / (TotalTabs - 1)) * 2 - 1`
    -   Example (3 Tabs):
        -   Tab 0: `-1f` (Start)
        -   Tab 1: `0f` (Center)
        -   Tab 2: `1f` (End)

### Implementation Template

```kotlin
@Composable
fun StandardTabBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    tabs: List<String>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(LionTheme.colors.Background, CircleShape) // Container Background
            .padding(4.dp) // Padding between container border and indicator
            .height(IntrinsicSize.Min)
    ) {
        val totalTabs = tabs.size
        
        // 1. Animate Bias
        val indicatorBias by animateFloatAsState(
            targetValue = if (totalTabs > 1) {
                (selectedTab.toFloat() / (totalTabs - 1)) * 2 - 1
            } else 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "indicatorBias"
        )

        // 2. The Indicator (Sliding Pill)
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(1f / totalTabs) // Width matches one tab
                .align(BiasAlignment(indicatorBias, 0f))
                .shadow(elevation = 2.dp, shape = CircleShape)
                .background(LionTheme.colors.CardBackground, CircleShape) // Indicator Color
        )

        // 3. Tab Items (Overlay)
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, title ->
                val isSelected = selectedTab == index
                
                // Color Animation
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary,
                    label = "textColor"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .clickable { onTabSelected(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = textColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
```

## Visual Guidelines

1.  **Shape**: Always use `CircleShape` (fully rounded corners) for both the container and the indicator.
2.  **Animation**: Use `spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow)` for a playful, organic feel.
3.  **Colors**:
    -   **Container**: `LionTheme.colors.Background` (or `fondoMenus` for floating contexts).
    -   **Indicator**: `LionTheme.colors.CardBackground` (or specific accent color).
    -   **Text**: animate between `TextPrimary` (selected) and `TextSecondary` (unselected).
4.  **Floating vs. Embedded**:
    -   **Embedded**: (Like `WeeklyBalanceCard`) Use a solid background container.
    -   **Floating**: (Like `RoutinesScreen`) Use `hazeChild` blur effects and semi-transparent backgrounds if over content.

## Integration Checklist

-   [ ] Verify `Bias` logic covers the correct number of tabs.
-   [ ] Ensure `fillMaxWidth(1f / count)` matches the layout weight distribution.
-   [ ] Check Dark/Light mode contrast for text and indicator.
-   [ ] Test touch targets (minimum 48dp height recommended, or adequate padding).
