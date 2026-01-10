package com.schwarckstudio.lionfitness.ui.components

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import java.time.temporal.WeekFields
import java.util.Locale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.platform.LocalDensity


// --- COLORES GITHUB LIGHT (Adapted slightly if needed, keeping as requested) ---
private val GH_Bg = Color(0xFFFFFFFF) // Nivel 0
private val GH_L1 = Color(0xFF9BE9A8) // Nivel 1
private val GH_L2 = Color(0xFF40C463) // Nivel 2
private val GH_L3 = Color(0xFF30A14E) // Nivel 3
private val GH_L4 = Color(0xFF216E39) // Nivel 4

// --- MODELO DE DATOS ---
data class ContributionDay(
    val date: LocalDate,
    val count: Int,
    val level: Int // 0 a 4
)

// Tipos de columnas para la lógica de visualización
sealed class VisualColumn {
    data class DataColumn(
        val days: Map<DayOfWeek, ContributionDay>, // Mapa de Lunes a Domingo. Si falta, es invisible.
        val monthLabel: String? = null // Etiqueta del mes si corresponde aquí
    ) : VisualColumn()

    object SpacerColumn : VisualColumn() // El Gap de 16.dp
}

@Composable
fun WorkoutHeatmap(
    data: List<ContributionDay>,
    modifier: Modifier = Modifier
) {
    // Procesar datos en columnas visuales con la lógica "Split Week"
    val visualColumns = remember(data) { processColumns(data) }
    
    val context = LocalContext.current
    val cellShape = RoundedCornerShape(2.dp)
    val cellSize = 12.dp
    val cellSpacing = 3.dp

    Row(
        modifier = modifier
            .padding(16.dp)
    ) {
        // --- EJE Y: Días de la semana ---
        Column(
            modifier = Modifier
                .padding(top = 20.dp, end = 8.dp) // Top padding para alinear con celdas (debajo de etiquetas mes)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(cellSpacing)
        ) {
            val days = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
            days.forEachIndexed { _, day ->
                Box(
                    modifier = Modifier.height(cellSize),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day,
                        fontSize = 10.sp,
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
            modifier = Modifier.fillMaxHeight(),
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
                            // Etiqueta del Mes (Eje X)
                            Box(
                                modifier = Modifier
                                    .height(20.dp) // Altura reservada para etiqueta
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
                                            // Truco para permitir que el texto desborde visualmente a la derecha
                                            // sin afectar el ancho de la columna
                                            val placeable = measurable.measure(constraints.copy(maxWidth = Int.MAX_VALUE))
                                            layout(constraints.maxWidth, constraints.maxHeight) {
                                                placeable.place(0, 0)
                                            }
                                        }
                                    )
                                }
                            }

                            // Celdas de la semana (Canvas optimizado)
                            val density = LocalDensity.current
                            val cellSizePx = with(density) { cellSize.toPx() }
                            val cellSpacingPx = with(density) { cellSpacing.toPx() }
                            val cornerRadiusPx = with(density) { 2.dp.toPx() }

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
                                                            "${dayData.count} entrenamientos el ${dayData.date}",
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
                                            color = getColorForLevel(dayData.level),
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

// --- LÓGICA DE PROCESAMIENTO (CRÍTICO) ---

private fun processColumns(data: List<ContributionDay>): List<VisualColumn> {
    if (data.isEmpty()) return emptyList()

    val columns = mutableListOf<VisualColumn>()
    val sortedData = data.sortedBy { it.date }
    
    // Agrupar por semanas (considerando Lunes como inicio)
    // Usamos WeekFields.ISO para asegurar que la semana arranque en Lunes
    // val weekFields = WeekFields.of(Locale.getDefault()) // Not currently used but keeping context
    
    // Necesitamos iterar semana a semana, no solo agrupar, para manejar los huecos
    // Encontramos el primer lunes
    var currentStartOfWeek = sortedData.first().date
    while (currentStartOfWeek.dayOfWeek != DayOfWeek.MONDAY) {
        currentStartOfWeek = currentStartOfWeek.minusDays(1)
    }

    val endDate = sortedData.last().date
    
    var currentMonday = currentStartOfWeek

    while (!currentMonday.isAfter(endDate)) {
        // Obtener los días de esta semana (Lun -> Dom)
        val weekDays = (0..6).map { currentMonday.plusDays(it.toLong()) }
        
        // Verificar si la semana contiene cambio de mes
        val firstDay = weekDays.first()
        val lastDay = weekDays.last()
        val spansTwoMonths = firstDay.month != lastDay.month
        
        // Filtrar solo los días que tenemos en nuestra data generada (para evitar null pointers en bordes)
        val knownDaysMap = sortedData
            .filter { it.date in weekDays }
            .associateBy { it.date.dayOfWeek }

        if (spansTwoMonths) {
            // --- CASO SPLIT WEEK ---
            // Columna A: Días del mes viejo
            val oldMonthDays = knownDaysMap.filter { it.value.date.month == firstDay.month }
            if (oldMonthDays.isNotEmpty()) {
                columns.add(VisualColumn.DataColumn(days = oldMonthDays, monthLabel = null))
            }

            // GAP
            columns.add(VisualColumn.SpacerColumn)

            // Columna B: Días del mes nuevo
            val newMonthDays = knownDaysMap.filter { it.value.date.month == lastDay.month }
            if (newMonthDays.isNotEmpty()) {
                // Etiqueta va en la columna del nuevo mes
                val label = lastDay.month.getDisplayName(java.time.format.TextStyle.SHORT, Locale("es"))
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
                
                columns.add(VisualColumn.DataColumn(days = newMonthDays, monthLabel = label))
            }

        } else {
            // --- CASO SEMANA NORMAL ---
            // Verificar Clean Start (El mes arranca exactamente en Lunes)
            val isMonthStart = firstDay.dayOfMonth == 1
            
            if (isMonthStart) {
                columns.add(VisualColumn.SpacerColumn)
            }

            // Determinar si lleva etiqueta (si contiene el día 1 del mes, o si es la primera col de la lista)
            val hasDayOne = weekDays.any { it.dayOfMonth == 1 }
            // Si acabamos de hacer un clean start, la etiqueta va aquí.
            // Si no es split week pero tiene día 1 (ej: empieza en miércoles), etiqueta aquí.
            
            var label: String? = null
            if (hasDayOne || columns.isEmpty()) {
                val monthOfLabel = firstDay.month // Como no es split, es el mismo mes
                label = monthOfLabel.getDisplayName(java.time.format.TextStyle.SHORT, Locale("es"))
                    .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
            }

            columns.add(VisualColumn.DataColumn(days = knownDaysMap, monthLabel = label))
        }

        currentMonday = currentMonday.plusWeeks(1)
    }

    return columns
}

private fun getColorForLevel(level: Int): Color {
    return when (level) {
        1 -> GH_L1
        2 -> GH_L2
        3 -> GH_L3
        4 -> GH_L4
        else -> GH_Bg
    }
}
