package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.schwarckstudio.lionfitness.domain.calculators.PlateCalculator

@Composable
fun PlateCalculatorDialog(
    initialWeight: Double? = null,
    onDismiss: () -> Unit
) {
    var targetWeightText by remember { mutableStateOf(initialWeight?.toString() ?: "") }
    var resultPlates by remember { mutableStateOf<List<Double>>(emptyList()) }
    
    // Auto-calculate if initial weight is present
    LaunchedEffect(targetWeightText) {
        val w = targetWeightText.toDoubleOrNull()
        if (w != null && w > 20.0) {
            resultPlates = PlateCalculator.calculatePlates(w)
        } else {
            resultPlates = emptyList()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Calculadora de Discos",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Input
                OutlinedTextField(
                    value = targetWeightText,
                    onValueChange = { targetWeightText = it },
                    label = { Text("Peso Total (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Visualization
                if (resultPlates.isNotEmpty()) {
                    Text("Por lado (Barra 20kg):", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .background(Color(0xFFEEEEEE), RoundedCornerShape(8.dp)) // Bar background
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center // Center plates
                    ) {
                        // Bar End
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .height(100.dp)
                                .background(Color.Gray)
                        )
                        
                        Spacer(modifier = Modifier.width(4.dp))
                        
                        // Plates
                        resultPlates.forEach { weight ->
                            PlateVisual(weight)
                            Spacer(modifier = Modifier.width(2.dp))
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = resultPlates.joinToString(" + ") { "${it}kg" },
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                } else if (targetWeightText.isNotEmpty()) {
                     Text("Ingresa un peso mayor a 20kg", color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun PlateVisual(weight: Double) {
    val (height, color) = when(weight) {
        25.0 -> 100.dp to Color(0xFFD32F2F) // Red
        20.0 -> 90.dp to Color(0xFF1976D2) // Blue
        15.0 -> 80.dp to Color(0xFFFBC02D) // Yellow
        10.0 -> 70.dp to Color(0xFF388E3C) // Green
        5.0 -> 60.dp to Color.White // White (border)
        2.5 -> 50.dp to Color.Black
        1.25 -> 40.dp to Color.Gray
        else -> 40.dp to Color.Gray
    }
    
    Box(
        modifier = Modifier
            .width(16.dp)
            .height(height)
            .clip(RoundedCornerShape(4.dp))
            .background(color)
            .then(if (weight == 5.0) Modifier.background(Color.Gray) else Modifier) // Border hack
    )
}
