package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object SamsungIcons {
    
    val Bolt: ImageVector
        get() = ImageVector.Builder(
            name = "Bolt",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Path 1
            path(
                fill = SolidColor(Color.White),
                fillAlpha = 1f,
                stroke = null,
                strokeAlpha = 1f,
                strokeLineWidth = 1.0f,
                strokeLineCap = StrokeCap.Butt,
                strokeLineJoin = StrokeJoin.Miter,
                strokeLineMiter = 1.0f,
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(13.3729f, 10.0288f)
                lineTo(16.9243f, 10.0289f)
                lineTo(6.43799f, 21.0519f)
                lineTo(10.3823f, 12.2869f)
                lineTo(13.3729f, 10.0288f)
                close()
            }
            // Path 2
            path(
                fill = SolidColor(Color.White),
                fillAlpha = 1f,
                stroke = null,
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(8.8172f, 3.5f)
                lineTo(6f, 12.2871f)
                horizontalLineTo(10.3824f)
                lineTo(14.966f, 3.5f)
                horizontalLineTo(8.8172f)
                close()
            }
            // Path 3
            path(
                fill = SolidColor(Color.White),
                fillAlpha = 1f,
                stroke = null,
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(10.3823f, 12.287f)
                lineTo(13.3729f, 10.0287f)
                horizontalLineTo(11.5581f)
                lineTo(10.3823f, 12.287f)
                close()
            }
        }.build()

    val Time: ImageVector
        get() = ImageVector.Builder(
            name = "Time",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Path 1 (Blue Circle)
            path(
                fill = SolidColor(Color(0xFF64C5F9)),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(18.9f, 12f)
                curveTo(18.9f, 13.83f, 18.173f, 15.585f, 16.879f, 16.879f)
                curveTo(15.585f, 18.173f, 13.83f, 18.9f, 12f, 18.9f)
                curveTo(10.17f, 18.9f, 8.41497f, 18.173f, 7.12097f, 16.879f)
                curveTo(5.82697f, 15.585f, 5.10001f, 13.83f, 5.10001f, 12f)
                curveTo(5.10001f, 10.17f, 5.82697f, 8.41494f, 7.12097f, 7.12094f)
                curveTo(8.41497f, 5.82694f, 10.17f, 5.09998f, 12f, 5.09998f)
                curveTo(13.83f, 5.09998f, 15.585f, 5.82694f, 16.879f, 7.12094f)
                curveTo(18.173f, 8.41494f, 18.9f, 10.17f, 18.9f, 12f)
                close()
            }
            // Path 2 (White Detail 1)
            path(
                fill = SolidColor(Color(0xFFFCFCFC)),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(15.696f, 8.30102f)
                curveTo(15.495f, 8.10002f, 15.1695f, 8.10002f, 14.9685f, 8.30102f)
                lineTo(11.6955f, 11.574f)
                curveTo(11.4945f, 11.775f, 11.4945f, 12.1005f, 11.6955f, 12.3015f)
                curveTo(11.8965f, 12.5025f, 12.222f, 12.5025f, 12.423f, 12.3015f)
                lineTo(15.696f, 9.02852f)
                curveTo(15.8955f, 8.82752f, 15.8955f, 8.50202f, 15.696f, 8.30102f)
                close()
            }
            // Path 3 (White Detail 2)
            path(
                fill = SolidColor(Color(0xFFFCFCFC)),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(9.36599f, 9.36596f)
                curveTo(9.56699f, 9.16496f, 9.89249f, 9.16496f, 10.0935f, 9.36596f)
                lineTo(12.276f, 11.5485f)
                curveTo(12.4755f, 11.7495f, 12.4755f, 12.075f, 12.276f, 12.276f)
                curveTo(12.075f, 12.477f, 11.7495f, 12.477f, 11.5485f, 12.276f)
                lineTo(9.36599f, 10.0935f)
                curveTo(9.16499f, 9.89246f, 9.16499f, 9.56696f, 9.36599f, 9.36596f)
                close()
            }
            // Path 4 (Gray Dot)
            path(
                fill = SolidColor(Color(0xFF595959))
            ) {
                moveTo(12f, 11.4f)
                curveTo(11.6685f, 11.4f, 11.4f, 11.6685f, 11.4f, 12f)
                curveTo(11.4f, 12.3315f, 11.6685f, 12.6f, 12f, 12.6f)
                curveTo(12.3315f, 12.6f, 12.6f, 12.3315f, 12.6f, 12f)
                curveTo(12.6f, 11.6685f, 12.3315f, 11.4f, 12f, 11.4f)
                close()
            }
        }.build()

    val Play: ImageVector
        get() = ImageVector.Builder(
            name = "Play",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(8.762f, 19.519f)
                lineTo(18.011f, 13.476f)
                curveTo(19.148f, 12.82f, 19.148f, 11.18f, 18.011f, 10.524f)
                lineTo(8.762f, 4.481f)
                curveTo(7.626f, 3.825f, 6.205f, 4.645f, 6.205f, 5.957f)
                verticalLineTo(18.042f)
                curveTo(6.205f, 19.355f, 7.626f, 20.175f, 8.762f, 19.519f)
                close()
            }
        }.build()

    val Sports: ImageVector
        get() = ImageVector.Builder(
            name = "Sports",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f
            ) {
                moveTo(20.75f, 12.375f)
                curveTo(20.75f, 17f, 17f, 20.75f, 12.375f, 20.75f)
                moveTo(20.75f, 12.375f)
                curveTo(20.75f, 7.75f, 17f, 4f, 12.375f, 4f)
                moveTo(20.75f, 12.375f)
                horizontalLineTo(4f)
                moveTo(12.375f, 20.75f)
                curveTo(7.75f, 20.75f, 4f, 17f, 4f, 12.375f)
                moveTo(12.375f, 20.75f)
                verticalLineTo(4f)
                moveTo(4f, 12.375f)
                curveTo(4f, 7.75f, 7.75f, 4f, 12.375f, 4f)
                moveTo(18.209f, 6.82f)
                curveTo(17.919f, 7.346f, 17.461f, 8.054f, 17.049f, 8.696f)
                curveTo(16.152f, 10.091f, 15.745f, 10.929f, 15.745f, 12.374f)
                curveTo(15.745f, 13.82f, 16.152f, 14.659f, 17.047f, 16.055f)
                curveTo(17.478f, 16.723f, 17.96f, 17.466f, 18.246f, 17.996f)
                moveTo(6.46f, 6.669f)
                curveTo(6.74f, 7.206f, 7.248f, 7.991f, 7.702f, 8.696f)
                curveTo(8.599f, 10.091f, 9.006f, 10.93f, 9.005f, 12.374f)
                curveTo(9.005f, 13.82f, 8.599f, 14.659f, 7.702f, 16.055f)
                curveTo(7.272f, 16.723f, 6.79f, 17.466f, 6.504f, 17.996f)
            }
        }.build()

    val TimeOutline: ImageVector
        get() = ImageVector.Builder(
            name = "TimeOutline",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 7.5957f)
                verticalLineTo(11.3657f)
                curveTo(12f, 11.6457f, 12.227f, 11.8737f, 12.507f, 11.8737f)
                horizontalLineTo(15.576f)
                moveTo(20.5f, 12f)
                curveTo(20.5f, 7.305f, 16.695f, 3.5f, 12f, 3.5f)
                curveTo(7.306f, 3.5f, 3.5f, 7.305f, 3.5f, 12f)
                curveTo(3.5f, 16.695f, 7.306f, 20.5f, 12f, 20.5f)
                curveTo(16.695f, 20.5f, 20.5f, 16.695f, 20.5f, 12f)
                close()
            }
        }.build()

    val Workout: ImageVector
        get() = ImageVector.Builder(
            name = "Workout",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(9.4937f, 9.4572f)
                curveTo(9.8707f, 9.4392f, 10.2497f, 9.4912f, 10.5637f, 9.6772f)
                lineTo(20.6467f, 16.3622f)
                curveTo(20.9967f, 16.5512f, 21.2347f, 16.8982f, 21.2817f, 17.2912f)
                curveTo(21.3627f, 17.9602f, 20.8847f, 18.5702f, 20.2167f, 18.6502f)
                curveTo(19.9457f, 18.6842f, 19.6787f, 18.6272f, 19.4447f, 18.4852f)
                lineTo(13.3887f, 14.4872f)
                lineTo(12.4147f, 16.1042f)
                lineTo(15.0847f, 16.8192f)
                curveTo(15.5327f, 16.9672f, 15.8587f, 17.3652f, 15.9157f, 17.8332f)
                curveTo(15.9957f, 18.5012f, 15.5167f, 19.1102f, 14.8487f, 19.1912f)
                curveTo(14.6627f, 19.2142f, 14.4767f, 19.1932f, 14.2897f, 19.1282f)
                lineTo(10.4087f, 18.0622f)
                curveTo(9.9017f, 17.9122f, 9.5227f, 17.5512f, 9.3687f, 17.0702f)
                curveTo(9.2147f, 16.5902f, 9.3107f, 16.0742f, 9.6387f, 15.6502f)
                lineTo(11.3167f, 13.0832f)
                lineTo(9.8987f, 12.1232f)
                lineTo(7.5667f, 13.7252f)
                curveTo(7.1027f, 14.0532f, 6.8207f, 14.2472f, 6.3797f, 14.3082f)
                lineTo(6.3527f, 14.3112f)
                curveTo(5.9197f, 14.3632f, 5.4727f, 14.2382f, 5.1217f, 13.9632f)
                lineTo(3.3257f, 12.4562f)
                curveTo(2.9877f, 12.1532f, 2.7877f, 11.9172f, 2.7197f, 11.3782f)
                curveTo(2.6337f, 10.6982f, 3.1017f, 10.2392f, 3.6807f, 10.2422f)
                curveTo(4.3287f, 10.2462f, 4.3277f, 10.3442f, 4.7417f, 10.5382f)
                lineTo(6.0767f, 11.6862f)
                lineTo(8.2487f, 10.1042f)
                curveTo(8.7637f, 9.7142f, 9.1297f, 9.4752f, 9.4937f, 9.4572f)
                close()

                moveTo(13.4702f, 6.9966f)
                curveTo(13.8742f, 6.7466f, 14.3962f, 6.7416f, 14.7632f, 6.9836f)
                curveTo(15.1352f, 7.2276f, 15.3272f, 7.6756f, 15.2662f, 8.1506f)
                lineTo(14.7332f, 10.6736f)
                lineTo(10.9602f, 8.3776f)
                lineTo(13.4702f, 6.9966f)
                close()

                moveTo(7.4896f, 4.7998f)
                curveTo(8.5956f, 4.7998f, 9.4956f, 5.7008f, 9.4956f, 6.8078f)
                curveTo(9.4956f, 7.9118f, 8.5956f, 8.8108f, 7.4896f, 8.8108f)
                curveTo(6.3846f, 8.8108f, 5.4836f, 7.9118f, 5.4836f, 6.8078f)
                curveTo(5.4836f, 5.7008f, 6.3846f, 4.7998f, 7.4896f, 4.7998f)
                close()
            }
        }.build()

    val Calendar: ImageVector
        get() = ImageVector.Builder(
            name = "Calendar",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Outline
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.NonZero
            ) {
                 moveTo(19.5f, 8.50092f)
                 verticalLineTo(10.5009f)
                 curveTo(19.5f, 9.11892f, 18.38f, 8.00092f, 17f, 8.00092f)
                 horizontalLineTo(7f)
                 curveTo(5.62f, 8.00092f, 4.5f, 9.11892f, 4.5f, 10.5009f)
                 verticalLineTo(8.50092f)
                 curveTo(4.5f, 7.11892f, 5.62f, 6.00092f, 7f, 6.00092f)
                 horizontalLineTo(17f)
                 curveTo(18.38f, 6.00092f, 19.5f, 7.11892f, 19.5f, 8.50092f)
                 close()
            }
            // Detail
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 17.5f)
                curveTo(4.5f, 18.881f, 5.619f, 20f, 7f, 20f)
                horizontalLineTo(17f)
                curveTo(18.381f, 20f, 19.5f, 18.881f, 19.5f, 17.5f)
                moveTo(4.5f, 17.5f)
                verticalLineTo(8.5f)
                curveTo(4.5f, 7.119f, 5.619f, 6f, 7f, 6f)
                horizontalLineTo(17f)
                curveTo(18.381f, 6f, 19.5f, 7.119f, 19.5f, 8.5f)
                verticalLineTo(17.5f)
                moveTo(4.5f, 17.5f)
                verticalLineTo(10.5f)
                curveTo(4.5f, 9.119f, 5.619f, 8f, 7f, 8f)
                horizontalLineTo(17f)
                curveTo(18.381f, 8f, 19.5f, 9.119f, 19.5f, 10.5f)
                verticalLineTo(17.5f)
                moveTo(8.5f, 4f)
                verticalLineTo(5.5f)
                moveTo(15.5f, 4f)
                verticalLineTo(5.5f)
            }
            // Dots
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(8.35009f, 14.6263f)
                curveTo(8.87109f, 14.6263f, 9.29509f, 15.0503f, 9.29509f, 15.5713f)
                curveTo(9.29509f, 16.0923f, 8.87109f, 16.5163f, 8.35009f, 16.5163f)
                curveTo(7.82909f, 16.5163f, 7.40509f, 16.0923f, 7.40509f, 15.5713f)
                curveTo(7.40509f, 15.0503f, 7.82909f, 14.6263f, 8.35009f, 14.6263f)
                close()
                moveTo(11.4133f, 14.6263f)
                curveTo(11.9343f, 14.6263f, 12.3583f, 15.0503f, 12.3583f, 15.5713f)
                curveTo(12.3583f, 16.0923f, 11.9343f, 16.5163f, 11.4133f, 16.5163f)
                curveTo(10.8923f, 16.5163f, 10.4683f, 16.0923f, 10.4683f, 15.5713f)
                curveTo(10.4683f, 15.0503f, 10.8923f, 14.6263f, 11.4133f, 14.6263f)
                close()
                moveTo(15.6494f, 11.4837f)
                curveTo(16.1704f, 11.4837f, 16.5944f, 11.9077f, 16.5944f, 12.4287f)
                curveTo(16.5944f, 12.9497f, 16.1704f, 13.3737f, 15.6494f, 13.3737f)
                curveTo(15.1284f, 13.3737f, 14.7044f, 12.9497f, 14.7044f, 12.4287f)
                curveTo(14.7044f, 11.9077f, 15.1284f, 11.4837f, 15.6494f, 11.4837f)
                close()
                moveTo(12.5857f, 11.4837f)
                curveTo(13.1077f, 11.4837f, 13.5307f, 11.9077f, 13.5307f, 12.4287f)
                curveTo(13.5307f, 12.9497f, 13.1077f, 13.3737f, 12.5857f, 13.3737f)
                curveTo(12.0647f, 13.3737f, 11.6407f, 12.9497f, 11.6407f, 12.4287f)
                curveTo(11.6407f, 11.9077f, 12.0647f, 11.4837f, 12.5857f, 11.4837f)
                close()
            }
        }.build()

    val Stop: ImageVector
        get() = ImageVector.Builder(
            name = "Stop",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(16.875f, 5.125f)
                horizontalLineTo(7.125f)
                curveTo(6.025f, 5.125f, 5.125f, 6.025f, 5.125f, 7.125f)
                verticalLineTo(16.875f)
                curveTo(5.125f, 17.975f, 6.025f, 18.875f, 7.125f, 18.875f)
                horizontalLineTo(16.875f)
                curveTo(17.975f, 18.875f, 18.875f, 17.975f, 18.875f, 16.875f)
                verticalLineTo(7.125f)
                curveTo(18.875f, 6.025f, 17.975f, 5.125f, 16.875f, 5.125f)
                close()
            }
        }.build()
}
