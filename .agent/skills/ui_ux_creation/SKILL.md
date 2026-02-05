---
name: UI/UX Creation
description: Guidelines for creating UI components, screens, and animations in LionFitness. Contains specific code presets for Glassmorphism, Haze, Custom Charts, Animations, and TabBars.
---

# UI/UX Creation Skill for LionFitness

You are the Lead UI/UX Engineer. Your goal is to build premium, "alive" interfaces using Jetpack Compose. You must strictly follow the custom design system (LionTheme) and use specific internal components over standard Material ones.

## 1. Fundamental Design Rules

### Theme & Colors
- **Source**: Always use `LionTheme`.
- **Colors**: Access via `LionTheme.colors` (e.g., `LionTheme.colors.Background`, `LionTheme.colors.AccentBlue`).
- **Forbidden**: **NEVER** use hardcoded Hex codes or standard `Color.Red`/`Color.Blue`.
- **Dark Mode**: Ensure all colors work in both Light and Dark modes (using tokens).

### Typography
- **Headlines**: Use `LionTheme.typography.displayLarge` (Anton font) for big impact.
- **Body**: Use `LionTheme.typography.bodyMedium` (One UI Sans) for readability.

### Icons (The "Nanobanana" Workflow)
- **Source**: Custom SVG paths defined in `SamsungIcons.kt`.
- **Usage**: `Icon(imageVector = SamsungIcons.MyIcon, ...)`
- **Forbidden**: Do **NOT** use `Icons.Filled` or `Icons.Outlined` from the Material library.
- **Naming**: PascalCase matching visual metaphor (e.g., `WeightScale`, `EnergyScore`).

## 2. Core Mechanics (Mandatory Modifiers)

You must apply these modifiers to specific elements to maintain the "Lion" feel.

### A. Interaction (Bounce Click)
Apply to ALL clickable elements (Cards, Buttons, Icons).

```kotlin
fun Modifier.bounceClick(onClick: () -> Unit, scaleDown: Float = 0.90f): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) scaleDown else 1f, label = "bounce")
    
    this.graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
}
```

### B. Elevation (Advanced Shadow)
Apply to ALL floating elements (Cards, Floating Pills, Dialogs). Standard elevation is forbidden.

```kotlin
fun Modifier.advancedShadow(
    color: Color = LionTheme.colors.ShadowColor,
    alpha: Float = 0.2f,
    cornersRadius: Dp = 25.dp,
    shadowBlurRadius: Dp = 25.dp,
    offsetY: Dp = 4.dp
): Modifier {
    return this.drawBehind {
        drawIntoCanvas {
            val paint = Paint()
            val frameworkPaint = paint.asFrameworkPaint()
            frameworkPaint.color = color.copy(alpha = 0f).toArgb()
            frameworkPaint.setShadowLayer(shadowBlurRadius.toPx(), 0f, offsetY.toPx(), color.copy(alpha = alpha).toArgb())
            it.drawRoundRect(0f, 0f, size.width, size.height, cornersRadius.toPx(), cornersRadius.toPx(), paint)
        }
    }
}
```

## 3. Glassmorphism & Haze Implementation

LionFitness uses `dev.chrisbanes.haze` for real-time blurring.

### The Glass Container Pattern
Use this structure for TopBars, BottomBars, and floating panels.

```kotlin
Box(
    modifier = Modifier
        .clip(RoundedCornerShape(25.dp))
        // Haze applied conditionally
        .then(if (hazeState != null) Modifier.hazeChild(state = hazeState, style = HazeStyle(blurRadius = 30.dp, tint = null)) else Modifier)
        .background(LionTheme.colors.fondoMenus.copy(alpha = 0.5f)) // Fallback
        .border(1.dp, LionTheme.colors.CardBorder.copy(alpha = 0.1f), RoundedCornerShape(25.dp))
) {
    // Content here
}
```

## 4. Component Presets (UI Library)

### A. Floating Page Tabs (The "Pill" TabBar)
Use this exact preset for page navigation (e.g., Statistics, Routine Details). It must sit on top of content with a blur effect.

