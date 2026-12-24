package com.schwarckstudio.lionfitness.ui.components.workouts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.domain.logic.HeavyThing
import com.schwarckstudio.lionfitness.ui.components.kit.Mask
import com.schwarckstudio.lionfitness.ui.components.kit.drawnOnce
import com.schwarckstudio.lionfitness.ui.theme.LionTheme

/** Qué es cada trozo de un vehículo: con eso se pinta de un solo color y se distinguen las partes. */
internal enum class VehiclePart { Body, Shade, Glass, Wheel }

/** Un vehículo de lado, en decímetros y con el suelo en y = 0. Dibujados para la app. */
internal class Vehicle(val length: Float, val height: Float, val parts: List<Piece>) {
    class Piece(val part: VehiclePart, val data: String, val stroke: Float = 0f)

    class Shape(val part: VehiclePart, val path: Path, val stroke: Float)

    val shapes: List<Shape> by lazy { parts.map { Shape(it.part, PathParser().parsePathString(it.data).toPath(), it.stroke) } }
}

/** El color de cada parte. */
@Immutable
class VehicleColors(val body: Color, val shade: Color, val glass: Color, val wheel: Color)

/** De un solo color, con las partes en sombra: para un cartel o un fondo vivo. */
fun vehicleColorsOn(ink: Color, dark: Color) = VehicleColors(ink, dark.copy(alpha = 0.32f), dark.copy(alpha = 0.5f), dark.copy(alpha = 0.62f))

/** Sobre una tarjeta de la app. */
@Composable
fun vehicleColors(): VehicleColors = LionTheme.colors.let { VehicleColors(it.TextPrimary, it.TextTertiary, it.TextTertiary, if (LionTheme.isDark) it.TextTertiary else it.TextPrimary) }

/** El dibujo de esto, si lo hay: los animales, la nevera y la torre solo tienen ícono. */
internal val HeavyThing.vehicle: Vehicle?
    get() = when (this) {
        HeavyThing.Motorcycle -> Motorcycle
        HeavyThing.RaceCar -> RaceCar
        HeavyThing.Car -> Car
        HeavyThing.Pickup -> Pickup
        HeavyThing.Helicopter -> Helicopter
        HeavyThing.Bus -> Bus
        HeavyThing.FireTruck -> FireTruck
        HeavyThing.Excavator -> Excavator
        HeavyThing.Tank -> Tank
        HeavyThing.Locomotive -> Locomotive
        HeavyThing.Airliner -> Airliner
        HeavyThing.Plane -> Plane
        HeavyThing.Rocket -> Rocket
        else -> null
    }

val HeavyThing.isDrawn: Boolean get() = vehicle != null

private val icons = mutableMapOf<HeavyThing, ImageVector>()

/** El mismo dibujo, centrado en un cuadro, para donde va un ícono. */
internal val HeavyThing.vehicleIcon: ImageVector
    get() = icons.getOrPut(this) {
        val vehicle = checkNotNull(vehicle)
        val side = maxOf(vehicle.length, vehicle.height)
        ImageVector.Builder(name, 24.dp, 24.dp, side, side).addGroup(translationX = (side - vehicle.length) / 2, translationY = (side + vehicle.height) / 2, scaleY = -1f).apply {
            vehicle.parts.forEach {
                // El color se lo pone quien lo usa
                val brush = SolidColor(Mask)
                if (it.stroke > 0f) addPath(addPathNodes(it.data), stroke = brush, strokeLineWidth = it.stroke) else addPath(addPathNodes(it.data), fill = brush)
            }
        }.clearGroup().build()
    }

/** Alto entre ancho, para reservarle sitio. */
val HeavyThing.drawingRatio: Float get() = vehicle?.let { it.length / it.height } ?: 1f

/** Un vehículo de lado. Dale ancho o alto en [modifier]: el otro sale solo. */
@Composable
fun VehicleDrawing(thing: HeavyThing, colors: VehicleColors, modifier: Modifier = Modifier) {
    val vehicle = thing.vehicle ?: return
    Canvas(modifier.aspectRatio(vehicle.length / vehicle.height).drawnOnce()) {
        val scale = size.width / vehicle.length
        withTransform({
            translate(0f, size.height)
            scale(scale, -scale, pivot = Offset.Zero)
        }) {
            vehicle.shapes.forEach { shape ->
                val color = when (shape.part) {
                    VehiclePart.Body -> colors.body
                    VehiclePart.Shade -> colors.shade
                    VehiclePart.Glass -> colors.glass
                    VehiclePart.Wheel -> colors.wheel
                }
                if (shape.stroke > 0f) drawPath(shape.path, color, style = Stroke(shape.stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)) else drawPath(shape.path, color)
            }
        }
    }
}

private fun body(data: String, stroke: Float = 0f) = Vehicle.Piece(VehiclePart.Body, data, stroke)
private fun shade(data: String, stroke: Float = 0f) = Vehicle.Piece(VehiclePart.Shade, data, stroke)
private fun glass(data: String, stroke: Float = 0f) = Vehicle.Piece(VehiclePart.Glass, data, stroke)
private fun wheel(data: String, stroke: Float = 0f) = Vehicle.Piece(VehiclePart.Wheel, data, stroke)

