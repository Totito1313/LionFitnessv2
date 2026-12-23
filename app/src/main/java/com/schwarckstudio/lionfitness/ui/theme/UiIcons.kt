package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Íconos de trazo de la interfaz, en una rejilla de 24 dp y con el mismo grosor. Completan a
 * [SamsungIcons], donde faltaban estos o salían como un disco lleno al teñirlos.
 */
object UiIcons {
    val Check by lazy { stroke("Check", "M5 12.6l4.6 4.6L19.2 7.4", width = 2.2f) }
    val Close by lazy { stroke("Close", "M6.2 6.2l11.6 11.6M17.8 6.2L6.2 17.8") }
    val Back by lazy { stroke("Back", "M14.8 5l-7 7 7 7") }
    val ChevronRight by lazy { stroke("ChevronRight", "M9.4 5.5l6.4 6.5-6.4 6.5") }
    val ChevronDown by lazy { stroke("ChevronDown", "M5.5 9.2l6.5 6.4 6.5-6.4") }
    val ArrowUp by lazy { stroke("ArrowUp", "M12 19.5V5M5.8 11.2L12 5l6.2 6.2") }
    val ArrowDown by lazy { stroke("ArrowDown", "M12 4.5V19M5.8 12.8L12 19l6.2-6.2") }
    val Drag by lazy { stroke("Drag", "M5 9h14M5 15h14") }
    val Plus by lazy { stroke("Plus", "M12 5v14M5 12h14") }
    val Minus by lazy { stroke("Minus", "M5 12h14") }
    val More by lazy { fill("More", "M12 4.2a1.7 1.7 0 1 0 0 3.4 1.7 1.7 0 0 0 0-3.4zM12 10.3a1.7 1.7 0 1 0 0 3.4 1.7 1.7 0 0 0 0-3.4zM12 16.4a1.7 1.7 0 1 0 0 3.4 1.7 1.7 0 0 0 0-3.4z") }

    val Play by lazy { fill("Play", "M7.6 5.2v13.6a.9.9 0 0 0 1.4.8l10.4-6.8a.9.9 0 0 0 0-1.6L9 4.4a.9.9 0 0 0-1.4.8z") }
    val Pause by lazy { fill("Pause", "M8 5h1.6A1 1 0 0 1 10.6 6v12a1 1 0 0 1-1 1H8a1 1 0 0 1-1-1V6a1 1 0 0 1 1-1zM14.4 5H16a1 1 0 0 1 1 1v12a1 1 0 0 1-1 1h-1.6a1 1 0 0 1-1-1V6a1 1 0 0 1 1-1z") }
    val Skip by lazy { stroke("Skip", "M6 5.8v12.4l8.8-6.2zM18.2 5.8v12.4") }
    /** Darse la vuelta: dos flechas en sentidos contrarios. */
    val Turn by lazy { stroke("Turn", "M4.5 9h14M15 5.5L18.5 9 15 12.5M19.5 15h-14M9 11.5L5.5 15 9 18.5") }
    val Repeat by lazy { stroke("Repeat", "M5 10.5V9a3.5 3.5 0 0 1 3.5-3.5H18M15.2 2.7L18 5.5l-2.8 2.8M19 13.5V15a3.5 3.5 0 0 1-3.5 3.5H6M8.8 21.3L6 18.5l2.8-2.8") }
    val Undo by lazy { stroke("Undo", "M8.5 5L4.5 9l4 4M4.5 9h9.5a5 5 0 0 1 0 10H9") }

    val Timer by lazy { stroke("Timer", "M12 5.2a7.8 7.8 0 1 0 0 15.6 7.8 7.8 0 0 0 0-15.6zM12 9v4.2l2.6 1.6M9.6 2.6h4.8") }
    val Clock by lazy { stroke("Clock", "M12 3.5a8.5 8.5 0 1 0 0 17 8.5 8.5 0 0 0 0-17zM12 7.4V12l3.1 2") }
    val History by lazy { stroke("History", "M4.6 9.4A8 8 0 1 1 4 12.6M4 4.8v4.8h4.8M12 8.2v4.3l2.9 1.7") }
    val Calendar by lazy { stroke("Calendar", "M5.5 5.5h13A1.5 1.5 0 0 1 20 7v11.5a1.5 1.5 0 0 1-1.5 1.5h-13A1.5 1.5 0 0 1 4 18.5V7a1.5 1.5 0 0 1 1.5-1.5zM4 10h16M8 3.2v4M16 3.2v4") }

