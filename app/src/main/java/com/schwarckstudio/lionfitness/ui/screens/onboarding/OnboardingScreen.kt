package com.schwarckstudio.lionfitness.ui.screens.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.schwarckstudio.lionfitness.ui.theme.Spacing
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import coil.compose.rememberAsyncImagePainter
import java.io.File
// Assuming we can load SVGs from files or assets if not generated. 
// For now using pure Compose construction or coil for file paths if absolute.

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var currentStep by remember { mutableStateOf(0) } // 0: Gender, 1: Stats, 2: Goal
    
    val totalSteps = 3
    
    // Progress Bar
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Top Bar Custom
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (currentStep > 0) {
                IconButton(onClick = { currentStep-- }) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                }
            } else {
                Spacer(modifier = Modifier.size(48.dp)) // Placeholder
            }
            
            // Segmented Progress
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = Spacing.md),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(totalSteps) { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (index <= currentStep) Color.Black else Color.LightGray.copy(alpha = 0.5f)
                            )
                    )
                }
            }
            
            Spacer(modifier = Modifier.size(48.dp))
        }
        
        // Content
        AnimatedContent(
            targetState = currentStep,
            transitionSpec = {
                if (targetState > initialState) {
                    slideInHorizontally { width -> width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> -width } + fadeOut()
                } else {
                    slideInHorizontally { width -> -width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> width } + fadeOut()
                }
            },
            modifier = Modifier.weight(1f)
        ) { step ->
            when (step) {
                0 -> GenderStep(
                    selectedGender = state.gender,
                    onSelect = { 
                        viewModel.onGenderSelected(it)
                    },
                    onContinue = { currentStep++ }
                )
                1 -> StatsStep(
                    age = state.age,
                    weight = state.weight,
                    height = state.height,
                    onAgeChange = viewModel::onAgeChanged,
                    onWeightChange = viewModel::onWeightChanged,
                    onHeightChange = viewModel::onHeightChanged,
                    onContinue = { currentStep++ }
                )
                2 -> GoalStep(
                    selectedGoal = state.goal,
                    onSelect = viewModel::onGoalSelected,
                    onFinish = {
                        viewModel.submitData {
                            onFinished()
                        }
                    },
                    isLoading = state.isLoading
                )
            }
        }
    }
}

@Composable
fun GenderStep(
    selectedGender: String?,
    onSelect: (String) -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Cuéntanos sobre ti",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Para personalizar tu experiencia, necesitamos conocer tu género.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Spacing.sm, bottom = Spacing.xl)
        )

        val genders = listOf("Hombre", "Mujer", "Otro")
        
        genders.forEach { gender ->
            val isSelected = selectedGender == gender
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Spacing.sm)
                    .height(80.dp)
                    .border(
                        width = if (isSelected) 2.dp else 0.dp,
                        color = if (isSelected) Color.Black else Color.Transparent,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable { onSelect(gender) }
            ) {
                Row(
                   modifier = Modifier.fillMaxSize().padding(horizontal = Spacing.lg),
                   verticalAlignment = Alignment.CenterVertically 
                ) {
                    // Start Icon (Circle placeholder with color)
                    val (iconColor, iconText) = when(gender) {
                        "Hombre" -> Color(0xFFE3F2FD) to "H" // Light Blue
                        "Mujer" -> Color(0xFFFCE4EC) to "M" // Light Pink
                        else -> Color(0xFFF3E5F5) to "O" // Light Purple
                    }
                    
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(iconColor),
                        contentAlignment = Alignment.Center
                    ) {
                        // We will use the profile.svg tintable here ideally
                         // For now just text letter or generic icon
                         // Loading profile.svg from local file is tricky in Compose purely.
                         // Using a simple Canvas drawing for "User"
                         Icon(
                             imageVector = androidx.compose.material.icons.Icons.Default.Person,
                             contentDescription = gender,
                             tint = when(gender) {
                                 "Hombre" -> Color(0xFF2196F3) 
                                 "Mujer" -> Color(0xFFE91E63) 
                                 else -> Color(0xFF9C27B0)
                             }
                         )
                    }
                    
                    Spacer(modifier = Modifier.width(Spacing.md))
                    
                    Text(
                        text = gender,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    
                    if (isSelected) {
                        Icon(
                             imageVector = Icons.Default.CheckCircle,
                             contentDescription = "Selected",
                             tint = Color.Black
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        Button(
            onClick = onContinue,
            enabled = selectedGender != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                disabledContainerColor = Color.Gray
            )
        ) {
            Text("Continuar", color = Color.White)
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.White)
        }
    }
}