private val Motorcycle = Vehicle(
    21f, 11.6f, listOf(
        wheel("M0.2 3.1a3.1 3.1 0 1 0 6.2 0a3.1 3.1 0 1 0 -6.2 0Z"),
        body("M1.59 3.1a1.71 1.71 0 1 0 3.42 0a1.71 1.71 0 1 0 -3.42 0Z"),
        wheel("M2.65 3.1a0.65 0.65 0 1 0 1.3 0a0.65 0.65 0 1 0 -1.3 0Z"),
        wheel("M14.5 3.1a3.1 3.1 0 1 0 6.2 0a3.1 3.1 0 1 0 -6.2 0Z"),
        body("M15.89 3.1a1.71 1.71 0 1 0 3.42 0a1.71 1.71 0 1 0 -3.42 0Z"),
        wheel("M16.95 3.1a0.65 0.65 0 1 0 1.3 0a0.65 0.65 0 1 0 -1.3 0Z"),
        body("M3.3 3.1L9 4.6", 1.1f),
        body("M17.6 3.1L15 8.6", 0.9f),
        body("M1.2 9.6C3.2 9.4 5.4 8.6 7.4 8.2C9 10.3 11.6 11 13.6 9.8C14.6 10.8 15.6 11.4 16.6 11.6C17.8 10.2 18.6 8.6 18.8 7.2C17 7.6 15.6 6.8 14.6 5.4C13.6 3.6 12.4 2.6 10.6 2.4L8 3C7.4 4.6 7.4 5.6 6.6 6.6C5 7.4 2.8 8.6 1.2 9.6Z"),
        glass("M14.4 9.9L16.6 11.6C17.2 10.9 17.6 10.2 18 9.4Z"),
        shade("M8.6 7C10 7.8 12 7.7 13.2 6.6C12.6 5 11.4 4 9.8 3.9C9 4.6 8.8 5.8 8.6 7Z")
    )
)
private val RaceCar = Vehicle(
    54f, 9.8f, listOf(
        body("M1 1.2L8 1.2C9 3 11 3.4 14 3.8L21 6L25 6.4L30 5.6L36 8.6C40 8.4 45 5.4 50 4.6L51 2L45 1L16 .8L10 .8L8 .6L1 .6Z"),
        shade("M21.6 6.1C23.6 8.2 27.4 8.6 30.4 8L30 7.2C27.4 7.6 24.6 7.2 22.8 5.9Z"),
        shade("M36 8.6L30.2 8L30 5.6L33 5Z"),
        body("M47.4 4h1.1v4.4h-1.1Z"),
        body("M46.9 7.6h6a0.5 0.5 0 0 1 0.5 0.5v0.5a0.5 0.5 0 0 1 -0.5 0.5h-6a0.5 0.5 0 0 1 -0.5 -0.5v-0.5a0.5 0.5 0 0 1 0.5 -0.5Z"),
        shade("M51.8 3.6h0.8a0.4 0.4 0 0 1 0.4 0.4v5.2a0.4 0.4 0 0 1 -0.4 0.4h-0.8a0.4 0.4 0 0 1 -0.4 -0.4v-5.2a0.4 0.4 0 0 1 0.4 -0.4Z"),
        shade("M0.8 0.6h0.4a0.4 0.4 0 0 1 0.4 0.4v1.8a0.4 0.4 0 0 1 -0.4 0.4h-0.4a0.4 0.4 0 0 1 -0.4 -0.4v-1.8a0.4 0.4 0 0 1 0.4 -0.4Z"),
        wheel("M7.8 3.6a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0Z"),
        body("M9.42 3.6a1.98 1.98 0 1 0 3.96 0a1.98 1.98 0 1 0 -3.96 0Z"),
        wheel("M10.65 3.6a0.75 0.75 0 1 0 1.5 0a0.75 0.75 0 1 0 -1.5 0Z"),
        wheel("M40 3.6a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0Z"),
        body("M41.62 3.6a1.98 1.98 0 1 0 3.96 0a1.98 1.98 0 1 0 -3.96 0Z"),
        wheel("M42.85 3.6a0.75 0.75 0 1 0 1.5 0a0.75 0.75 0 1 0 -1.5 0Z")
    )
)
private val Car = Vehicle(
    43f, 14.6f, listOf(
        body("M1.4 3.4C.6 5 .8 7.2 1.6 8C4 8.8 7.6 9.4 10.4 9.8C13.6 12.6 16.8 14.2 20 14.5C26 14.8 31.6 14.6 34.4 14C37.4 12.8 39.6 10.6 41 8.8C42.4 7.2 42.6 4.6 42 3.2L1.4 2.6Z"),
        glass("M12.4 9.8C15 12 17.8 13.2 20.4 13.4L22.6 13.5L22.6 9.9Z"),
        glass("M24 13.5C28 13.6 31 13.4 33.2 12.8C35 12 36.4 10.8 37.4 9.9L24 9.9Z"),
        glass("M1.8 6.2h1.8a0.6 0.6 0 0 1 0.6 0.6v0.1a0.6 0.6 0 0 1 -0.6 0.6h-1.8a0.6 0.6 0 0 1 -0.6 -0.6v-0.1a0.6 0.6 0 0 1 0.6 -0.6Z"),
        shade("M40.5 6.6h1.3a0.5 0.5 0 0 1 0.5 0.5v0.6a0.5 0.5 0 0 1 -0.5 0.5h-1.3a0.5 0.5 0 0 1 -0.5 -0.5v-0.6a0.5 0.5 0 0 1 0.5 -0.5Z"),
        shade("M16.3 7.4h1.8a0.3 0.3 0 0 1 0.3 0.3v0.1a0.3 0.3 0 0 1 -0.3 0.3h-1.8a0.3 0.3 0 0 1 -0.3 -0.3v-0.1a0.3 0.3 0 0 1 0.3 -0.3Z"),
        shade("M4.5 3.3a4.1 4.1 0 1 0 8.2 0a4.1 4.1 0 1 0 -8.2 0Z"),
        shade("M29.9 3.3a4.1 4.1 0 1 0 8.2 0a4.1 4.1 0 1 0 -8.2 0Z"),
        wheel("M5.35 3.25a3.25 3.25 0 1 0 6.5 0a3.25 3.25 0 1 0 -6.5 0Z"),
        body("M6.81 3.25a1.79 1.79 0 1 0 3.58 0a1.79 1.79 0 1 0 -3.58 0Z"),
        wheel("M7.92 3.25a0.68 0.68 0 1 0 1.36 0a0.68 0.68 0 1 0 -1.36 0Z"),
        wheel("M30.75 3.25a3.25 3.25 0 1 0 6.5 0a3.25 3.25 0 1 0 -6.5 0Z"),
        body("M32.21 3.25a1.79 1.79 0 1 0 3.58 0a1.79 1.79 0 1 0 -3.58 0Z"),
        wheel("M33.32 3.25a0.68 0.68 0 1 0 1.36 0a0.68 0.68 0 1 0 -1.36 0Z")
    )
)
private val Pickup = Vehicle(
    53f, 18.2f, listOf(
        body("M1.4 5C.8 7 .8 9.4 1.6 10.6C5 11.6 9.4 11.8 13.4 12C16 15.6 18.8 17.8 21.6 18.1C26 18.4 30 18.2 32.6 17.8L34.4 12.2L51.6 12L52.2 5L46 3.8L6 3.8Z"),
        glass("M15.8 12.2C17.8 15 20 16.6 22 16.8L23.4 16.8L23.4 12.2Z"),
        glass("M24.8 16.8L31.4 16.6L32.8 12.2L24.8 12.2Z"),
        glass("M1.8 8h1.8a0.6 0.6 0 0 1 0.6 0.6v0.6a0.6 0.6 0 0 1 -0.6 0.6h-1.8a0.6 0.6 0 0 1 -0.6 -0.6v-0.6a0.6 0.6 0 0 1 0.6 -0.6Z"),
        shade("M35.4 10.8h15.6a0.4 0.4 0 0 1 0.4 0.4v0.3a0.4 0.4 0 0 1 -0.4 0.4h-15.6a0.4 0.4 0 0 1 -0.4 -0.4v-0.3a0.4 0.4 0 0 1 0.4 -0.4Z"),
        shade("M50.8 8h0.9a0.4 0.4 0 0 1 0.4 0.4v1.6a0.4 0.4 0 0 1 -0.4 0.4h-0.9a0.4 0.4 0 0 1 -0.4 -0.4v-1.6a0.4 0.4 0 0 1 0.4 -0.4Z"),
        shade("M33.8 4.6h0.6v7.2h-0.6Z"),
        shade("M5 3.9a5 5 0 1 0 10 0a5 5 0 1 0 -10 0Z"),
        shade("M36 3.9a5 5 0 1 0 10 0a5 5 0 1 0 -10 0Z"),
        wheel("M6.1 3.9a3.9 3.9 0 1 0 7.8 0a3.9 3.9 0 1 0 -7.8 0Z"),
        body("M7.85 3.9a2.15 2.15 0 1 0 4.3 0a2.15 2.15 0 1 0 -4.3 0Z"),
        wheel("M9.18 3.9a0.82 0.82 0 1 0 1.64 0a0.82 0.82 0 1 0 -1.64 0Z"),
        wheel("M37.1 3.9a3.9 3.9 0 1 0 7.8 0a3.9 3.9 0 1 0 -7.8 0Z"),
        body("M38.85 3.9a2.15 2.15 0 1 0 4.3 0a2.15 2.15 0 1 0 -4.3 0Z"),
        wheel("M40.18 3.9a0.82 0.82 0 1 0 1.64 0a0.82 0.82 0 1 0 -1.64 0Z")
    )
)
private val Helicopter = Vehicle(
    198f, 51.3f, listOf(
        body("M17.6 41h162.8a0.6 0.6 0 0 1 0.6 0.6v0.1a0.6 0.6 0 0 1 -0.6 0.6h-162.8a0.6 0.6 0 0 1 -0.6 -0.6v-0.1a0.6 0.6 0 0 1 0.6 -0.6Z"),
        body("M96 35h4.6v7h-4.6Z"),
        body("M84 38C90 40 108 40 118 34L112 30L82 32Z"),
        body("M27 14C28 22 38 30 50 32L118 32C132 30 150 27 176 25L186 46L191 46L188 22C186 19 180 19 172 19L128 16C116 9 108 7.6 100 7.6L44 7.6C34 8 27 10 27 14Z"),
        glass("M31 16C34 24 42 29 50 30L56 30L56 17Z"),
        glass("M61.5 17h11a1.5 1.5 0 0 1 1.5 1.5v8a1.5 1.5 0 0 1 -1.5 1.5h-11a1.5 1.5 0 0 1 -1.5 -1.5v-8a1.5 1.5 0 0 1 1.5 -1.5Z"),
        shade("M79.5 9h23a1.5 1.5 0 0 1 1.5 1.5v17a1.5 1.5 0 0 1 -1.5 1.5h-23a1.5 1.5 0 0 1 -1.5 -1.5v-17a1.5 1.5 0 0 1 1.5 -1.5Z"),
        glass("M83 18h6a1 1 0 0 1 1 1v6a1 1 0 0 1 -1 1h-6a1 1 0 0 1 -1 -1v-6a1 1 0 0 1 1 -1Z"),
        glass("M94 18h6a1 1 0 0 1 1 1v6a1 1 0 0 1 -1 1h-6a1 1 0 0 1 -1 -1v-6a1 1 0 0 1 1 -1Z"),
        shade("M173 21h20a1 1 0 0 1 1 1v0.6a1 1 0 0 1 -1 1h-20a1 1 0 0 1 -1 -1v-0.6a1 1 0 0 1 1 -1Z"),
        body("M180 42a8 8 0 1 0 16 0a8 8 0 1 0 -16 0Z", 1.4f),
        body("M56 8L54 4", 1.6f),
        body("M150 18L154 4", 1.6f),
        wheel("M49.4 3.6a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0Z"),
        body("M51.02 3.6a1.98 1.98 0 1 0 3.96 0a1.98 1.98 0 1 0 -3.96 0Z"),
        wheel("M52.25 3.6a0.75 0.75 0 1 0 1.5 0a0.75 0.75 0 1 0 -1.5 0Z"),
        wheel("M152.4 2.6a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0Z"),
        body("M153.57 2.6a1.43 1.43 0 1 0 2.86 0a1.43 1.43 0 1 0 -2.86 0Z"),
        wheel("M154.46 2.6a0.54 0.54 0 1 0 1.08 0a0.54 0.54 0 1 0 -1.08 0Z")
    )
)
private val Bus = Vehicle(
    121f, 31f, listOf(
        body("M3.6 3.2h114a3 3 0 0 1 3 3v21.6a3 3 0 0 1 -3 3h-114a3 3 0 0 1 -3 -3v-21.6a3 3 0 0 1 3 -3Z"),
        glass("M5.4 14h6.2a1.4 1.4 0 0 1 1.4 1.4v10.2a1.4 1.4 0 0 1 -1.4 1.4h-6.2a1.4 1.4 0 0 1 -1.4 -1.4v-10.2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        glass("M33 15h10.6a1 1 0 0 1 1 1v10a1 1 0 0 1 -1 1h-10.6a1 1 0 0 1 -1 -1v-10a1 1 0 0 1 1 -1Z"),
        glass("M47.6 15h10.6a1 1 0 0 1 1 1v10a1 1 0 0 1 -1 1h-10.6a1 1 0 0 1 -1 -1v-10a1 1 0 0 1 1 -1Z"),
        glass("M62.2 15h10.6a1 1 0 0 1 1 1v10a1 1 0 0 1 -1 1h-10.6a1 1 0 0 1 -1 -1v-10a1 1 0 0 1 1 -1Z"),
        glass("M76.8 15h10.6a1 1 0 0 1 1 1v10a1 1 0 0 1 -1 1h-10.6a1 1 0 0 1 -1 -1v-10a1 1 0 0 1 1 -1Z"),
        glass("M91.4 15h10.6a1 1 0 0 1 1 1v10a1 1 0 0 1 -1 1h-10.6a1 1 0 0 1 -1 -1v-10a1 1 0 0 1 1 -1Z"),
        glass("M106.6 15h10a1 1 0 0 1 1 1v10a1 1 0 0 1 -1 1h-10a1 1 0 0 1 -1 -1v-10a1 1 0 0 1 1 -1Z"),
        shade("M16.6 5h10.4a1 1 0 0 1 1 1v20a1 1 0 0 1 -1 1h-10.4a1 1 0 0 1 -1 -1v-20a1 1 0 0 1 1 -1Z"),
        glass("M17.4 6h3.2a0.8 0.8 0 0 1 0.8 0.8v18.4a0.8 0.8 0 0 1 -0.8 0.8h-3.2a0.8 0.8 0 0 1 -0.8 -0.8v-18.4a0.8 0.8 0 0 1 0.8 -0.8Z"),
        glass("M23.2 6h3.2a0.8 0.8 0 0 1 0.8 0.8v18.4a0.8 0.8 0 0 1 -0.8 0.8h-3.2a0.8 0.8 0 0 1 -0.8 -0.8v-18.4a0.8 0.8 0 0 1 0.8 -0.8Z"),
        shade("M60.6 5h0.8v9h-0.8Z"),
        glass("M1.6 6.4h1.4a0.8 0.8 0 0 1 0.8 0.8v0.8a0.8 0.8 0 0 1 -0.8 0.8h-1.4a0.8 0.8 0 0 1 -0.8 -0.8v-0.8a0.8 0.8 0 0 1 0.8 -0.8Z"),
        shade("M118.4 7h1a0.8 0.8 0 0 1 0.8 0.8v2.4a0.8 0.8 0 0 1 -0.8 0.8h-1a0.8 0.8 0 0 1 -0.8 -0.8v-2.4a0.8 0.8 0 0 1 0.8 -0.8Z"),
        shade("M32.5 28.4h59a0.5 0.5 0 0 1 0.5 0.5v0.2a0.5 0.5 0 0 1 -0.5 0.5h-59a0.5 0.5 0 0 1 -0.5 -0.5v-0.2a0.5 0.5 0 0 1 0.5 -0.5Z"),
        shade("M26 4.8A6.6 6.6 0 0 1 40 4.8Z"),
        shade("M84 4.8A6.6 6.6 0 0 1 98 4.8Z"),
        wheel("M28.2 4.8a4.8 4.8 0 1 0 9.6 0a4.8 4.8 0 1 0 -9.6 0Z"),
        body("M30.36 4.8a2.64 2.64 0 1 0 5.28 0a2.64 2.64 0 1 0 -5.28 0Z"),
        wheel("M32 4.8a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z"),
        wheel("M86.2 4.8a4.8 4.8 0 1 0 9.6 0a4.8 4.8 0 1 0 -9.6 0Z"),
        body("M88.36 4.8a2.64 2.64 0 1 0 5.28 0a2.64 2.64 0 1 0 -5.28 0Z"),
        wheel("M90 4.8a1 1 0 1 0 2 0a1 1 0 1 0 -2 0Z")
    )
)
private val FireTruck = Vehicle(
    85f, 33f, listOf(
        body("M28.6 6h53.8a1.6 1.6 0 0 1 1.6 1.6v18.8a1.6 1.6 0 0 1 -1.6 1.6h-53.8a1.6 1.6 0 0 1 -1.6 -1.6v-18.8a1.6 1.6 0 0 1 1.6 -1.6Z"),
        body("M1 7C1 14 1.6 20 4 28L25.6 28L25.6 6L2 6Z"),
        glass("M4 17L6.4 25.6L13.6 25.6L13.6 17Z"),
        glass("M16 17h7a0.8 0.8 0 0 1 0.8 0.8v7a0.8 0.8 0 0 1 -0.8 0.8h-7a0.8 0.8 0 0 1 -0.8 -0.8v-7a0.8 0.8 0 0 1 0.8 -0.8Z"),
        shade("M14.2 7.4h0.8v19h-0.8Z"),
        shade("M31.8 12h9.4a0.8 0.8 0 0 1 0.8 0.8v11.4a0.8 0.8 0 0 1 -0.8 0.8h-9.4a0.8 0.8 0 0 1 -0.8 -0.8v-11.4a0.8 0.8 0 0 1 0.8 -0.8Z"),
        shade("M44.8 12h9.4a0.8 0.8 0 0 1 0.8 0.8v11.4a0.8 0.8 0 0 1 -0.8 0.8h-9.4a0.8 0.8 0 0 1 -0.8 -0.8v-11.4a0.8 0.8 0 0 1 0.8 -0.8Z"),
        shade("M68.8 12h11.4a0.8 0.8 0 0 1 0.8 0.8v11.4a0.8 0.8 0 0 1 -0.8 0.8h-11.4a0.8 0.8 0 0 1 -0.8 -0.8v-11.4a0.8 0.8 0 0 1 0.8 -0.8Z"),
        shade("M57.4 14h8a0.8 0.8 0 0 1 0.8 0.8v7.4a0.8 0.8 0 0 1 -0.8 0.8h-8a0.8 0.8 0 0 1 -0.8 -0.8v-7.4a0.8 0.8 0 0 1 0.8 -0.8Z"),
        body("M59 18.6a2.4 2.4 0 1 0 4.8 0a2.4 2.4 0 1 0 -4.8 0Z"),
        glass("M7 28.6h10a1 1 0 0 1 1 1v0.6a1 1 0 0 1 -1 1h-10a1 1 0 0 1 -1 -1v-0.6a1 1 0 0 1 1 -1Z"),
        body("M24.5 29.4h59a0.5 0.5 0 0 1 0.5 0.5v0.3a0.5 0.5 0 0 1 -0.5 0.5h-59a0.5 0.5 0 0 1 -0.5 -0.5v-0.3a0.5 0.5 0 0 1 0.5 -0.5Z"),
        body("M24.5 31.8h59a0.5 0.5 0 0 1 0.5 0.5v0.2a0.5 0.5 0 0 1 -0.5 0.5h-59a0.5 0.5 0 0 1 -0.5 -0.5v-0.2a0.5 0.5 0 0 1 0.5 -0.5Z"),
        body("M27 30h1v2.4h-1Z"),
        body("M32 30h1v2.4h-1Z"),
        body("M37 30h1v2.4h-1Z"),
        body("M42 30h1v2.4h-1Z"),
        body("M47 30h1v2.4h-1Z"),
        body("M52 30h1v2.4h-1Z"),
        body("M57 30h1v2.4h-1Z"),
        body("M62 30h1v2.4h-1Z"),
        body("M67 30h1v2.4h-1Z"),
        body("M72 30h1v2.4h-1Z"),
        body("M77 30h1v2.4h-1Z"),
        body("M82 30h1v2.4h-1Z"),
        glass("M1.8 10h1.4a0.8 0.8 0 0 1 0.8 0.8v1a0.8 0.8 0 0 1 -0.8 0.8h-1.4a0.8 0.8 0 0 1 -0.8 -0.8v-1a0.8 0.8 0 0 1 0.8 -0.8Z"),
        shade("M7.6 5a6.4 6.4 0 1 0 12.8 0a6.4 6.4 0 1 0 -12.8 0Z"),
        shade("M59.6 5a6.4 6.4 0 1 0 12.8 0a6.4 6.4 0 1 0 -12.8 0Z"),
        wheel("M9 5a5 5 0 1 0 10 0a5 5 0 1 0 -10 0Z"),
        body("M11.25 5a2.75 2.75 0 1 0 5.5 0a2.75 2.75 0 1 0 -5.5 0Z"),
        wheel("M12.96 5a1.04 1.04 0 1 0 2.08 0a1.04 1.04 0 1 0 -2.08 0Z"),
        wheel("M61 5a5 5 0 1 0 10 0a5 5 0 1 0 -10 0Z"),
        body("M63.25 5a2.75 2.75 0 1 0 5.5 0a2.75 2.75 0 1 0 -5.5 0Z"),
        wheel("M64.96 5a1.04 1.04 0 1 0 2.08 0a1.04 1.04 0 1 0 -2.08 0Z")
    )
)
private val Excavator = Vehicle(
    95f, 62f, listOf(
        wheel("M7.7 0.4h34.6a4.7 4.7 0 0 1 4.7 4.7v0a4.7 4.7 0 0 1 -4.7 4.7h-34.6a4.7 4.7 0 0 1 -4.7 -4.7v-0a4.7 4.7 0 0 1 4.7 -4.7Z"),
        body("M8.5 3h33a2.1 2.1 0 0 1 2.1 2.1v0a2.1 2.1 0 0 1 -2.1 2.1h-33a2.1 2.1 0 0 1 -2.1 -2.1v-0a2.1 2.1 0 0 1 2.1 -2.1Z"),
        body("M5.6 5.1a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0Z"),
        body("M39.2 5.1a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0Z"),
        shade("M18 9.6h14v3h-14Z"),
        body("M1 13C0 20 2 25 6 25.6L22 25.6L22 12.4L3 12.4Z"),
        body("M22 12.4L22 30L40 30L43 18L43 12.4Z"),
        glass("M25 18.6L25 28L38.4 28L40.6 18.6Z"),
        shade("M4.8 16h11.4a0.8 0.8 0 0 1 0.8 0.8v3.8a0.8 0.8 0 0 1 -0.8 0.8h-11.4a0.8 0.8 0 0 1 -0.8 -0.8v-3.8a0.8 0.8 0 0 1 0.8 -0.8Z"),
        body("M38 15L43 15L60 52C61 55 64 56.6 67 56L68 60C62 62 57 60 54.8 55Z"),
        body("M63 60L69 61.4L86 24L82 22Z"),
        shade("M45 22L58 40", 1.6f),
        shade("M62 52L79 34", 1.4f),
        body("M80 24L87.6 26.6C93 20 94 14 91 8.6L88.4 11.6L86 8.4L83.4 11.6L80.6 9C79 14 80 19 80 24Z")
    )
)
private val Tank = Vehicle(
    110f, 30f, listOf(
        body("M34 6C32 10 32 14 36 17L104 17L108 12L104 5Z"),
        wheel("M30 9.6C31 4 36 .6 42 .4L98 .4C104 .6 108 4 108 8.6L104 11L36 11Z"),
        wheel("M38.4 4.4a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0Z"),
        body("M39.77 4.4a2.23 2.23 0 1 0 4.46 0a2.23 2.23 0 1 0 -4.46 0Z"),
        wheel("M41.15 4.4a0.85 0.85 0 1 0 1.7 0a0.85 0.85 0 1 0 -1.7 0Z"),
        wheel("M47.4 4.4a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0Z"),
        body("M48.77 4.4a2.23 2.23 0 1 0 4.46 0a2.23 2.23 0 1 0 -4.46 0Z"),
        wheel("M50.15 4.4a0.85 0.85 0 1 0 1.7 0a0.85 0.85 0 1 0 -1.7 0Z"),
        wheel("M56.4 4.4a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0Z"),
        body("M57.77 4.4a2.23 2.23 0 1 0 4.46 0a2.23 2.23 0 1 0 -4.46 0Z"),
        wheel("M59.15 4.4a0.85 0.85 0 1 0 1.7 0a0.85 0.85 0 1 0 -1.7 0Z"),
        wheel("M65.4 4.4a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0Z"),
        body("M66.77 4.4a2.23 2.23 0 1 0 4.46 0a2.23 2.23 0 1 0 -4.46 0Z"),
        wheel("M68.15 4.4a0.85 0.85 0 1 0 1.7 0a0.85 0.85 0 1 0 -1.7 0Z"),
        wheel("M74.4 4.4a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0Z"),
        body("M75.77 4.4a2.23 2.23 0 1 0 4.46 0a2.23 2.23 0 1 0 -4.46 0Z"),
        wheel("M77.15 4.4a0.85 0.85 0 1 0 1.7 0a0.85 0.85 0 1 0 -1.7 0Z"),
        wheel("M83.4 4.4a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0Z"),
        body("M84.77 4.4a2.23 2.23 0 1 0 4.46 0a2.23 2.23 0 1 0 -4.46 0Z"),
        wheel("M86.15 4.4a0.85 0.85 0 1 0 1.7 0a0.85 0.85 0 1 0 -1.7 0Z"),
        wheel("M92.4 4.4a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0Z"),
        body("M93.77 4.4a2.23 2.23 0 1 0 4.46 0a2.23 2.23 0 1 0 -4.46 0Z"),
        wheel("M95.15 4.4a0.85 0.85 0 1 0 1.7 0a0.85 0.85 0 1 0 -1.7 0Z"),
        body("M34 11.6L107 11.6L105 16L36 16Z"),
        body("M52 17L48 22C52 26 58 27.4 66 27.4L92 27L98 18Z"),
        body("M1.8 21h48.4a0.8 0.8 0 0 1 0.8 0.8v0.5a0.8 0.8 0 0 1 -0.8 0.8h-48.4a0.8 0.8 0 0 1 -0.8 -0.8v-0.5a0.8 0.8 0 0 1 0.8 -0.8Z"),
        body("M25 20.3h7a1 1 0 0 1 1 1v1.5a1 1 0 0 1 -1 1h-7a1 1 0 0 1 -1 -1v-1.5a1 1 0 0 1 1 -1Z"),
        body("M73 27h7a1 1 0 0 1 1 1v0.6a1 1 0 0 1 -1 1h-7a1 1 0 0 1 -1 -1v-0.6a1 1 0 0 1 1 -1Z"),
        shade("M86.8 19.4h7.4a0.8 0.8 0 0 1 0.8 0.8v3.4a0.8 0.8 0 0 1 -0.8 0.8h-7.4a0.8 0.8 0 0 1 -0.8 -0.8v-3.4a0.8 0.8 0 0 1 0.8 -0.8Z"),
        body("M94 26L97 30", 0.6f)
    )
)
private val Locomotive = Vehicle(
    190f, 42.5f, listOf(
        body("M2 8C2 18 6 32 14 37.4L176 37.4C184 32 188 18 188 8Z"),
        glass("M7.4 22C9 28 12 33 15.6 35L24 35L24 22Z"),
        glass("M182.6 22C181 28 178 33 174.4 35L166 35L166 22Z"),
        shade("M29 11h4a1 1 0 0 1 1 1v20a1 1 0 0 1 -1 1h-4a1 1 0 0 1 -1 -1v-20a1 1 0 0 1 1 -1Z"),
        shade("M157 11h4a1 1 0 0 1 1 1v20a1 1 0 0 1 -1 1h-4a1 1 0 0 1 -1 -1v-20a1 1 0 0 1 1 -1Z"),
        shade("M43 25h13a1 1 0 0 1 1 1v5a1 1 0 0 1 -1 1h-13a1 1 0 0 1 -1 -1v-5a1 1 0 0 1 1 -1Z"),
        shade("M61.4 25h13a1 1 0 0 1 1 1v5a1 1 0 0 1 -1 1h-13a1 1 0 0 1 -1 -1v-5a1 1 0 0 1 1 -1Z"),
        shade("M79.8 25h13a1 1 0 0 1 1 1v5a1 1 0 0 1 -1 1h-13a1 1 0 0 1 -1 -1v-5a1 1 0 0 1 1 -1Z"),
        shade("M98.2 25h13a1 1 0 0 1 1 1v5a1 1 0 0 1 -1 1h-13a1 1 0 0 1 -1 -1v-5a1 1 0 0 1 1 -1Z"),
        shade("M116.6 25h13a1 1 0 0 1 1 1v5a1 1 0 0 1 -1 1h-13a1 1 0 0 1 -1 -1v-5a1 1 0 0 1 1 -1Z"),
        shade("M135 25h13a1 1 0 0 1 1 1v5a1 1 0 0 1 -1 1h-13a1 1 0 0 1 -1 -1v-5a1 1 0 0 1 1 -1Z"),
        shade("M39 15h112a1 1 0 0 1 1 1v0.2a1 1 0 0 1 -1 1h-112a1 1 0 0 1 -1 -1v-0.2a1 1 0 0 1 1 -1Z"),
        glass("M4 12h4a1 1 0 0 1 1 1v1a1 1 0 0 1 -1 1h-4a1 1 0 0 1 -1 -1v-1a1 1 0 0 1 1 -1Z"),
        glass("M182 12h4a1 1 0 0 1 1 1v1a1 1 0 0 1 -1 1h-4a1 1 0 0 1 -1 -1v-1a1 1 0 0 1 1 -1Z"),
        body("M40 37.4L52 42L64 37.4", 1.2f),
        body("M44 42L60 42", 1.2f),
        body("M131 37h22a1 1 0 0 1 1 1v0.6a1 1 0 0 1 -1 1h-22a1 1 0 0 1 -1 -1v-0.6a1 1 0 0 1 1 -1Z"),
        wheel("M24 4.6h40a2 2 0 0 1 2 2v1a2 2 0 0 1 -2 2h-40a2 2 0 0 1 -2 -2v-1a2 2 0 0 1 2 -2Z"),
        wheel("M126 4.6h40a2 2 0 0 1 2 2v1a2 2 0 0 1 -2 2h-40a2 2 0 0 1 -2 -2v-1a2 2 0 0 1 2 -2Z"),
        wheel("M24.8 6.2a6.2 6.2 0 1 0 12.4 0a6.2 6.2 0 1 0 -12.4 0Z"),
        body("M27.59 6.2a3.41 3.41 0 1 0 6.82 0a3.41 3.41 0 1 0 -6.82 0Z"),
        wheel("M29.7 6.2a1.3 1.3 0 1 0 2.6 0a1.3 1.3 0 1 0 -2.6 0Z"),
        wheel("M50.8 6.2a6.2 6.2 0 1 0 12.4 0a6.2 6.2 0 1 0 -12.4 0Z"),
        body("M53.59 6.2a3.41 3.41 0 1 0 6.82 0a3.41 3.41 0 1 0 -6.82 0Z"),
        wheel("M55.7 6.2a1.3 1.3 0 1 0 2.6 0a1.3 1.3 0 1 0 -2.6 0Z"),
        wheel("M126.8 6.2a6.2 6.2 0 1 0 12.4 0a6.2 6.2 0 1 0 -12.4 0Z"),
        body("M129.59 6.2a3.41 3.41 0 1 0 6.82 0a3.41 3.41 0 1 0 -6.82 0Z"),
        wheel("M131.7 6.2a1.3 1.3 0 1 0 2.6 0a1.3 1.3 0 1 0 -2.6 0Z"),
        wheel("M152.8 6.2a6.2 6.2 0 1 0 12.4 0a6.2 6.2 0 1 0 -12.4 0Z"),
        body("M155.59 6.2a3.41 3.41 0 1 0 6.82 0a3.41 3.41 0 1 0 -6.82 0Z"),
        wheel("M157.7 6.2a1.3 1.3 0 1 0 2.6 0a1.3 1.3 0 1 0 -2.6 0Z"),
        shade("M77.4 2.8h35.2a1.4 1.4 0 0 1 1.4 1.4v2.8a1.4 1.4 0 0 1 -1.4 1.4h-35.2a1.4 1.4 0 0 1 -1.4 -1.4v-2.8a1.4 1.4 0 0 1 1.4 -1.4Z")
    )
)
private val Airliner = Vehicle(
    395f, 125.5f, listOf(
        body("M4 36C6 46 18 54 36 56L330 57C352 58 374 62 394 62L392 58C370 46 340 32 312 28L40 26C18 27 5 30 4 36Z"),
        body("M312 56L352 122L378 124L362 60Z"),
        shade("M334 50L372 66L392 67L376 50Z"),
        glass("M10 44L30 44L28 50C20 49 14 47 10 44Z"),
        shade("M47.4 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M55 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M62.6 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M70.2 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M77.8 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M85.4 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M93 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M100.6 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M108.2 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M115.8 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M123.4 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M131 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M138.6 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M146.2 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M153.8 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M161.4 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M169 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M176.6 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M184.2 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M191.8 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M199.4 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M207 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M214.6 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M222.2 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M229.8 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M237.4 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M245 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M252.6 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M260.2 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M267.8 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M275.4 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M283 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M290.6 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M298.2 43h0.6a1.4 1.4 0 0 1 1.4 1.4v2a1.4 1.4 0 0 1 -1.4 1.4h-0.6a1.4 1.4 0 0 1 -1.4 -1.4v-2a1.4 1.4 0 0 1 1.4 -1.4Z"),
        shade("M150 34L226 24L262 26L190 40Z"),
        body("M158 14h24a8 8 0 0 1 8 8v1a8 8 0 0 1 -8 8h-24a8 8 0 0 1 -8 -8v-1a8 8 0 0 1 8 -8Z"),
        shade("M154 14h1a4 4 0 0 1 4 4v9a4 4 0 0 1 -4 4h-1a4 4 0 0 1 -4 -4v-9a4 4 0 0 1 4 -4Z"),
        body("M64 27L64 6", 3f),
        body("M214 26L214 6", 4f),
        wheel("M59 5a5 5 0 1 0 10 0a5 5 0 1 0 -10 0Z"),
        body("M61.25 5a2.75 2.75 0 1 0 5.5 0a2.75 2.75 0 1 0 -5.5 0Z"),
        wheel("M62.96 5a1.04 1.04 0 1 0 2.08 0a1.04 1.04 0 1 0 -2.08 0Z"),
        wheel("M202 6a6 6 0 1 0 12 0a6 6 0 1 0 -12 0Z"),
        body("M204.7 6a3.3 3.3 0 1 0 6.6 0a3.3 3.3 0 1 0 -6.6 0Z"),
        wheel("M206.75 6a1.25 1.25 0 1 0 2.5 0a1.25 1.25 0 1 0 -2.5 0Z"),
        wheel("M215 6a6 6 0 1 0 12 0a6 6 0 1 0 -12 0Z"),
        body("M217.7 6a3.3 3.3 0 1 0 6.6 0a3.3 3.3 0 1 0 -6.6 0Z"),
        wheel("M219.75 6a1.25 1.25 0 1 0 2.5 0a1.25 1.25 0 1 0 -2.5 0Z")
    )
)
private val Plane = Vehicle(
    707f, 194f, listOf(
        body("M6 62C10 78 22 90 40 98C62 113 132 115 184 97L560 92C610 94 650 100 706 104L702 97C650 78 600 58 560 50L70 44C34 46 8 52 6 62Z"),
        body("M566 90L648 192L688 194L650 100Z"),
        shade("M604 84L668 108L702 109L668 82Z"),
        glass("M38 90L60 91L62 101C52 100 43 96 38 90Z"),
        shade("M76 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M86 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M96 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M106 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M116 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M126 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M136 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M146 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M156 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M166 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M176 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M186 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M196 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M206 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M216 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M226 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M236 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M246 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M256 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M266 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M276 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M286 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M296 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M306 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M316 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M326 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M336 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M346 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M356 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M366 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M376 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M386 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M396 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M406 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M416 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M426 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M436 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M446 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M456 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M466 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M476 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M486 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M496 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M506 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M516 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M526 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M536 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M546 72h0.6a2 2 0 0 1 2 2v2.6a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.6a2 2 0 0 1 2 -2Z"),
        shade("M76 97h0.6a2 2 0 0 1 2 2v2.2a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.2a2 2 0 0 1 2 -2Z"),
        shade("M85.4 97h0.6a2 2 0 0 1 2 2v2.2a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.2a2 2 0 0 1 2 -2Z"),
        shade("M94.8 97h0.6a2 2 0 0 1 2 2v2.2a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.2a2 2 0 0 1 2 -2Z"),
        shade("M104.2 97h0.6a2 2 0 0 1 2 2v2.2a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.2a2 2 0 0 1 2 -2Z"),
        shade("M113.6 97h0.6a2 2 0 0 1 2 2v2.2a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.2a2 2 0 0 1 2 -2Z"),
        shade("M123 97h0.6a2 2 0 0 1 2 2v2.2a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.2a2 2 0 0 1 2 -2Z"),
        shade("M132.4 97h0.6a2 2 0 0 1 2 2v2.2a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.2a2 2 0 0 1 2 -2Z"),
        shade("M141.8 97h0.6a2 2 0 0 1 2 2v2.2a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.2a2 2 0 0 1 2 -2Z"),
        shade("M151.2 97h0.6a2 2 0 0 1 2 2v2.2a2 2 0 0 1 -2 2h-0.6a2 2 0 0 1 -2 -2v-2.2a2 2 0 0 1 2 -2Z"),
        shade("M250 62L400 38L470 42L330 72Z"),
        body("M244 24h38a12 12 0 0 1 12 12v2a12 12 0 0 1 -12 12h-38a12 12 0 0 1 -12 -12v-2a12 12 0 0 1 12 -12Z"),
        shade("M238 24h1a6 6 0 0 1 6 6v14a6 6 0 0 1 -6 6h-1a6 6 0 0 1 -6 -6v-14a6 6 0 0 1 6 -6Z"),
        body("M341 28h36a11 11 0 0 1 11 11v2a11 11 0 0 1 -11 11h-36a11 11 0 0 1 -11 -11v-2a11 11 0 0 1 11 -11Z"),
        shade("M335 28h2a5 5 0 0 1 5 5v14a5 5 0 0 1 -5 5h-2a5 5 0 0 1 -5 -5v-14a5 5 0 0 1 5 -5Z"),
        body("M96 46L96 10", 5f),
        body("M330 44L330 10", 6f),
        body("M372 44L372 10", 6f),
        wheel("M87 9a9 9 0 1 0 18 0a9 9 0 1 0 -18 0Z"),
        body("M91.05 9a4.95 4.95 0 1 0 9.9 0a4.95 4.95 0 1 0 -9.9 0Z"),
        wheel("M94.12 9a1.88 1.88 0 1 0 3.76 0a1.88 1.88 0 1 0 -3.76 0Z"),
        wheel("M311 9a9 9 0 1 0 18 0a9 9 0 1 0 -18 0Z"),
        body("M315.05 9a4.95 4.95 0 1 0 9.9 0a4.95 4.95 0 1 0 -9.9 0Z"),
        wheel("M318.12 9a1.88 1.88 0 1 0 3.76 0a1.88 1.88 0 1 0 -3.76 0Z"),
        wheel("M332 9a9 9 0 1 0 18 0a9 9 0 1 0 -18 0Z"),
        body("M336.05 9a4.95 4.95 0 1 0 9.9 0a4.95 4.95 0 1 0 -9.9 0Z"),
        wheel("M339.12 9a1.88 1.88 0 1 0 3.76 0a1.88 1.88 0 1 0 -3.76 0Z"),
        wheel("M355 9a9 9 0 1 0 18 0a9 9 0 1 0 -18 0Z"),
        body("M359.05 9a4.95 4.95 0 1 0 9.9 0a4.95 4.95 0 1 0 -9.9 0Z"),
        wheel("M362.12 9a1.88 1.88 0 1 0 3.76 0a1.88 1.88 0 1 0 -3.76 0Z"),
        wheel("M376 9a9 9 0 1 0 18 0a9 9 0 1 0 -18 0Z"),
        body("M380.05 9a4.95 4.95 0 1 0 9.9 0a4.95 4.95 0 1 0 -9.9 0Z"),
        wheel("M383.12 9a1.88 1.88 0 1 0 3.76 0a1.88 1.88 0 1 0 -3.76 0Z")
    )
)
private val Rocket = Vehicle(
    60f, 700f, listOf(
        body("M12 22h37v530h-37Z"),
        body("M4 574C4 566 12 560 12 552L49 552C49 560 57 566 57 574L57 640C56 668 44 690 30.5 700C17 690 5 668 4 640Z"),
        shade("M12 418h37v34h-37Z"),
        shade("M12 540h37v8h-37Z"),
        shade("M4 604h53v5h-53Z"),
        body("M7 426h3a2 2 0 0 1 2 2v10a2 2 0 0 1 -2 2h-3a2 2 0 0 1 -2 -2v-10a2 2 0 0 1 2 -2Z"),
        body("M51 426h3a2 2 0 0 1 2 2v10a2 2 0 0 1 -2 2h-3a2 2 0 0 1 -2 -2v-10a2 2 0 0 1 2 -2Z"),
        shade("M12 90L2 24L12 22Z"),
        shade("M49 90L59 24L49 22Z"),
        shade("M15 22L12.6 6L20.4 6L18 22Z"),
        shade("M23 22L20.6 6L28.4 6L26 22Z"),
        shade("M31 22L28.6 6L36.4 6L34 22Z"),
        shade("M39 22L36.6 6L44.4 6L42 22Z")
    )
)
