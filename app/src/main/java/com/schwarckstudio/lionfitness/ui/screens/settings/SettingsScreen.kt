package com.schwarckstudio.lionfitness.ui.screens.settings


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.components.common.LionDropDownMenu
import com.schwarckstudio.lionfitness.ui.components.common.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import coil.compose.AsyncImage
import com.schwarckstudio.lionfitness.data.model.UserTier
import androidx.compose.ui.layout.ContentScale

@Composable
fun SettingsScreen(
    onNavigateToGetStarted: () -> Unit,
    onNavigateToLicense: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToTrashBin: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val context = androidx.compose.ui.platform.LocalContext.current

    // Map internal values to display labels
    val languageLabel = if (state.language == "es") stringResource(R.string.settings_language_spanish) else stringResource(R.string.settings_language_english)
    val textLight = stringResource(R.string.settings_light_label)
    val textDark = stringResource(R.string.settings_dark_label)
    val textSystem = stringResource(R.string.settings_system_label)

    val themeLabel = when (state.themeMode) {
        ThemeMode.LIGHT -> textLight
        ThemeMode.DARK -> textDark
        ThemeMode.SYSTEM -> textSystem
    }
    
    val textMetric = stringResource(R.string.settings_metric_detailed)
    val textImperial = stringResource(R.string.settings_imperial_detailed)

    val unitLabel = if (state.unitSystem == UnitSystem.METRIC) textMetric else textImperial

    // Configure the global TopBar
    ConfigureTopBar(
        variant = TopBarVariant.Standard,
        title = stringResource(R.string.settings_title),
        onBackClick = { /* Handle back if needed, or remove if main tab, or use onNavigateUp from navController if available */ }
    )

    Scaffold(
        containerColor = LionTheme.colors.Background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(bottom = 100.dp, top = 70.dp) // Space for NavBar if present
        ) {
            // Profile Section
            ProfileHeader(
                name = state.userName,
                email = state.userEmail,
                tier = state.userTier,
                avatarUrl = state.userProfileUrl,
                onClick = onNavigateToProfile
            )

            Spacer(modifier = Modifier.height(Spacing.sectionGap))

            // General Section
            SettingsSection(title = stringResource(R.string.settings_appearance)) {
                // Language
                SettingsDropdownItem(
                    icon = painterResource(R.drawable.ic_settings_language),
                    title = stringResource(R.string.settings_language),
                    currentValue = languageLabel,
                    options = listOf("Español", "English"),
                    onOptionSelected = {
                        val code = if (it == "Español") "es" else "en"
                        viewModel.updateLanguage(code)
                    }
                )

                HorizontalDivider(color = LionTheme.colors.CardBorder)

                // Theme
                SettingsDropdownItem(
                    icon = painterResource(R.drawable.ic_settings_appearance),
                    title = stringResource(R.string.settings_theme),
                    currentValue = themeLabel,
                    options = listOf(textSystem, textLight, textDark),
                    onOptionSelected = { label ->
                        val mode = when(label) {
                            textLight -> ThemeMode.LIGHT
                            textDark -> ThemeMode.DARK
                            else -> ThemeMode.SYSTEM
                        }
                        viewModel.updateThemeMode(mode)
                    }
                )

                HorizontalDivider(color = LionTheme.colors.InactiveColor.copy(alpha = 0.1f))

                // Title Font
                SettingsDropdownItem(
                    icon = null, // Or a text icon
                    title = stringResource(R.string.settings_font_title),
                    currentValue = state.titleFont,
                    options = listOf("Anton", "Bebas Neue", "Barlow"),
                    onOptionSelected = { viewModel.updateTitleFont(it) }
                )

                HorizontalDivider(color = LionTheme.colors.InactiveColor.copy(alpha = 0.1f))

                // Body Font
                SettingsDropdownItem(
                    icon = null,
                    title = stringResource(R.string.settings_font_body),
                    currentValue = state.bodyFont,
                    options = listOf("One UI Sans", "Quicksand"),
                    onOptionSelected = { viewModel.updateBodyFont(it) }
                )
                
                HorizontalDivider(color = LionTheme.colors.InactiveColor.copy(alpha = 0.1f))

                // Download Resources
                SettingsActionItem(
                    icon = painterResource(R.drawable.ic_settings_appearance), // Using appearance icon as placeholder
                    title = "Descargar recursos (GIFs)",
                    isDownloading = state.isDownloading,
                    progress = state.downloadProgress,
                    downloadCount = state.downloadCount,
                    downloadTotal = state.downloadTotal,
                    onClick = {
                        android.widget.Toast.makeText(context, "Iniciando descarga...", android.widget.Toast.LENGTH_SHORT).show()
                        viewModel.downloadGifs {
                            android.widget.Toast.makeText(context, "Descarga completada", android.widget.Toast.LENGTH_LONG).show()
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(Spacing.sectionGap))

            // Preferences
            SettingsSection(title = stringResource(R.string.settings_notifications)) {
                // Units
                SettingsDropdownItem(
                    icon = painterResource(R.drawable.ic_settings_preferences), // Using preferences icon for units or maybe create a specific one
                    title = stringResource(R.string.settings_units),
                    currentValue = unitLabel,
                    options = listOf(textMetric, textImperial),
                    onOptionSelected = {
                        val sys = if (it == textMetric) UnitSystem.METRIC else UnitSystem.IMPERIAL
                        viewModel.updateUnitSystem(sys)
                    }
                )

                HorizontalDivider(color = LionTheme.colors.InactiveColor.copy(alpha = 0.1f))

                // Notifications
                SettingsSwitchItem(
                    icon = painterResource(R.drawable.ic_settings_notification),
                    title = stringResource(R.string.settings_notifications),
                    checked = state.notificationsEnabled,
                    onCheckedChange = viewModel::updateNotificationsEnabled
                )
                
                HorizontalDivider(color = LionTheme.colors.InactiveColor.copy(alpha = 0.1f))

                // Sound Effects
                SettingsSwitchItem(
                    icon = null, // Or add a sound icon
                    title = stringResource(R.string.settings_sound),
                    checked = state.soundEffects,
                    onCheckedChange = viewModel::updateSoundEffects
                )

                HorizontalDivider(color = LionTheme.colors.InactiveColor.copy(alpha = 0.1f))

                // Haptic Feedback
                SettingsSwitchItem(
                    icon = null, // Or vibration icon
                    title = stringResource(R.string.settings_haptics),
                    checked = state.hapticFeedback,
                    onCheckedChange = viewModel::updateHapticFeedback
                )

                HorizontalDivider(color = LionTheme.colors.InactiveColor.copy(alpha = 0.1f))

                // Keep Screen On
                SettingsSwitchItem(
                    icon = null, // Or screen icon
                    title = stringResource(R.string.settings_keep_screen),
                    checked = state.keepScreenOn,
                    onCheckedChange = viewModel::updateKeepScreenOn
                )
            }

            Spacer(modifier = Modifier.height(Spacing.sectionGap))

            // Support & About
            SettingsSection(title = stringResource(R.string.settings_about)) {
                // Help
                SettingsActionItem(
                    icon = painterResource(R.drawable.ic_settings_help),
                    title = stringResource(R.string.settings_help_action),
                    onClick = { /* Navigate to Help */ }
                )

                HorizontalDivider(color = LionTheme.colors.InactiveColor.copy(alpha = 0.1f))

                // Privacy
                SettingsActionItem(
                    icon = painterResource(R.drawable.ic_settings_privacy),
                    title = stringResource(R.string.settings_privacy),
                    onClick = { /* Navigate to Privacy */ }
                )

                HorizontalDivider(color = LionTheme.colors.InactiveColor.copy(alpha = 0.1f))

                // About
                SettingsActionItem(
                    icon = painterResource(R.drawable.ic_settings_about),
                    title = stringResource(R.string.settings_about_app),
                    onClick = onNavigateToLicense
                )
                
                 HorizontalDivider(color = LionTheme.colors.InactiveColor.copy(alpha = 0.1f))

                // Logout
                SettingsActionItem(
                    icon = painterResource(R.drawable.ic_settings_logout),
                    title = stringResource(R.string.settings_logout),
                    titleColor = LionTheme.colors.AccentRed,
                    onClick = { 
                        viewModel.logout {
                            onLoggedOut() 
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(Spacing.sectionGap))

            // Data & Storage
            SettingsSection(title = "Datos y Almacenamiento") {
                // Trash Bin
                SettingsActionItem(
                    icon = null,
                    title = "Papelera",
                    onClick = onNavigateToTrashBin
                )
            }
        }
    }
}

@Composable
fun ProfileHeader(
    name: String,
    email: String,
    tier: UserTier,
    avatarUrl: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.md)
            .clip(RoundedCornerShape(16.dp))
            .background(LionTheme.colors.CardBackground)
            .border(1.dp, LionTheme.colors.CardBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar Placeholder or Image
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(LionTheme.colors.Primary.copy(alpha = 0.1f))
                .border(2.dp, LionTheme.colors.Primary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (avatarUrl != null) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                   painter = painterResource(R.drawable.ic_settings_profile),
                   contentDescription = null,
                   tint = LionTheme.colors.Primary
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = name.ifEmpty { stringResource(R.string.default_user_name) },
                    style = MaterialTheme.typography.titleMedium,
                    color = LionTheme.colors.TextPrimary
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                val badgeColor = when(tier) {
                    UserTier.PRO, UserTier.ELITE -> LionTheme.colors.Primary
                    UserTier.FREE -> LionTheme.colors.InactiveColor
                }
                
                Surface(
                    color = badgeColor,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = tier.name,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = LionTheme.colors.OnPrimary
                    )
                }
            }
            Text(
                text = email,
                style = MaterialTheme.typography.bodySmall,
                color = LionTheme.colors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(
            painter = painterResource(R.drawable.ic_settings_chevron),
            contentDescription = null,
            tint = LionTheme.colors.TextSecondary,
            modifier = Modifier.size(24.dp) // Adjusted size for chevron
        )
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
            style = MaterialTheme.typography.labelLarge, // Appropriately sized section header
            color = LionTheme.colors.TextSecondary,
            modifier = Modifier.padding(bottom = Spacing.xs, start = Spacing.xs)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(LionTheme.colors.CardBackground)
                .border(1.dp, LionTheme.colors.CardBorder, RoundedCornerShape(20.dp))
        ) {
            content()
        }
    }
}

@Composable
fun SettingsActionItem(
    icon: Painter? = null,
    title: String,
    titleColor: Color = LionTheme.colors.TextPrimary,
    isDownloading: Boolean = false,
    progress: Float = 0f,
    downloadCount: Int = 0,
    downloadTotal: Int = 0,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isDownloading, onClick = onClick)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                if (icon != null) {
                    Icon(
                        painter = icon,
                        contentDescription = null,
                        tint = if (titleColor == LionTheme.colors.AccentRed) titleColor else LionTheme.colors.TextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                }
                Text(text = title, style = MaterialTheme.typography.bodyMedium, color = titleColor)
            }
            
            if (!isDownloading) {
                Icon(
                    painter = painterResource(R.drawable.ic_settings_chevron),
                    contentDescription = null,
                    tint = LionTheme.colors.TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (isDownloading) {
            Spacer(modifier = Modifier.height(Spacing.md))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Progreso",
                        style = MaterialTheme.typography.labelSmall,
                        color = LionTheme.colors.TextSecondary
                    )
                    Text(
                        text = "$downloadCount de $downloadTotal",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = LionTheme.colors.TextPrimary
                    )
                }
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = LionTheme.colors.Primary,
                    trackColor = LionTheme.colors.Primary.copy(alpha = 0.2f),
                )
            }
        }
    }
}

