package com.schwarckstudio.lionfitness.ui.components.home

import com.schwarckstudio.lionfitness.ui.theme.LionTheme

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.Locale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.platform.LocalDensity
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import androidx.compose.ui.text.font.FontWeight

// --- COLORES GITHUB LIGHT ---
private val GH_Bg = Color(0xFFFCFCFF) // Nivel 0 (Light Gray) instead of White to match App Background contrast if needed, or stick to provided white
// Use the colors from Componentes/Heatmap.kt
// Use the colors from Componentes/Heatmap.kt
private val GH_Bg_Original @Composable get() = LionTheme.colors.HeatLevel0
private val GH_L1 @Composable get() = LionTheme.colors.HeatLevel1
private val GH_L2 @Composable get() = LionTheme.colors.HeatLevel2
private val GH_L3 @Composable get() = LionTheme.colors.HeatLevel3
private val GH_L4 @Composable get() = LionTheme.colors.HeatLevel4

// --- MODELO DE DATOS COMPATIBLE ---
// Mantenemos el nombre HeatMapDay para compatibilidad con HomeScreen
data class HeatMapDay(
    val date: LocalDate,
    val intensity: Int // 0 a 4
)

// Tipos de columnas para la lógica de visualización
sealed class VisualColumn {
    data class DataColumn(
        val days: Map<DayOfWeek, HeatMapDay>, // Mapa de Lunes a Domingo
        val monthLabel: String? = null
    ) : VisualColumn()

    object SpacerColumn : VisualColumn()
}