    val Bell by lazy { stroke("Bell", "M6.2 10a5.8 5.8 0 0 1 11.6 0c0 4.6 1.9 6.2 1.9 6.2H4.3S6.2 14.6 6.2 10ZM10 19.3a2.2 2.2 0 0 0 4 0") }
    val Barbell by lazy { stroke("Barbell", "M7.2 6.5v11M16.8 6.5v11M4 9v6M20 9v6M7.2 12h9.6", width = 2f) }
    val Plates by lazy { stroke("Plates", "M12 3.5a8.5 8.5 0 1 0 0 17 8.5 8.5 0 0 0 0-17zM12 9.6a2.4 2.4 0 1 0 0 4.8 2.4 2.4 0 0 0 0-4.8zM12 6.3a5.7 5.7 0 0 1 5.7 5.7") }
    val Weight by lazy { stroke("Weight", "M8.2 8.6h7.6a2 2 0 0 1 2 1.7l1.2 7.4a2 2 0 0 1-2 2.3H7a2 2 0 0 1-2-2.3l1.2-7.4a2 2 0 0 1 2-1.7zM9.3 8.6a3 3 0 1 1 5.4 0") }
    val Flame by lazy { stroke("Flame", "M12 3.2c.7 3.1-5 5.5-5 10.6a5 5 0 0 0 10 0c0-2-1-3.5-1.9-4.5-.3 1.3-1 2-1.8 2.2.5-2.6-.1-6.1-1.3-8.3z") }
    val Trophy by lazy { stroke("Trophy", "M7.5 4.5h9v5.2a4.5 4.5 0 0 1-9 0zM7.5 6H4.6v1.4a3.2 3.2 0 0 0 3.2 3.2M16.5 6h2.9v1.4a3.2 3.2 0 0 1-3.2 3.2M12 14.2v3.5M8.6 19.7h6.8") }
    val Target by lazy { stroke("Target", "M12 3.5a8.5 8.5 0 1 0 0 17 8.5 8.5 0 0 0 0-17zM12 7.7a4.3 4.3 0 1 0 0 8.6 4.3 4.3 0 0 0 0-8.6zM12 11.9v.2") }
    val Level by lazy { stroke("Level", "M6 18.5v-3.5M12 18.5V10.5M18 18.5V5.5", width = 2.6f) }
    val Trend by lazy { stroke("Trend", "M3.5 16.5l5.5-5.5 4 4 7.5-7.5M15.5 7.5h5v5") }
    val Layers by lazy { stroke("Layers", "M12 4l8.5 4.3L12 12.6 3.5 8.3zM4 12.4l8 4.1 8-4.1M4 16.2l8 4.1 8-4.1") }
    val Ruler by lazy { stroke("Ruler", "M4.2 15.2L15.2 4.2l4.6 4.6L8.8 19.8zM7.6 11.8l1.9 1.9M10.6 8.8l2.6 2.6M13.6 5.8l1.9 1.9") }
    val Drop by lazy { stroke("Drop", "M12 3.8s6 6.2 6 10.4a6 6 0 0 1-12 0C6 10 12 3.8 12 3.8z") }
    val Scale by lazy { stroke("Scale", "M6 4.5h12A1.5 1.5 0 0 1 19.5 6v12a1.5 1.5 0 0 1-1.5 1.5H6A1.5 1.5 0 0 1 4.5 18V6A1.5 1.5 0 0 1 6 4.5zM8 10.3a5.4 5.4 0 0 1 8 0l-2.3 2.2h-3.4z") }

