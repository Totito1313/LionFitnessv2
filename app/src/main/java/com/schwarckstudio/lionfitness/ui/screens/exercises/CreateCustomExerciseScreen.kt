package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import androidx.compose.material.icons.filled.Save
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCustomExerciseScreen(
    viewModel: CreateCustomExerciseViewModel = hiltViewModel()
) {
    val navigator = LocalNavigator.current
    val scrollState = rememberScrollState()

    val name by viewModel.name.collectAsState()
    val muscle by viewModel.muscle.collectAsState()
    val equipment by viewModel.equipment.collectAsState()
    val level by viewModel.level.collectAsState()
    val instructions by viewModel.instructions.collectAsState()
    val mediaUri by viewModel.mediaUri.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()


    val isValid = name.isNotBlank() && !isSaving
    


    // Configure Global TopBar
    com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar(
        variant = com.schwarckstudio.lionfitness.ui.components.navigation.TopBarVariant.Edit,
        title = stringResource(R.string.create_exercise_title),
        onBackClick = { navigator.back() },
        rightIconVector = Icons.Filled.Save,
        onActionClick = { 
            if (isValid) {
                viewModel.saveExercise {
                    navigator.back()
                }
            } else {
                 // Optional: Show toast "Completa los campos"
            }
        }
    )
    Spacer(modifier = Modifier.height(70.dp))
    Scaffold(
        containerColor = LionTheme.colors.Background,
         contentWindowInsets = WindowInsets.statusBars // Handle insets properly with transparent nav bar
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Content matches design with correct colors
            
            // 1. Media Picker Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.5f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(LionTheme.colors.CardBackground) // Updated to CardBackground
                    .clickable { 
                        // TODO: Launch Image Picker
                    },
                contentAlignment = Alignment.Center
            ) {
                if (mediaUri != null) {
                    Text("Media Selected (Placeholder)")
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(LionTheme.colors.Background),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AddPhotoAlternate,
                                contentDescription = null,
                                tint = LionTheme.colors.TextSecondary
                            )
                        }
                        Text(
                            stringResource(R.string.create_exercise_add_media),
                            style = LionTypography.bodyMedium,
                            color = LionTheme.colors.TextSecondary
                        )
                    }
                }
            }

            // 2. Name
            CustomTextField(
                label = "NOMBRE",
                value = name,
                onValueChange = viewModel::onNameChange,
                placeholder = "Ej. Press Militar"
            )

            // 3. Muscle 
            CustomDropdownField(
                label = "MÚSCULO PRINCIPAL",
                value = muscle,
                placeholder = "Seleccionar",
                icon = SamsungIcons.EnergyScore,
                options = com.schwarckstudio.lionfitness.data.model.MuscleGroup.entries.map { it.label },
                onOptionSelected = { viewModel.onMuscleChange(it) }
            )

            // 4. Equipment & Level (Row)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    CustomDropdownField(
                        label = "EQUIPO",
                        value = equipment,
                        placeholder = "Seleccionar",
                        icon = SamsungIcons.Bolt,
                        options = listOf("Mancuernas", "Barra", "Máquina", "Peso Corporal", "Cables", "Kettlebell", "Otro"),
                        onOptionSelected = { viewModel.onEquipmentChange(it) }
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    CustomDropdownField(
                        label = "NIVEL",
                        value = level,
                        placeholder = "Seleccionar",
                        icon = SamsungIcons.BodyComposition,
                        options = com.schwarckstudio.lionfitness.data.model.Difficulty.entries.map { it.label },
                        onOptionSelected = { viewModel.onLevelChange(it) }
                    )
                }
            }

            // 5. Instructions
            CustomTextField(
                label = "INSTRUCCIONES",
                value = instructions,
                onValueChange = viewModel::onInstructionsChange,
                placeholder = "Describe paso a paso cómo realizar el ejercicio...",
                singleLine = false,
                minLines = 4,
                trailingIcon = {
                     Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Info",
                        tint = LionTheme.colors.TextSecondary,
                        modifier = Modifier.size(20.dp).padding(end = 12.dp, bottom = 12.dp)
                     )
                }
            )
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun CustomTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean = true,
    minLines: Int = 1,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label.uppercase(),
            style = LionTypography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
            color = LionTheme.colors.TextSecondary,
            modifier = Modifier.padding(start = 4.dp)
        )
        
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = TextStyle(
                color = LionTheme.colors.TextPrimary,
                fontSize = 16.sp,
                fontFamily = LionTypography.bodyMedium.fontFamily
            ),
            singleLine = singleLine,
            minLines = minLines,
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(LionTheme.colors.CardBackground) // Updated to CardBackground
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = if (minLines > 1) Alignment.Top else Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = LionTypography.bodyMedium.copy(color = LionTheme.colors.TextSecondary.copy(alpha = 0.5f))
                            )
                        }
                        innerTextField()
                    }
                    if (trailingIcon != null) {
                        trailingIcon()
                    }
                }
            }
        )
    }
}

@Composable
fun CustomDropdownField(
    label: String,
    value: String,
    placeholder: String = "",
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    options: List<String> = emptyList(),
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label.uppercase(),
            style = LionTypography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
            color = LionTheme.colors.TextSecondary,
            modifier = Modifier.padding(start = 4.dp)
        )
        
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(LionTheme.colors.CardBackground) // Updated to CardBackground
                    .clickable { expanded = true }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (value.isNotEmpty()) value else placeholder,
                    style = LionTypography.bodyMedium.copy(
                        color = if (value.isNotEmpty()) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary.copy(alpha = 0.5f)
                    )
                )
                
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = LionTheme.colors.TextSecondary.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Dropdown Menu
            com.schwarckstudio.lionfitness.ui.components.common.LionDropDownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    com.schwarckstudio.lionfitness.ui.components.common.LionDropdownMenuItem(
                        text = option,
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