@Composable
fun FigmaHeatMap(
    data: List<HeatMapDay> = emptyList(), // Parameter compatible with HomeScreen
    modifier: Modifier = Modifier
) {
    // Si la data viene vacía, generamos mock data como pidió el usuario "mientras usemos informacion Mockup"
    // Pero HomeScreen ya genera mock data.
    // Usaremos la data pasada si existe, sino mock.
    val effectiveData = if (data.isNotEmpty()) data else generateMockData()

    // Procesar datos en columnas visuales
    val visualColumns = remember(effectiveData) { processColumns(effectiveData) }
    
    val context = LocalContext.current
    // Configuración visual
    val cellSize = 12.dp
    val cellSpacing = 3.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Section title (Original FigmaHeatMap had it)
        Text(
            text = androidx.compose.ui.res.stringResource(com.schwarckstudio.lionfitness.R.string.heatmap_title),
            style = MaterialTheme.typography.headlineMedium,
            color = LionTheme.colors.TextPrimary
        )

        Box(
             modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = LionTheme.colors.CardBackground, // Maintain original container style
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(16.dp)
        ) {
            Row {
                // --- EJE Y: Días de la semana ---
                Column(
                    modifier = Modifier
                        .padding(top = 20.dp, end = 8.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(cellSpacing)
                ) {
                    // Mostrar solo filas impares o abreviadas para ahorrar espacio?
                    // Original Heatmap.kt uses strict list
                    val days = listOf(
                        androidx.compose.ui.res.stringResource(com.schwarckstudio.lionfitness.R.string.heatmap_day_mon),
                        androidx.compose.ui.res.stringResource(com.schwarckstudio.lionfitness.R.string.heatmap_day_tue),
                        androidx.compose.ui.res.stringResource(com.schwarckstudio.lionfitness.R.string.heatmap_day_wed),
                        androidx.compose.ui.res.stringResource(com.schwarckstudio.lionfitness.R.string.heatmap_day_thu),
                        androidx.compose.ui.res.stringResource(com.schwarckstudio.lionfitness.R.string.heatmap_day_fri),
                        androidx.compose.ui.res.stringResource(com.schwarckstudio.lionfitness.R.string.heatmap_day_sat),
                        androidx.compose.ui.res.stringResource(com.schwarckstudio.lionfitness.R.string.heatmap_day_sun)
                    )
                    days.forEachIndexed { index, day ->
                         // Show labels for Mon, Wed, Fri only? Or all?
                         // Heatmap code shows all.
                         // FigmaHeatMap original showed L, M, V.
                         // We stick to Heatmap.kt logic (Text for each day)
                         // But maybe filter text to avoid clutter?
                         // Heatmap.kt code:
                         /*
                            days.forEachIndexed { _, day -> ... Text(day) ... }
                         */
                         // Visual tweaks: only show Mon/Wed/Fri to match typical GitHub look?
                         // User said "replace with Heatmap.kt". Heatmap.kt shows all 7.
                        Box(
                            modifier = Modifier.height(cellSize),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day,
                                fontSize = 9.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                style = androidx.compose.ui.text.TextStyle(
                                    platformStyle = androidx.compose.ui.text.PlatformTextStyle(
                                        includeFontPadding = false
                                    )
                                )
                            )
                        }
                    }
                }

                // --- GRID PRINCIPAL (Scroll Horizontal) ---
                val listState = androidx.compose.foundation.lazy.rememberLazyListState()

                LaunchedEffect(visualColumns) {
                    if (visualColumns.isNotEmpty()) {
                        listState.scrollToItem(visualColumns.size - 1)
                    }
                }

                LazyRow(
                    modifier = Modifier.fillMaxWidth().height((cellSize * 7) + (cellSpacing * 6) + 30.dp), // Adjust height
                    state = listState,
                    horizontalArrangement = Arrangement.spacedBy(cellSpacing)
                ) {
                    items(visualColumns) { column ->
                        when (column) {
                            is VisualColumn.SpacerColumn -> {
                                Spacer(modifier = Modifier.width(16.dp))
                            }
                            is VisualColumn.DataColumn -> {
                                Column {
                                    // Etiqueta del Mes
                                    Box(
                                        modifier = Modifier
                                            .height(20.dp)
                                            .width(cellSize),
                                        contentAlignment = Alignment.BottomStart
                                    ) {
                                        if (column.monthLabel != null) {
                                            Text(
                                                text = column.monthLabel,
                                                fontSize = 10.sp,
                                                color = Color.Gray,
                                                softWrap = false,
                                                modifier = Modifier.layout { measurable, constraints ->
                                                    val placeable = measurable.measure(constraints.copy(maxWidth = Int.MAX_VALUE))
                                                    layout(constraints.maxWidth, constraints.maxHeight) {
                                                        placeable.place(0, 0)
                                                    }
                                                }
                                            )
                                        }
                                    }

                                    // Celdas
                                    val density = LocalDensity.current
                                    val cellSizePx = with(density) { cellSize.toPx() }
                                    val cellSpacingPx = with(density) { cellSpacing.toPx() }
                                    val cornerRadiusPx = with(density) { 2.dp.toPx() }
                                    
                                    // Resolve colors outside Canvas (Composable scope)
                                    val colorPalette = mapOf(
                                        0 to getColorForLevel(0),
                                        1 to getColorForLevel(1),
                                        2 to getColorForLevel(2),
                                        3 to getColorForLevel(3),
                                        4 to getColorForLevel(4)
                                    )

                                    Canvas(
                                        modifier = Modifier
                                            .width(cellSize)
                                            .height((cellSize * 7) + (cellSpacing * 6))
                                            .pointerInput(column) {
                                                detectTapGestures { offset ->
                                                    val index = (offset.y / (cellSizePx + cellSpacingPx)).toInt()
                                                    if (index in 0..6) {
                                                        val dayOfWeek = DayOfWeek.values().getOrNull(index)
                                                        if (dayOfWeek != null) {
                                                            val dayData = column.days[dayOfWeek]
                                                            if (dayData != null) {
                                                                Toast.makeText(
                                                                    context,
                                                                    "Nivel ${dayData.intensity} el ${dayData.date}",
                                                                    Toast.LENGTH_SHORT
                                                                ).show()
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                    ) {
                                        DayOfWeek.values().forEachIndexed { index, dayOfWeek ->
                                            val dayData = column.days[dayOfWeek]
                                            if (dayData != null) {
                                                val top = index * (cellSizePx + cellSpacingPx)
                                                drawRoundRect(
                                                    color = colorPalette[dayData.intensity] ?: colorPalette[0]!!,
                                                    topLeft = Offset(0f, top),
                                                    size = Size(cellSizePx, cellSizePx),
                                                    cornerRadius = CornerRadius(cornerRadiusPx)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun processColumns(data: List<HeatMapDay>): List<VisualColumn> {
    if (data.isEmpty()) return emptyList()

    val columns = mutableListOf<VisualColumn>()
    val sortedData = data.sortedBy { it.date }
    
    var currentStartOfWeek = sortedData.first().date
    while (currentStartOfWeek.dayOfWeek != DayOfWeek.MONDAY) {
        currentStartOfWeek = currentStartOfWeek.minusDays(1)
    }

    val endDate = sortedData.last().date
    var currentMonday = currentStartOfWeek

    while (!currentMonday.isAfter(endDate)) {
        val weekDays = (0..6).map { currentMonday.plusDays(it.toLong()) }
        val firstDay = weekDays.first()
        val lastDay = weekDays.last()
        val spansTwoMonths = firstDay.month != lastDay.month
        
        val knownDaysMap = sortedData
            .filter { it.date in weekDays }
            .associateBy { it.date.dayOfWeek }

        if (spansTwoMonths) {
            val oldMonthDays = knownDaysMap.filter { it.value.date.month == firstDay.month }
            if (oldMonthDays.isNotEmpty()) {
                columns.add(VisualColumn.DataColumn(days = oldMonthDays, monthLabel = null))
            }
            columns.add(VisualColumn.SpacerColumn)
            val newMonthDays = knownDaysMap.filter { it.value.date.month == lastDay.month }
            if (newMonthDays.isNotEmpty()) {
                val label = lastDay.month.getDisplayName(java.time.format.TextStyle.SHORT, Locale("es"))
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
                columns.add(VisualColumn.DataColumn(days = newMonthDays, monthLabel = label))
            }
        } else {
            val isMonthStart = firstDay.dayOfMonth == 1
            if (isMonthStart) {
                columns.add(VisualColumn.SpacerColumn)
            }
            val hasDayOne = weekDays.any { it.dayOfMonth == 1 }
            var label: String? = null
            if (hasDayOne || columns.isEmpty()) {
                val monthOfLabel = firstDay.month
                label = monthOfLabel.getDisplayName(java.time.format.TextStyle.SHORT, Locale("es"))
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
            }
            columns.add(VisualColumn.DataColumn(days = knownDaysMap, monthLabel = label))
        }
        currentMonday = currentMonday.plusWeeks(1)
    }
    return columns
}

@Composable
private fun getColorForLevel(level: Int): Color {
    return when (level) {
        1 -> GH_L1
        2 -> GH_L2
        3 -> GH_L3
        4 -> GH_L4
        else -> GH_Bg_Original // Use White/Empty for 0
    }
}

private fun generateMockData(): List<HeatMapDay> {
    val list = mutableListOf<HeatMapDay>()
    val today = LocalDate.now()
    // Generate last 6 months
    val start = today.minusMonths(6).with(java.time.temporal.TemporalAdjusters.firstDayOfMonth())
    var curr = start
    while (!curr.isAfter(today)) {
        val intensity = if ((0..10).random() > 3) (0..4).random() else 0
        list.add(HeatMapDay(curr, intensity))
        curr = curr.plusDays(1)
    }
    return list
}
