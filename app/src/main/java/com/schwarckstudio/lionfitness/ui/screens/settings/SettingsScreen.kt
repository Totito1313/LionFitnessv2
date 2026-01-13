package com.schwarckstudio.lionfitness.ui.screens.settings

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Spacing

@Composable
fun SettingsScreen(
    onNavigateToGetStarted: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    // Map internal values to display labels
    val languageLabel = if (state.language == "es") "Español" else "English"
    val themeLabel = when (state.themeMode) {
        "light" -> if (state.language == "es") "Claro" else "Light"
        "dark" -> if (state.language == "es") "Oscuro" else "Dark"
        else -> if (state.language == "es") "Sistema" else "System"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background)
            .verticalScroll(scrollState)
            .padding(bottom = 100.dp) // Space for NavBar
    ) {
        // App Title / Header is handled by TopBar essentially, but we can add spacing
        Spacer(modifier = Modifier.height(100.dp)) // TopBar padding

        SettingsSection(title = if (state.language == "es") "General" else "General") {
            // Language Selector
            SettingsDropdownItem(
                title = if (state.language == "es") "Idioma" else "Language",
                currentValue = languageLabel,
                options = listOf("Español", "English"),
                onOptionSelected = {
                    val code = if (it == "Español") "es" else "en"
                    viewModel.updateLanguage(code)
                }
            )

            HorizontalDivider(color = LionTheme.colors.InactiveColor.copy(alpha = 0.2f))

            // Theme Selector
            SettingsDropdownItem(
                title = if (state.language == "es") "Tema" else "Theme",
                currentValue = themeLabel,
                options = if (state.language == "es") 
                    listOf("Sistema", "Claro", "Oscuro") 
                else 
                    listOf("System", "Light", "Dark"),
                onOptionSelected = { label ->
                    val mode = when(label) {
                        "Claro", "Light" -> "light"
                        "Oscuro", "Dark" -> "dark"
                        else -> "system"
                    }
                    viewModel.updateThemeMode(mode)
                }
            )

            HorizontalDivider(color = LionTheme.colors.InactiveColor.copy(alpha = 0.2f))

            // Font Selector
            SettingsDropdownItem(
                title = if (state.language == "es") "Fuente de Títulos" else "Title Font",
                currentValue = state.titleFont,
                options = listOf("Anton", "Bebas Neue", "Barlow", "Quicksand"),
                onOptionSelected = { fontName ->
                    viewModel.updateTitleFont(fontName)
                }
            )

            HorizontalDivider(color = LionTheme.colors.InactiveColor.copy(alpha = 0.2f))

            // Body Font
            SettingsDropdownItem(
                title = if (state.language == "es") "Fuente de Cuerpo" else "Body Font",
                currentValue = state.bodyFont,
                options = listOf("One UI Sans", "Quicksand"),
                onOptionSelected = { fontName ->
                    viewModel.updateBodyFont(fontName)
                }
            )
        }

        Spacer(modifier = Modifier.height(Spacing.sectionGap))
        
        // This line was added as per instruction, but it's likely a typo and should be a Spacer.
        // SettingsSwitchItem requires 'checked' and 'onCheckedChange' parameters.
        // It's placed here to match the instruction's context.
        Spacer(modifier = Modifier.height(Spacing.sectionGap))

        SettingsSection(title = if (state.language == "es") "Entrenamiento" else "Training") {
            // Unit System
            SettingsDropdownItem(
                title = if (state.language == "es") "Unidades" else "Units",
                currentValue = if (state.unitSystem == "metric") 
                    (if (state.language == "es") "Métrico (kg/cm)" else "Metric (kg/cm)")
                else 
                    (if (state.language == "es") "Imperial (lb/in)" else "Imperial (lb/in)"),
                options = listOf(
                    if (state.language == "es") "Métrico (kg/cm)" else "Metric (kg/cm)",
                    if (state.language == "es") "Imperial (lb/in)" else "Imperial (lb/in)"
                ),
                onOptionSelected = {
                    val sys = if (it.contains("Metric") || it.contains("Métrico")) "metric" else "imperial"
                    viewModel.updateUnitSystem(sys)
                }
            )

            HorizontalDivider(color = LionTheme.colors.InactiveColor.copy(alpha = 0.2f))

            // Keep Screen On
            SettingsSwitchItem(
                title = if (state.language == "es") "Mantener pantalla encendida" else "Keep screen on",
                description = if (state.language == "es") "Durante el entrenamiento" else "During workout",
                checked = state.keepScreenOn,
                onCheckedChange = viewModel::updateKeepScreenOn
            )

            HorizontalDivider(color = LionTheme.colors.InactiveColor.copy(alpha = 0.2f))

            // Sound Effects
            SettingsSwitchItem(
                title = if (state.language == "es") "Efectos de sonido" else "Sound effects",
                checked = state.soundEffects,
                onCheckedChange = viewModel::updateSoundEffects
            )

            HorizontalDivider(color = LionTheme.colors.InactiveColor.copy(alpha = 0.2f))
            
            // Haptic Feedback
            SettingsSwitchItem(
                title = if (state.language == "es") "Vibración" else "Haptic feedback",
                checked = state.hapticFeedback,
                onCheckedChange = viewModel::updateHapticFeedback
            )
        }

        Spacer(modifier = Modifier.height(Spacing.sectionGap))

        SettingsSection(title = if (state.language == "es") "Cuenta" else "Account") {
            // Onboarding Link (Temporary for testing)
            SettingsActionItem(
                title = "Onboarding (Test)",
                onClick = onNavigateToGetStarted
            )

            HorizontalDivider(color = LionTheme.colors.InactiveColor.copy(alpha = 0.2f))

            // Logout
            SettingsActionItem(
                title = if (state.language == "es") "Cerrar Sesión" else "Log Out",
                onClick = { 
                    viewModel.logout {
                        onLoggedOut() 
                    }
                }
            )
        }
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = Spacing.screenHorizontal)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = LionTheme.colors.TextPrimary,
            modifier = Modifier.padding(bottom = Spacing.sm)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(LionTheme.colors.Surface)
        ) {
            content()
        }
    }
}

@Composable
fun SettingsActionItem(
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyMedium, color = LionTheme.colors.TextPrimary)
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = LionTheme.colors.TextSecondary,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
fun SettingsSwitchItem(
    title: String,
    description: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = LionTheme.colors.TextPrimary)
            if (description != null) {
                Text(text = description, style = MaterialTheme.typography.labelMedium, color = LionTheme.colors.TextSecondary)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = LionTheme.colors.OnPrimary,
                checkedTrackColor = LionTheme.colors.Primary,
                uncheckedThumbColor = LionTheme.colors.TextSecondary,
                uncheckedTrackColor = LionTheme.colors.InactiveColor.copy(alpha = 0.3f)
            )
        )
    }
}

@Composable
fun SettingsDropdownItem(
    title: String,
    currentValue: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = LionTheme.colors.TextPrimary)
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = currentValue,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LionTheme.colors.TextSecondary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = null,
                    tint = LionTheme.colors.TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(LionTheme.colors.Surface)
                .width(200.dp) // Optional width
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { 
                        Text(
                            text = option, 
                            color = if (option == currentValue) LionTheme.colors.Primary else LionTheme.colors.TextPrimary,
                            fontWeight = if (option == currentValue) FontWeight.Bold else FontWeight.Normal
                        ) 
                    },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    },
                    trailingIcon = if (option == currentValue) {
                        { Icon(Icons.Default.Check, null, tint = LionTheme.colors.Primary) }
                    } else null
                )
            }
        }
    }
}