```kotlin
@Composable
fun LionFloatingTabBar(
    selectedTab: Int,
    tabs: List<String>,
    onTabSelected: (Int) -> Unit,
    hazeState: HazeState? = null
) {
    val isBlurEnabled = LionTheme.blurEnabled
    val bgAlpha = if (isBlurEnabled) 0.5f else 1f

    TabRow(
        selectedTabIndex = selectedTab,
        containerColor = Color.Transparent, // Color handled by background modifier for blur support
        contentColor = LionTheme.colors.TextPrimary,
        divider = {},
        indicator = { tabPositions ->
            Box(
                modifier = Modifier
                    .tabIndicatorOffset(tabPositions[selectedTab])
                    .fillMaxSize()
                    .padding(5.dp)
                    .background(Color.Black, CircleShape)
                    .zIndex(0f)
            )
        },
        modifier = Modifier
            .padding(horizontal = Spacing.screenHorizontal)
            .fillMaxWidth()
            .height(50.dp)
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                spotColor = LionTheme.colors.ShadowColor.copy(alpha = 0.1f)
            )
            .clip(CircleShape)
            .then(
                if (isBlurEnabled) {
                    Modifier.hazeChild(
                        state = hazeState,
                        style = HazeStyle(
                            backgroundColor = LionTheme.colors.fondoMenus,
                            blurRadius = 50.dp,
                            tint = null
                        )
                    )
                } else Modifier
            )
            .background(LionTheme.colors.fondoMenus.copy(alpha = bgAlpha))
    ) {
        tabs.forEachIndexed { index, title ->
            val isSelected = selectedTab == index
            Tab(
                selected = isSelected,
                onClick = { onTabSelected(index) },
                modifier = Modifier
                    .zIndex(1f)
                    .clip(CircleShape),
                text = {
                    Text(
                        text = title,
                        style = LionTypography.labelLarge,
                        color = if (isSelected) Color.White else Color.Gray
                    )
                }
            )
        }
    }
}
```

### B. Primary Action Button (Floating Pill)
Used for "Save", "Start Workout", or main CTAs.

```kotlin
@Composable
fun LionPrimaryButton(text: String, onClick: () -> Unit, hazeState: HazeState? = null) {
    Box(
        modifier = Modifier
            .advancedShadow(color = LionTheme.colors.AccentBlue, alpha = 0.3f)
            .bounceClick(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(25.dp))
                .then(if (hazeState != null) Modifier.hazeChild(state = hazeState) else Modifier)
                .background(LionTheme.colors.AccentBlue.copy(alpha = 0.15f))
                .border(1.dp, LionTheme.colors.AccentBlue.copy(alpha = 0.3f), RoundedCornerShape(25.dp))
                .padding(horizontal = 24.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text, 
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = LionTheme.colors.AccentBlue
            )
        }
    }
}
```

### C. Standard Data Card
Used for listing Workouts, Routines, or History.

```kotlin
@Composable
fun LionDataCard(title: String, subtitle: String, imageUrl: String? = null, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(LionTheme.colors.CardBackground)
            .clickable(onClick = onClick)
    ) {
        if (imageUrl != null) AsyncImage(model = imageUrl, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        
        // Gradient for text readability
        Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(colors = listOf(Color.Transparent, Color.Black.copy(0.8f)))))
        
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(20.dp)) {
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.8f))
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
    }
}
```

### D. Custom Dropdown Menu
**Never** use the default Material Dropdown. Use `LionDropDownMenu`.

```kotlin
LionDropDownMenu(
    expanded = expanded,
    onDismissRequest = { expanded = false },
    modifier = Modifier.background(LionTheme.colors.SurfaceVariant, RoundedCornerShape(26.dp))
) {
    // Items
    LionDropdownMenuItem(
        text = "Option",
        icon = SamsungIcons.EditOutline,
        onClick = { /*...*/ }
    )
}
```

## 5. Data Visualization (Canvas Only)

**Strict Rule**: Do **NOT** use external charting libraries (like MPAndroidChart). Use `Canvas`.

### A. Radar Chart (Spider Web)
Use for "Muscle Split" or "Skills".