@Composable
fun SettingsSwitchItem(
    icon: Painter? = null,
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
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    tint = LionTheme.colors.TextPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
            }
            Column {
                Text(text = title, style = MaterialTheme.typography.bodyMedium, color = LionTheme.colors.TextPrimary)
                if (description != null) {
                    Text(text = description, style = MaterialTheme.typography.labelMedium, color = LionTheme.colors.TextSecondary)
                }
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = LionTheme.colors.OnPrimary,
                checkedTrackColor = LionTheme.colors.Primary,
                uncheckedThumbColor = LionTheme.colors.Surface, // Adjusted for aesthetics
                uncheckedTrackColor = LionTheme.colors.InactiveColor,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
fun SettingsDropdownItem(
    icon: Painter? = null,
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(
                        painter = icon,
                        contentDescription = null,
                        tint = LionTheme.colors.TextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                }
                Text(text = title, style = MaterialTheme.typography.bodyMedium, color = LionTheme.colors.TextPrimary)
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = currentValue,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LionTheme.colors.TextSecondary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Icon(
                    painter = painterResource(R.drawable.ic_settings_chevron),
                    contentDescription = null,
                    tint = LionTheme.colors.TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        LionDropDownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.Transparent)
        ) {
            options.forEach { option ->
                LionDropdownMenuItem(
                    text = option,
                    textColor = if (option == currentValue) LionTheme.colors.Primary else LionTheme.colors.TextPrimary,
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}