    val Search by lazy { stroke("Search", "M11 4a7 7 0 1 0 0 14 7 7 0 0 0 0-14zM16.2 16.2l4.3 4.3") }
    val Filter by lazy { stroke("Filter", "M4 7h16M7 12h10M10 17h4") }
    val Edit by lazy { stroke("Edit", "M14.6 5.6l3.8 3.8L8.6 19.2l-4.4.6.6-4.4zM12.4 7.8l3.8 3.8") }
    val Copy by lazy { stroke("Copy", "M9.5 8.5H18a1.5 1.5 0 0 1 1.5 1.5v8.5A1.5 1.5 0 0 1 18 20H9.5A1.5 1.5 0 0 1 8 18.5V10a1.5 1.5 0 0 1 1.5-1.5zM16 8.5v-3A1.5 1.5 0 0 0 14.5 4H6a1.5 1.5 0 0 0-1.5 1.5V14A1.5 1.5 0 0 0 6 15.5h2") }
    val Share by lazy { stroke("Share", "M12 15V4M8 7.6L12 3.6l4 4M6 12v6.5A1.5 1.5 0 0 0 7.5 20h9a1.5 1.5 0 0 0 1.5-1.5V12") }
    val Save by lazy { stroke("Save", "M12 4v10.2M8 10.4l4 3.9 4-3.9M4.8 15.6V18a2 2 0 0 0 2 2h10.4a2 2 0 0 0 2-2v-2.4") }
    val Trash by lazy { stroke("Trash", "M4.5 7h15M9.5 7V4.6h5V7M6.5 7l.8 11.6A1.5 1.5 0 0 0 8.8 20h6.4a1.5 1.5 0 0 0 1.5-1.4L17.5 7M10.2 10.8v5.4M13.8 10.8v5.4") }
    val Note by lazy { stroke("Note", "M6.5 4h11A1.5 1.5 0 0 1 19 5.5v13a1.5 1.5 0 0 1-1.5 1.5h-11A1.5 1.5 0 0 1 5 18.5v-13A1.5 1.5 0 0 1 6.5 4zM8.5 9h7M8.5 13h4.5") }
    val Info by lazy { stroke("Info", "M12 3.5a8.5 8.5 0 1 0 0 17 8.5 8.5 0 0 0 0-17zM12 11.2v5M12 7.9v.1") }
    val Warning by lazy { stroke("Warning", "M10.6 4.9L3.4 17.4A1.6 1.6 0 0 0 4.8 19.8h14.4a1.6 1.6 0 0 0 1.4-2.4L13.4 4.9a1.6 1.6 0 0 0-2.8 0zM12 9.6v4.2M12 16.5v.1") }
    val Camera by lazy { stroke("Camera", "M5 7.5h2.7l1.5-2.3h5.6l1.5 2.3H19A1.5 1.5 0 0 1 20.5 9v8.5A1.5 1.5 0 0 1 19 19H5a1.5 1.5 0 0 1-1.5-1.5V9A1.5 1.5 0 0 1 5 7.5zM12 9.7a3.3 3.3 0 1 0 0 6.6 3.3 3.3 0 0 0 0-6.6z") }