@Composable
fun StatsStep(
    age: String,
    weight: String,
    height: String,
    onAgeChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Medidas Corporales",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Esto nos ayuda a calcular tus necesidades calóricas.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Spacing.sm, bottom = Spacing.xl)
        )

        // Age Card
        Card(
             colors = CardDefaults.cardColors(containerColor = Color.White),
             shape = RoundedCornerShape(20.dp),
             modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.md)
        ) {
            Column(modifier = Modifier.padding(Spacing.lg)) {
                Text("EDAD", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                TextField(
                    value = age,
                    onValueChange = { if (it.length <= 3 && it.all { char -> char.isDigit() }) onAgeChange(it) },
                    placeholder = { Text("25", color = Color.LightGray, fontSize = 32.sp) },
                    textStyle = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            // Weight Card
            Card(
                 colors = CardDefaults.cardColors(containerColor = Color.White),
                 shape = RoundedCornerShape(20.dp),
                 modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(Spacing.lg)) {
                     Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("PESO (KG)", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        // TODO: Add Weight Icon here
                    }
                    TextField(
                        value = weight,
                        onValueChange = { if (it.length <= 5) onWeightChange(it) }, // simple validation
                        placeholder = { Text("70", color = Color.LightGray, fontSize = 32.sp) },
                        textStyle = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            
            // Height Card
            Card(
                 colors = CardDefaults.cardColors(containerColor = Color.White),
                 shape = RoundedCornerShape(20.dp),
                 modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(Spacing.lg)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("ALTURA (CM)", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        // TODO: Add Ruler Icon here
                    }
                    TextField(
                        value = height,
                        onValueChange = { if (it.length <= 3 && it.all { char -> char.isDigit() }) onHeightChange(it) },
                        placeholder = { Text("175", color = Color.LightGray, fontSize = 32.sp) },
                        textStyle = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        Button(
            onClick = onContinue,
            enabled = age.isNotEmpty() && weight.isNotEmpty() && height.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                disabledContainerColor = Color.Gray // Change to Gray/LightGray per design
            )
        ) {
            Text("Continuar", color = Color.White)
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.White)
        }
    }
}

@Composable
fun GoalStep(
    selectedGoal: String?,
    onSelect: (String) -> Unit,
    onFinish: () -> Unit,
    isLoading: Boolean
) {
     Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Tu Objetivo Principal",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Selecciona qué es lo que más te interesa lograr.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Spacing.sm, bottom = Spacing.xl)
        )

        val goals = listOf(
            Triple("Perder Peso", "Quemar grasa y tonificar", "🔥"),
            Triple("Ganar Músculo", "Aumentar fuerza y volumen", "💪"),
            Triple("Mantenerse en Forma", "Mejorar resistencia y salud", "🏃")
        )
        
        goals.forEach { (goal, desc, emoji) ->
            val isSelected = selectedGoal == goal
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = Spacing.sm)
                    .height(90.dp) // Taller for description
                    .border(
                        width = if (isSelected) 2.dp else 0.dp,
                        color = if (isSelected) Color.Black else Color.Transparent,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable { onSelect(goal) }
            ) {
                Row(
                   modifier = Modifier.fillMaxSize().padding(horizontal = Spacing.lg),
                   verticalAlignment = Alignment.CenterVertically 
                ) {
                    Text(emoji, fontSize = 28.sp)
                    
                    Spacer(modifier = Modifier.width(Spacing.md))
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = goal,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                         Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                    
                    if (isSelected) {
                        Icon(
                             imageVector = Icons.Default.CheckCircle,
                             contentDescription = "Selected",
                             tint = Color.Black
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        Button(
            onClick = onFinish,
            enabled = selectedGoal != null && !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                disabledContainerColor = Color.Gray
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Finalizar", color = Color.White)
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.White)
            }
        }
    }
}
