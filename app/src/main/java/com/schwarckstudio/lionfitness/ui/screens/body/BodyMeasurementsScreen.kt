package com.schwarckstudio.lionfitness.ui.screens.body

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.data.manager.Feature
import com.schwarckstudio.lionfitness.data.manager.SubscriptionManager
import com.schwarckstudio.lionfitness.ui.components.PremiumLock
import com.schwarckstudio.lionfitness.ui.components.body.AddMeasurementCard
import com.schwarckstudio.lionfitness.ui.components.body.MeasurementCard
import com.schwarckstudio.lionfitness.ui.components.body.MeasurementData
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionFitnessTheme
import com.schwarckstudio.lionfitness.ui.theme.LionTypography
import com.schwarckstudio.lionfitness.ui.theme.Spacing

/**
 * Body Measurements Screen
 * Track body measurements and composition
 */
@Composable
fun BodyMeasurementsScreen(
    modifier: Modifier = Modifier
) {
    val measurements = remember { generateSampleMeasurements() }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LionTheme.colors.Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.screenHorizontal)
        ) {

            
            // Spacer for TopBar
            Spacer(modifier = Modifier.height(100.dp))

            Spacer(modifier = Modifier.height(Spacing.lg))
            
            // Main measurements
            Text(
                text = "Medidas Principales",
                style = LionTypography.headlineMedium,
                color = LionTheme.colors.TextPrimary
            )
            Spacer(modifier = Modifier.height(Spacing.md))
            
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                // Weight is always visible
                measurements.find { it.name == "Peso" }?.let {
                    MeasurementCard(measurement = it)
                }
                
                // Advanced metrics protected by Gatekeeper
                val authorized = SubscriptionManager.canAccess(Feature.ADVANCED_CHARTS)
                
                if (authorized) {
                    measurements.filter { it.name in listOf("Grasa Corporal", "Masa Muscular") }
                        .forEach { measurement ->
                            MeasurementCard(measurement = measurement)
                        }
                } else {
                    PremiumLock(
                        text = "Desbloquea métricas avanzadas (Grasa, Músculo) con PRO",
                        modifier = Modifier.height(140.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(Spacing.sectionGap))
            
            // Circumferences
            Text(
                text = "Circunferencias",
                style = LionTypography.headlineMedium,
                color = LionTheme.colors.TextPrimary
            )
            Spacer(modifier = Modifier.height(Spacing.md))
            
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    MeasurementCard(
                        measurement = measurements.find { it.name == "Pecho" }!!,
                        modifier = Modifier.weight(1f)
                    )
                    MeasurementCard(
                        measurement = measurements.find { it.name == "Cintura" }!!,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    MeasurementCard(
                        measurement = measurements.find { it.name == "Brazo" }!!,
                        modifier = Modifier.weight(1f)
                    )
                    MeasurementCard(
                        measurement = measurements.find { it.name == "Muslo" }!!,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(Spacing.lg))
            
            AddMeasurementCard(
                title = "Agregar nueva medida",
                onClick = {}
            )
            
            // Bottom padding for navbar
            Spacer(modifier = Modifier.height(Spacing.massive + Spacing.xxxl + Spacing.lg))
        }
    }
}

private fun generateSampleMeasurements(): List<MeasurementData> {
    return listOf(
        MeasurementData(
            name = "Peso",
            value = 70.5f,
            unit = "kg",
            previousValue = 71.2f,
            lastUpdated = "Actualizado hoy"
        ),
        MeasurementData(
            name = "Grasa Corporal",
            value = 15.2f,
            unit = "%",
            previousValue = 15.8f,
            lastUpdated = "Hace 3 días"
        ),
        MeasurementData(
            name = "Masa Muscular",
            value = 32.5f,
            unit = "kg",
            previousValue = 32.1f,
            lastUpdated = "Hace 3 días"
        ),
        MeasurementData(
            name = "Pecho",
            value = 102f,
            unit = "cm",
            previousValue = 101f,
            lastUpdated = "Hace 1 semana"
        ),
        MeasurementData(
            name = "Cintura",
            value = 82f,
            unit = "cm",
            previousValue = 83.5f,
            lastUpdated = "Hace 1 semana"
        ),
        MeasurementData(
            name = "Brazo",
            value = 38f,
            unit = "cm",
            previousValue = 37.5f,
            lastUpdated = "Hace 1 semana"
        ),
        MeasurementData(
            name = "Muslo",
            value = 58f,
            unit = "cm",
            previousValue = 57f,
            lastUpdated = "Hace 1 semana"
        )
    )
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun PreviewBodyMeasurementsScreen() {
    LionFitnessTheme {
        BodyMeasurementsScreen()
    }
}