    // Cosas que pesan, para comparar un volumen
    val Bicycle by lazy { stroke("Bicycle", "M6 12.5a3.7 3.7 0 1 0 0 7.4 3.7 3.7 0 0 0 0-7.4zM18 12.5a3.7 3.7 0 1 0 0 7.4 3.7 3.7 0 0 0 0-7.4zM6 16.2h6.6l3-7.2H9.4zM9.4 9l3.2 7.2M8.2 6.4h2.4M9.4 9L8.8 6.4M18 16.2L15 5.8h2.6") }
    val Fridge by lazy { stroke("Fridge", "M7.5 3.5h9A1.5 1.5 0 0 1 18 5v14a1.5 1.5 0 0 1-1.5 1.5h-9A1.5 1.5 0 0 1 6 19V5a1.5 1.5 0 0 1 1.5-1.5zM6 9.8h12M9 6v1.4M9 12.6v3.2") }
    val Lion by lazy { stroke("Lion", "M12 3l2 1.9 2.7-.6.7 2.7 2.7.8-.7 2.7L21 12l-1.6 1.5.7 2.7-2.7.8-.7 2.7-2.7-.6L12 21l-2-1.9-2.7.6-.7-2.7-2.7-.8.7-2.7L3 12l1.6-1.5-.7-2.7 2.7-.8.7-2.7 2.7.6zM12 7.6a4.4 4.4 0 1 0 0 8.8 4.4 4.4 0 0 0 0-8.8zM10.3 11v.1M13.7 11v.1M11.2 13.1h1.6L12 14z") }
    val Piano by lazy { stroke("Piano", "M4 11h16v3.8H4zM6 14.8V20M18 14.8V20M12 14.8V20M5.2 11C5.2 7.2 7.8 4.6 11 4.6c2.6 0 2.6 2.3 4.6 2.8 2.2.5 3.2 1.6 3.2 3.6M7.5 13h7") }
    val Car by lazy { stroke("Car", "M4.9 16.5H3.6V13l1.8-1L7.4 7.9A1.5 1.5 0 0 1 8.8 7h6.4a1.5 1.5 0 0 1 1.4.9l2 4.1 1.8 1v3.5h-1.3M9 16.5h6M5.4 12h13.2M7 14.6a1.9 1.9 0 1 0 0 3.8 1.9 1.9 0 0 0 0-3.8zM17 14.6a1.9 1.9 0 1 0 0 3.8 1.9 1.9 0 0 0 0-3.8z") }
    val Helicopter by lazy { stroke("Helicopter", "M6.5 5h13M13 5v2.8M10 7.8h4.5a5.7 5.7 0 0 1 5.7 5.7 1.8 1.8 0 0 1-1.8 1.8H12.4L9.6 12.2H3.6V8.8M14.6 7.8v4.6h5.4M12.6 15.3v3M17 15.3v3M10.4 18.3h8.8") }
    val Elephant by lazy { stroke("Elephant", "M3.8 18.6v-6.3A5.3 5.3 0 0 1 9.1 7h4.5a4.3 4.3 0 0 1 4.3 4.3v4.4a1.3 1.3 0 0 0 2.6 0v-.9M13.4 7.1c-1.7 1.5-1.6 5.1.6 5.7 1.5.4 2.4-.9 2.4-2.2M3.8 18.6h2.8v-3.2h4.6v3.2H14v-5.8M16.7 10v.1") }
    val Bus by lazy { stroke("Bus", "M6 4.2h12a1.5 1.5 0 0 1 1.5 1.5v11.8h-15V5.7A1.5 1.5 0 0 1 6 4.2zM4.5 12.4h15M4.5 7h15M12 7v5.4M6.8 17.5V20M17.2 17.5V20M7.5 15v.1M16.5 15v.1") }
    val Whale by lazy { stroke("Whale", "M3.5 12.6c0 4 3.1 6.4 7.4 6.4 5 0 8.4-2.7 8.8-7.8M19.7 11.2c-1.7 0-2.8-.9-2.9-2.6 1.3 0 2.3.4 2.9 1.3.6-.9 1.6-1.3 2.8-1.3-.1 1.7-1.1 2.6-2.8 2.6zM3.5 12.6c2-1.7 4.9-2 7.3-.7 2.2 1.2 4.2 1.4 6.2.5M7 14.8v.1M7.4 8.2V6.4C7 5.3 6 4.8 4.9 5M7.4 6.4C7.8 5.3 8.8 4.8 9.9 5") }
    val Truck by lazy { stroke("Truck", "M5.1 16H3.5V6.5h10V16H8.9M13.5 9.5h3.6l3.4 3.4V16h-1.3M13.5 16h1.9M7 14.2a1.9 1.9 0 1 0 0 3.8 1.9 1.9 0 0 0 0-3.8zM17.3 14.2a1.9 1.9 0 1 0 0 3.8 1.9 1.9 0 0 0 0-3.8z") }
    val Plane by lazy { stroke("Plane", "M12 3.2c1 0 1.6 1 1.6 2.4v3.6l6.9 4.3v2l-6.9-2.1v4l2 1.5v1.4l-3.6-.9-3.6.9v-1.4l2-1.5v-4l-6.9 2.1v-2l6.9-4.3V5.6c0-1.4.6-2.4 1.6-2.4z") }
    val Tower by lazy { stroke("Tower", "M12 2.8v2.7M12 5.5C11.6 11 9.6 16.6 6.4 20.6M12 5.5c.4 5.5 2.4 11.1 5.6 15.1M9.5 14.2h5M10.7 10h2.6M5.2 20.6h3.6M15.2 20.6h3.6M8.8 20.6c.2-2 1.5-3.2 3.2-3.2s3 1.2 3.2 3.2") }

