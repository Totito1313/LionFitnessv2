---
description: Design tokens reference for LionFitness theming (colors, spacing, radii, typography)
---

# LionFitness Design Tokens Skill

## Overview

This skill provides the complete design token system used in LionFitness. Always reference these tokens when creating new UI components to ensure consistency with the app's light/dark mode themes.

---

## How to Use

1. **Never hardcode colors** - Always use `LionTheme.colors.*`
2. **Never hardcode spacing** - Always use `LionTheme.spacing.*`
3. **Never hardcode radii** - Always use `LionTheme.radius.*`
4. **Access via CompositionLocal** - Tokens are provided via `LionTheme` object

---

## Color Tokens

### Primary Colors

| Token | Light Mode | Dark Mode | Usage |
|-------|------------|-----------|-------|
| `Primary` | `#FF6B35` | `#FF6B35` | Main accent, CTAs |
| `OnPrimary` | `#FFFFFF` | `#FFFFFF` | Text on Primary |

### Background Colors

| Token | Light Mode | Dark Mode | Usage |
|-------|------------|-----------|-------|
| `Background` | `#F8F9FA` | `#0A0A0A` | Main background |
| `Surface` | `#FFFFFF` | `#1A1A1A` | Cards, sheets |
| `SurfaceVariant` | `#F3F4F6` | `#2A2A2A` | Subtle containers |

### Navigation Colors

| Token | Light Mode | Dark Mode | Usage |
|-------|------------|-----------|-------|
| `NavBackground` | `#FFFFFF` | `#1A1A1A` | Nav bar background |
| `NavActiveItem` | Primary | Primary | Selected nav item |
| `NavInactiveItem` | `#9CA3AF` | `#9CA3AF` | Unselected nav item |
| `ActiveItemBackground` | `#FFF0EB` | `#3D1F10` | Nav item highlight |

### Text Colors

| Token | Light Mode | Dark Mode | Usage |
|-------|------------|-----------|-------|
| `TextPrimary` | `#111827` | `#FFFFFF` | Headings, body |
| `TextSecondary` | `#6B7280` | `#9CA3AF` | Captions, hints |
| `TextOnDark` | `#FFFFFF` | `#FFFFFF` | Text on dark surfaces |

### Accent Colors

| Token | Color | Usage |
|-------|-------|-------|
| `AccentGreen` | `#28A745` | Success, completion |
| `AccentBlue` | `#1E90FF` | Links, info |
| `AccentOrange` | Primary | Warnings, emphasis |
| `AccentPurple` | `#8B5CF6` | Special features |
| `AccentRed` | `#FF3B30` | Errors, destructive |
| `AccentYellow` | `#FFC107` | Warnings |

### HeatMap Colors (Activity Grid)

| Token | Light Mode | Dark Mode |
|-------|------------|-----------|
| `HeatLevel0` | `#EBEDF0` | `#1A1A1A` |
| `HeatLevel1` | `#FFD0BF` | `#662B11` |
| `HeatLevel2` | `#FFB599` | `#993F1A` |
| `HeatLevel3` | `#FF8C66` | `#CC5422` |
| `HeatLevel4` | `#FF6B35` | `#FF6B35` |

### Card & Container Colors

| Token | Light Mode | Dark Mode |
|-------|------------|-----------|
| `CardBackground` | `#FFFFFF` | `#1E1E1E` |
| `CardBorder` | `#E5E7EB` | `#333333` |
| `ExpandedSurface` | `#F0F0F0` | `#2A2A2A` |

### Glassmorphism

| Token | Light Mode | Dark Mode |
|-------|------------|-----------|
| `GlassBackground` | `rgba(255,255,255,0.7)` | `rgba(30,30,30,0.8)` |
| `GlassBackgroundDark` | - | `rgba(0,0,0,0.6)` |

### Other

| Token | Usage |
|-------|-------|
| `Error` | Error states (`#FF3B30`) |
| `Divider` | Separator lines |
| `Disabled` | Disabled elements |
| `Overlay` | Modal overlays |
| `ShadowLight` / `ShadowDark` | Elevation shadows |

---

## Spacing Tokens

Access via `LionTheme.spacing.*`

| Token | Value | Usage |
|-------|-------|-------|
| `xs` | `4.dp` | Minimal gap |
| `sm` | `8.dp` | Tight spacing |
| `md` | `16.dp` | Standard spacing |
| `lg` | `24.dp` | Section spacing |
| `xl` | `32.dp` | Large sections |
| `xxl` | `48.dp` | Page margins |