```kotlin
// Polar coordinate logic
val angleStep = (2 * PI / data.size).toFloat()
data.forEachIndexed { index, point ->
    val angle = -PI.toFloat() / 2 + index * angleStep
    val r = radius * point.value.coerceIn(0f, 1f)
    val x = center.x + r * cos(angle)
    val y = center.y + r * sin(angle)
    if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
}
path.close()
// Draw with Stroke (Primary) and Fill (Primary + Alpha 0.3)
```

### B. Smooth Line Chart (Bezier)
Use for "Weight Progress" or "Volume History".

```kotlin
// Cubic Bezier Smoothing
val controlX1 = prevX + (x - prevX) / 2
val controlX2 = prevX + (x - prevX) / 2
path.cubicTo(controlX1, prevY, controlX2, y, x, y)
// Always add a vertical gradient fill below the line
```

## 6. Structure & Workflow

### TopBar Architecture

> [!IMPORTANT]
> The TopBar state is managed globally via `LocalTopBarState.current`. Screens configure their TopBar using the `ConfigureTopBar` composable.

#### Using ConfigureTopBar

All screens that need a custom TopBar must use `ConfigureTopBar`:

```kotlin
com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar(
    variant = TopBarVariant.Detail,  // or .Standard, .Home, .Training
    title = "Detalles",
    subtitle = "Optional subtitle",
    onBackClick = { navigator.back() },
    enabled = isActive  // CRITICAL for AnimatedContent transitions
)
```

#### The `isActive` Pattern (Race Condition Prevention)

> [!CAUTION]
> During `AnimatedContent` transitions, both the entering AND exiting screens are in the composition tree simultaneously. Without the `isActive` flag, the exiting screen's `SideEffect` can overwrite the TopBar state.

**For Detail Screens:**

1. **Add `isActive` parameter** to the screen composable:
```kotlin
@Composable
fun MyDetailScreen(
    itemId: String,
    isActive: Boolean = true,  // Add this parameter
    viewModel: MyViewModel = hiltViewModel()
) {
    // ...
    ConfigureTopBar(
        variant = TopBarVariant.Detail,
        title = "Detalles",
        subtitle = item?.name,
        onBackClick = { navigator.back() },
        enabled = isActive  // Pass the flag here
    )
}
```

2. **Pass `isActive` from NavHost:**
```kotlin
// In LionFitnessNavHost.kt, inside AnimatedContent { target -> ... }
is Screen.MyDetail -> MyDetailScreen(
    itemId = target.itemId,
    isActive = (target == currentScreen)  // Only true for the target screen
)
```

**For List Screens with SideEffect:**

If a screen updates the TopBar via `SideEffect` (like `ExercisesScreen`), wrap the update:

```kotlin
SideEffect {
    if (isActive) {
        topBarState.update(
            variant = TopBarVariant.Standard,
            title = "Mi Pantalla",
            // ... other params
        )
    }
}
```

#### TopBar Variants

| Variant | Usage | Features |
|---------|-------|----------|
| `Home` | Main home screen | User greeting, profile picture |
| `Standard` | List screens | Title, search, filter buttons |
| `Detail` | Detail screens | Back button, title, subtitle |
| `Training` | Active workout | Timer, heart rate display |

### Screen Creation Checklist

When creating a new screen:

- [ ] Add `isActive: Boolean = true` parameter if screen uses `ConfigureTopBar`
- [ ] Pass `enabled = isActive` to `ConfigureTopBar`
- [ ] Update `LionFitnessNavHost.kt` to pass `isActive = (target == currentScreen)`
- [ ] Use `LocalNavigator.current` for navigation (not navController)
- [ ] Apply `LionTheme.colors` for all colors
- [ ] Use `SamsungIcons` for icons
- [ ] Apply `bounceClick` modifier to clickable elements
- [ ] Apply `advancedShadow` to floating elements

### Figma Implementation Strategy
1.  **Analyze**: Check layers and auto-layout.
2.  **Adapt**: Map Figma hex codes to `LionTheme.colors` tokens.
3.  **Reference**: Use the Figma export as visual truth for spacing/padding (usually multiples of 4dp or 8dp).