    val Heart by lazy { stroke("Heart", HEART) }
    val HeartFilled by lazy { fill("HeartFilled", HEART) }
    val User by lazy { stroke("User", "M12 4a3.8 3.8 0 1 0 0 7.6A3.8 3.8 0 0 0 12 4zM4.8 20a7.2 7.2 0 0 1 14.4 0") }
    val Users by lazy { stroke("Users", "M9 5a3.3 3.3 0 1 0 0 6.6A3.3 3.3 0 0 0 9 5zM2.8 19a6.2 6.2 0 0 1 12.4 0M15.6 5.2a3.3 3.3 0 0 1 0 6.2M17.6 13.5a6.2 6.2 0 0 1 3.6 5.5") }
    val News by lazy { stroke("News", "M4.5 4.5H16v13a2 2 0 0 0 2 2H6.5a2 2 0 0 1-2-2zM16 9h3.5v8.7a1.7 1.7 0 0 1-1.7 1.8M7.5 8.5H13M7.5 12H13M7.5 15.5h3") }
    val Sparkle by lazy { stroke("Sparkle", "M11 4.5l1.9 5.1 5.1 1.9-5.1 1.9L11 18.5l-1.9-5.1L4 11.5l5.1-1.9zM18.5 3.5v3.6M16.7 5.3h3.6") }
    val Mail by lazy { stroke("Mail", "M5 5.5h14A1.5 1.5 0 0 1 20.5 7v10a1.5 1.5 0 0 1-1.5 1.5H5A1.5 1.5 0 0 1 3.5 17V7A1.5 1.5 0 0 1 5 5.5zM4 7.2l8 5.8 8-5.8") }
    val Lock by lazy { stroke("Lock", "M7 10.5h10a1.5 1.5 0 0 1 1.5 1.5v6.5A1.5 1.5 0 0 1 17 20H7a1.5 1.5 0 0 1-1.5-1.5V12A1.5 1.5 0 0 1 7 10.5zM8.2 10.5V8a3.8 3.8 0 0 1 7.6 0v2.5") }
    val Eye by lazy { stroke("Eye", EYE) }
    val EyeOff by lazy { stroke("EyeOff", EYE + "M4.5 4.5l15 15") }

    /** Todos, para el catálogo. */
    val all: List<ImageVector> by lazy {
        listOf(
            Check, Close, Back, ChevronRight, ChevronDown, ArrowUp, ArrowDown, Drag, Plus, Minus, More, Play,
            Pause, Skip, Turn, Repeat, Undo, Timer, Clock, History, Calendar, Bell, Barbell,
            Plates, Weight, Flame, Trophy, Target, Level, Trend, Layers, Ruler, Drop,
            Scale, Search, Filter, Edit, Copy, Share, Save, Trash, Note, Info, Warning,
            Camera, Heart, HeartFilled, User, Users, News, Sparkle, Mail, Lock, Eye,
            EyeOff
        )
    }

    private const val HEART = "M12 19.6S4.2 15 4.2 9.3A4.1 4.1 0 0 1 12 7.4a4.1 4.1 0 0 1 7.8 1.9C19.8 15 12 19.6 12 19.6z"
    private const val EYE = "M2.8 12S6.2 5.8 12 5.8 21.2 12 21.2 12 17.8 18.2 12 18.2 2.8 12 2.8 12zM12 9.4a2.6 2.6 0 1 0 0 5.2 2.6 2.6 0 0 0 0-5.2z"

    private fun stroke(name: String, path: String, width: Float = 1.7f): ImageVector =
        builder(name).addPath(
            pathData = addPathNodes(path),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ).build()

    private fun fill(name: String, path: String): ImageVector =
        builder(name).addPath(pathData = addPathNodes(path), fill = SolidColor(Color.Black)).build()

    private fun builder(name: String) = ImageVector.Builder(
        name = "Ui.$name",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    )
}