---

## Radius Tokens

Access via `LionTheme.radius.*`

| Token | Value | Usage |
|-------|-------|-------|
| `xs` | `4.dp` | Subtle rounding |
| `sm` | `8.dp` | Inputs, small cards |
| `md` | `12.dp` | Standard cards |
| `lg` | `16.dp` | Large cards |
| `xl` | `24.dp` | Bottom sheets |
| `full` | `999.dp` | Pills, circular |

---

## Typography

Access via `LionTypography.*` (not inside `LionTheme`)

| Style | Size | Weight | Usage |
|-------|------|--------|-------|
| `displayLarge` | 57sp | Bold | Hero text |
| `displayMedium` | 45sp | Bold | Section titles |
| `displaySmall` | 36sp | Bold | Screen titles |
| `headlineLarge` | 32sp | SemiBold | Large headings |
| `headlineMedium` | 28sp | SemiBold | Medium headings |
| `headlineSmall` | 24sp | SemiBold | Small headings |
| `titleLarge` | 22sp | Medium | Card titles |
| `titleMedium` | 16sp | Medium | Subtitles |
| `titleSmall` | 14sp | Medium | Small titles |
| `bodyLarge` | 16sp | Regular | Main text |
| `bodyMedium` | 14sp | Regular | Secondary text |
| `bodySmall` | 12sp | Regular | Captions |
| `labelLarge` | 14sp | Medium | Button text |
| `labelMedium` | 12sp | Medium | Tags |
| `labelSmall` | 11sp | Medium | Tiny labels |

### Font Families

- **Title:** `Anton` (default) or `Bebas Neue`
- **Body:** `Quicksand` (default) or `Google Sans`

Access via `LionTheme.TitleFontFamily` and `LionTheme.BodyFontFamily`

---

## Elevation Tokens

Access via `LionTheme.elevation.*`

| Token | Value | Usage |
|-------|-------|-------|
| `none` | `0.dp` | Flat |
| `xs` | `2.dp` | Subtle lift |
| `sm` | `4.dp` | Cards |
| `md` | `8.dp` | Dialogs |
| `lg` | `16.dp` | Modals |
| `xl` | `24.dp` | FABs |

---

## Component Sizes

| Token | Value | Usage |
|-------|-------|-------|
| `ComponentSize.buttonHeight` | `56.dp` | Standard buttons |
| `ComponentSize.inputHeight` | `56.dp` | Text fields |
| `ComponentSize.iconButtonSize` | `48.dp` | Icon buttons |
| `ComponentSize.navBarHeight` | `80.dp` | Bottom nav |
| `ComponentSize.topBarHeight` | `64.dp` | Top app bar |

---

## Icon Sizes

| Token | Value | Usage |
|-------|-------|-------|
| `IconSize.xs` | `16.dp` | Inline icons |
| `IconSize.sm` | `20.dp` | Small icons |
| `IconSize.md` | `24.dp` | Standard icons |
| `IconSize.lg` | `32.dp` | Featured icons |
| `IconSize.xl` | `48.dp` | Hero icons |

---

## Code Example

```kotlin
@Composable
fun ExampleComponent() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = LionTheme.colors.CardBackground
        ),
        shape = RoundedCornerShape(LionTheme.radius.md),
        modifier = Modifier
            .fillMaxWidth()
            .padding(LionTheme.spacing.md)
    ) {
        Column(
            modifier = Modifier.padding(LionTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(LionTheme.spacing.sm)
        ) {
            Text(
                text = "Title",
                style = LionTypography.titleLarge,
                color = LionTheme.colors.TextPrimary
            )
            Text(
                text = "Description",
                style = LionTypography.bodyMedium,
                color = LionTheme.colors.TextSecondary
            )
        }
    }
}
```

---

## File References

- Colors: [Colors.kt](file:///c:/Users/Schwa/Desktop/Gym%20APP/LionFitnessAndroid/app/src/main/java/com/schwarckstudio/lionfitness/ui/theme/Colors.kt)
- Theme: [Theme.kt](file:///c:/Users/Schwa/Desktop/Gym%20APP/LionFitnessAndroid/app/src/main/java/com/schwarckstudio/lionfitness/ui/theme/Theme.kt)
- Typography: [Typography.kt](file:///c:/Users/Schwa/Desktop/Gym%20APP/LionFitnessAndroid/app/src/main/java/com/schwarckstudio/lionfitness/ui/theme/Typography.kt)
