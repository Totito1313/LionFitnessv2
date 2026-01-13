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

    val Copy: ImageVector
        get() = ImageVector.Builder(
            name = "Copy",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(14.6531f, 6.823f)
                curveTo(15.4781f, 6.823f, 16.1531f, 7.498f, 16.1531f, 8.323f)
                verticalLineTo(18.073f)
                curveTo(16.1531f, 19.448f, 15.0281f, 20.573f, 13.6531f, 20.573f)
                horizontalLineTo(6.90308f)
                curveTo(5.52808f, 20.573f, 4.40308f, 19.448f, 4.40308f, 18.073f)
                verticalLineTo(9.323f)
                curveTo(4.40308f, 7.948f, 5.52808f, 6.823f, 6.90308f, 6.823f)
                horizontalLineTo(14.6531f)
                close()
                moveTo(15.9719f, 3.427f)
                curveTo(17.9709f, 3.427f, 19.5969f, 5.053f, 19.5969f, 7.052f)
                verticalLineTo(16.117f)
                curveTo(19.5969f, 16.601f, 19.2049f, 16.992f, 18.7219f, 16.992f)
                curveTo(18.2389f, 16.992f, 17.8469f, 16.601f, 17.8469f, 16.117f)
                verticalLineTo(7.052f)
                curveTo(17.8469f, 6.018f, 17.0059f, 5.177f, 15.9719f, 5.177f)
                horizontalLineTo(8.96688f)
                curveTo(8.48288f, 5.177f, 8.09188f, 4.785f, 8.09188f, 4.302f)
                curveTo(8.09188f, 3.819f, 8.48288f, 3.427f, 8.96688f, 3.427f)
                horizontalLineTo(15.9719f)
                close()
            }
        }.build()

    val EnergyScore: ImageVector
        get() = ImageVector.Builder(
            name = "EnergyScore",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7.45375f, 13.1029f)
                curveTo(5.99692f, 12.3805f, 5.10809f, 11.1482f, 4.16981f, 10.9136f)
                curveTo(3.8386f, 10.8308f, 3.43636f, 10.8751f, 3.23153f, 11.1482f)
                curveTo(3.02672f, 11.4213f, 3.03578f, 11.885f, 3.23154f, 12.1646f)
                curveTo(3.77885f, 12.9465f, 5.0526f, 13.9737f, 6.51548f, 14.9794f)
                curveTo(7.60844f, 15.7308f, 9.38913f, 16.6167f, 9.79396f, 16.8152f)
                curveTo(9.84595f, 16.8407f, 9.87899f, 16.8921f, 9.88117f, 16.95f)
                lineTo(10.0283f, 20.8495f)
                curveTo(10.0315f, 20.9335f, 10.1005f, 21f, 10.1846f, 21f)
                horizontalLineTo(15.0436f)
                curveTo(15.1278f, 21f, 15.1969f, 20.9333f, 15.1999f, 20.8492f)
                lineTo(15.3477f, 16.7099f)
                curveTo(15.3497f, 16.655f, 15.3801f, 16.6052f, 15.4281f, 16.5785f)
                curveTo(15.772f, 16.3868f, 17.1871f, 15.591f, 18.0875f, 14.9794f)
                curveTo(19.6142f, 13.9425f, 21.2151f, 13.1029f, 21.7624f, 12.0082f)
                curveTo(21.9399f, 11.6532f, 21.9997f, 11.31f, 21.7624f, 10.9918f)
                curveTo(21.501f, 10.6413f, 20.9717f, 10.7013f, 20.5896f, 10.9136f)
                curveTo(19.8859f, 11.3047f, 18.664f, 12.5526f, 17.2274f, 13.2593f)
                curveTo(15.5188f, 14.0998f, 13.0878f, 14.5834f, 12.6186f, 14.5834f)
                curveTo(12.1867f, 14.5867f, 9.30632f, 14.0215f, 7.45375f, 13.1029f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(14.8817f, 11.4609f)
                curveTo(14.8817f, 12.7132f, 13.8665f, 13.7284f, 12.6142f, 13.7284f)
                curveTo(11.3619f, 13.7284f, 10.3468f, 12.7132f, 10.3468f, 11.4609f)
                curveTo(10.3468f, 10.2086f, 11.3619f, 9.19342f, 12.6142f, 9.19342f)
                curveTo(13.8665f, 9.19342f, 14.8817f, 10.2086f, 14.8817f, 11.4609f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(11.7542f, 2.86008f)
                curveTo(11.7542f, 2.38507f, 12.1392f, 2f, 12.6142f, 2f)
                curveTo(13.0893f, 2f, 13.4743f, 2.38507f, 13.4743f, 2.86008f)
                verticalLineTo(4.26749f)
                curveTo(13.4743f, 4.7425f, 13.0893f, 5.12757f, 12.6142f, 5.12757f)
                curveTo(12.1392f, 5.12757f, 11.7542f, 4.7425f, 11.7542f, 4.26749f)
                verticalLineTo(2.86008f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(16.4851f, 3.70282f)
                curveTo(16.821f, 3.36694f, 17.3655f, 3.36694f, 17.7014f, 3.70282f)
                curveTo(18.0373f, 4.0387f, 18.0373f, 4.58328f, 17.7014f, 4.91916f)
                lineTo(16.7062f, 5.91435f)
                curveTo(16.3704f, 6.25023f, 15.8258f, 6.25023f, 15.4899f, 5.91435f)
                curveTo(15.154f, 5.57847f, 15.154f, 5.03389f, 15.4899f, 4.69801f)
                lineTo(16.4851f, 3.70282f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(8.59695f, 3.70282f)
                curveTo(8.26107f, 3.36694f, 7.7165f, 3.36694f, 7.38061f, 3.70282f)
                curveTo(7.04473f, 4.0387f, 7.04473f, 4.58328f, 7.38061f, 4.91916f)
                lineTo(8.3758f, 5.91435f)
                curveTo(8.71168f, 6.25023f, 9.25626f, 6.25023f, 9.59214f, 5.91435f)
                curveTo(9.92803f, 5.57847f, 9.92803f, 5.03389f, 9.59214f, 4.69801f)
                lineTo(8.59695f, 3.70282f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(19.0889f, 7.3374f)
                curveTo(19.5478f, 7.21446f, 20.0194f, 7.48675f, 20.1423f, 7.94557f)
                curveTo(20.2653f, 8.4044f, 19.993f, 8.87601f, 19.5342f, 8.99895f)
                lineTo(18.1747f, 9.36322f)
                curveTo(17.7159f, 9.48616f, 17.2443f, 9.21387f, 17.1213f, 8.75505f)
                curveTo(16.9984f, 8.29622f, 17.2707f, 7.82461f, 17.7295f, 7.70167f)
                lineTo(19.0889f, 7.3374f)
                close()
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(5.9931f, 7.3374f)
                curveTo(5.53427f, 7.21446f, 5.06266f, 7.48675f, 4.93972f, 7.94557f)
                curveTo(4.81678f, 8.4044f, 5.08906f, 8.87601f, 5.54789f, 8.99895f)
                lineTo(6.90734f, 9.36322f)
                curveTo(7.36616f, 9.48616f, 7.83778f, 9.21387f, 7.96072f, 8.75505f)
                curveTo(8.08366f, 8.29622f, 7.81138f, 7.82461f, 7.35255f, 7.70167f)
                lineTo(5.9931f, 7.3374f)
                close()
            }
        }.build()
    val WeightScale: ImageVector
        get() = ImageVector.Builder(
            name = "WeightScale",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(17.5998f, 19.2f)
                horizontalLineTo(6.40019f)
                curveTo(5.51639f, 19.2f, 4.79999f, 18.4836f, 4.79999f, 17.5998f)
                verticalLineTo(6.40025f)
                curveTo(4.79999f, 5.51645f, 5.51639f, 4.80005f, 6.40019f, 4.80005f)
                horizontalLineTo(17.5998f)
                curveTo(18.4836f, 4.80005f, 19.2f, 5.51645f, 19.2f, 6.40025f)
                verticalLineTo(17.5998f)
                curveTo(19.2f, 18.4836f, 18.4836f, 19.2f, 17.5998f, 19.2f)
                close()
            }
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(9.936f, 6f)
                horizontalLineTo(14.064f)
                curveTo(14.4702f, 6f, 14.8002f, 6.3384f, 14.8002f, 6.7554f)
                verticalLineTo(12.0444f)
                curveTo(14.8002f, 12.462f, 14.4702f, 12.7998f, 14.064f, 12.7998f)
                horizontalLineTo(9.936f)
                curveTo(9.5298f, 12.7998f, 9.1998f, 12.462f, 9.1998f, 12.0444f)
                verticalLineTo(6.7554f)
                curveTo(9.1998f, 6.3384f, 9.5298f, 6f, 9.936f, 6f)
                close()
            }
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(11.1054f, 6.59399f)
                horizontalLineTo(10.5102f)
                curveTo(10.1232f, 6.59399f, 9.80759f, 6.91019f, 9.80759f, 7.29839f)
                verticalLineTo(9.08939f)
                curveTo(9.80759f, 9.47699f, 10.1232f, 9.79379f, 10.5102f, 9.79379f)
                horizontalLineTo(11.1054f)
                curveTo(11.4924f, 9.79379f, 11.808f, 9.47699f, 11.808f, 9.08939f)
                verticalLineTo(7.29839f)
                curveTo(11.808f, 6.91019f, 11.4924f, 6.59399f, 11.1054f, 6.59399f)
                close()
                moveTo(11.1054f, 7.19399f)
                curveTo(11.1606f, 7.19399f, 11.208f, 7.24199f, 11.208f, 7.29839f)
                verticalLineTo(9.08939f)
                curveTo(11.208f, 9.14579f, 11.1606f, 9.19379f, 11.1054f, 9.19379f)
                horizontalLineTo(10.5102f)
                curveTo(10.4544f, 9.19379f, 10.4076f, 9.14579f, 10.4076f, 9.08939f)
                verticalLineTo(7.29839f)
                curveTo(10.4076f, 7.24199f, 10.4544f, 7.19399f, 10.5102f, 7.19399f)
                horizontalLineTo(11.1054f)
                close()
                moveTo(13.4898f, 6.59399f)
                horizontalLineTo(12.8946f)
                curveTo(12.5076f, 6.59399f, 12.1926f, 6.91019f, 12.1926f, 7.29839f)
                verticalLineTo(9.08939f)
                curveTo(12.1926f, 9.47699f, 12.5076f, 9.79379f, 12.8946f, 9.79379f)
                horizontalLineTo(13.4898f)
                curveTo(13.8768f, 9.79379f, 14.1924f, 9.47699f, 14.1924f, 9.08939f)
                verticalLineTo(7.29839f)
                curveTo(14.1924f, 6.91019f, 13.8768f, 6.59399f, 13.4898f, 6.59399f)
                close()
                moveTo(13.4898f, 7.19399f)
                curveTo(13.5456f, 7.19399f, 13.5924f, 7.24199f, 13.5924f, 7.29839f)
                verticalLineTo(9.08939f)
                curveTo(13.5924f, 9.14579f, 13.5456f, 9.19379f, 13.4898f, 9.19379f)
                horizontalLineTo(12.8946f)
                curveTo(12.8394f, 9.19379f, 12.7926f, 9.14579f, 12.7926f, 9.08939f)
                verticalLineTo(7.29839f)
                curveTo(12.7926f, 7.24199f, 12.8394f, 7.19399f, 12.8946f, 7.19399f)
                horizontalLineTo(13.4898f)
                close()
            }
        }.build()

    val BodyComposition: ImageVector
        get() = ImageVector.Builder(
            name = "BodyComposition",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(14.981f, 12.6635f)
                lineTo(13.8897f, 10.111f)
                curveTo(13.6885f, 9.60912f, 13.373f, 9.427f, 13.373f, 9.427f)
                curveTo(13.3003f, 9.38465f, 13.1704f, 9.34936f, 13.0857f, 9.34936f)
                horizontalLineTo(10.9144f)
                curveTo(10.8297f, 9.34936f, 10.6998f, 9.38465f, 10.6271f, 9.427f)
                curveTo(10.6271f, 9.427f, 10.3116f, 9.60841f, 10.1104f, 10.111f)
                lineTo(9.01909f, 12.6635f)
                curveTo(8.98097f, 12.7616f, 8.85532f, 13.2868f, 9.41579f, 13.351f)
                curveTo(9.74332f, 13.3891f, 9.93179f, 13.1428f, 10.044f, 12.895f)
                curveTo(10.0476f, 12.8872f, 10.0539f, 12.8816f, 10.0567f, 12.8738f)
                lineTo(10.9264f, 10.8917f)
                curveTo(10.9574f, 10.8112f, 10.9709f, 10.8155f, 10.9589f, 10.8995f)
                lineTo(10.0066f, 16.4336f)
                curveTo(9.96356f, 16.5889f, 9.96356f, 16.6898f, 9.96356f, 16.8091f)
                curveTo(9.96356f, 17.1649f, 10.2247f, 17.4028f, 10.5763f, 17.4028f)
                curveTo(10.86f, 17.4028f, 11.1141f, 17.1952f, 11.1918f, 16.8776f)
                curveTo(11.1918f, 16.8776f, 11.748f, 13.495f, 11.7487f, 13.4915f)
                curveTo(11.7509f, 13.4886f, 11.7523f, 13.4837f, 11.7523f, 13.4816f)
                curveTo(11.7523f, 13.4816f, 11.8617f, 13.4816f, 11.9993f, 13.4809f)
                curveTo(12.137f, 13.4816f, 12.2464f, 13.4816f, 12.2464f, 13.4816f)
                curveTo(12.2471f, 13.4837f, 12.2485f, 13.4886f, 12.2499f, 13.4915f)
                curveTo(12.2513f, 13.495f, 12.8076f, 16.8776f, 12.8076f, 16.8776f)
                curveTo(12.8852f, 17.1952f, 13.1393f, 17.4028f, 13.4231f, 17.4028f)
                curveTo(13.7746f, 17.4028f, 14.0344f, 17.1649f, 14.0344f, 16.8091f)
                curveTo(14.0344f, 16.6898f, 14.0351f, 16.5889f, 13.9927f, 16.4336f)
                lineTo(13.0405f, 10.8995f)
                curveTo(13.0278f, 10.8155f, 13.0419f, 10.8112f, 13.073f, 10.8917f)
                lineTo(13.9426f, 12.8738f)
                curveTo(13.9454f, 12.8816f, 13.9525f, 12.8872f, 13.9553f, 12.895f)
                curveTo(14.0676f, 13.1428f, 14.256f, 13.3884f, 14.5843f, 13.351f)
                curveTo(15.1447f, 13.2868f, 15.0191f, 12.7616f, 14.981f, 12.6635f)
                close()
                moveTo(12f, 8.80512f)
                curveTo(12.5986f, 8.80512f, 13.0836f, 8.32018f, 13.0836f, 7.72159f)
                curveTo(13.0836f, 7.123f, 12.5986f, 6.63806f, 12f, 6.63806f)
                curveTo(11.4014f, 6.63806f, 10.9165f, 7.123f, 10.9165f, 7.72159f)
                curveTo(10.9165f, 8.32018f, 11.4014f, 8.80512f, 12f, 8.80512f)
                close()
            }
        }.build()

    val Height: ImageVector
        get() = ImageVector.Builder(
            name = "Height",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(17.0759f, 21f)
                curveTo(16.4829f, 21f, 15.9789f, 20.567f, 15.8769f, 19.97f)
                lineTo(15.0509f, 14.862f)
                curveTo(15.0259f, 14.712f, 14.8989f, 14.7f, 14.8599f, 14.7f)
                curveTo(14.8219f, 14.7f, 14.6949f, 14.712f, 14.6689f, 14.862f)
                lineTo(13.8439f, 19.97f)
                curveTo(13.7419f, 20.567f, 13.2379f, 21f, 12.6449f, 21f)
                curveTo(12.5969f, 21f, 12.5469f, 20.997f, 12.4979f, 20.99f)
                curveTo(12.1779f, 20.951f, 11.8929f, 20.782f, 11.6919f, 20.513f)
                curveTo(11.4849f, 20.233f, 11.3959f, 19.874f, 11.4489f, 19.525f)
                lineTo(12.7939f, 11.029f)
                lineTo(11.7249f, 14.217f)
                curveTo(11.5569f, 14.604f, 11.1799f, 14.854f, 10.7659f, 14.854f)
                curveTo(10.6729f, 14.854f, 10.5779f, 14.842f, 10.4859f, 14.815f)
                curveTo(10.1919f, 14.734f, 9.9569f, 14.537f, 9.8259f, 14.257f)
                curveTo(9.6899f, 13.967f, 9.6859f, 13.627f, 9.8149f, 13.324f)
                lineTo(11.2089f, 9.377f)
                curveTo(11.2939f, 9.15f, 11.5159f, 8.698f, 12.0029f, 8.371f)
                curveTo(12.4239f, 8.091f, 12.8439f, 8.029f, 13.1239f, 8.029f)
                horizontalLineTo(16.5959f)
                curveTo(16.8759f, 8.029f, 17.2969f, 8.091f, 17.7179f, 8.371f)
                curveTo(18.2049f, 8.698f, 18.4269f, 9.15f, 18.5169f, 9.389f)
                lineTo(19.9059f, 13.324f)
                curveTo(20.0349f, 13.627f, 20.0309f, 13.967f, 19.8949f, 14.257f)
                curveTo(19.7639f, 14.537f, 19.5289f, 14.734f, 19.2349f, 14.815f)
                curveTo(19.1429f, 14.842f, 19.0489f, 14.854f, 18.9539f, 14.854f)
                curveTo(18.5399f, 14.854f, 18.1639f, 14.604f, 17.9949f, 14.217f)
                lineTo(16.9269f, 11.029f)
                lineTo(18.2719f, 19.525f)
                curveTo(18.3249f, 19.874f, 18.2359f, 20.233f, 18.0279f, 20.513f)
                curveTo(17.8279f, 20.782f, 17.5429f, 20.951f, 17.2229f, 20.99f)
                curveTo(17.1739f, 20.997f, 17.1239f, 21f, 17.0759f, 21f)
                close()
                moveTo(16.7989f, 4.985f)
                curveTo(16.7989f, 6.081f, 15.9319f, 6.971f, 14.8639f, 6.971f)
                curveTo(13.7949f, 6.971f, 12.9279f, 6.081f, 12.9279f, 4.985f)
                curveTo(12.9279f, 3.888f, 13.7949f, 3f, 14.8639f, 3f)
                curveTo(15.9319f, 3f, 16.7989f, 3.888f, 16.7989f, 4.985f)
                close()
            }
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 3.79401f)
                horizontalLineTo(7.613f)
                moveTo(5.806f, 3.79401f)
                verticalLineTo(20.206f)
                moveTo(4f, 20.206f)
                horizontalLineTo(7.613f)
            }
        }.build()

    val AI: ImageVector
        get() = ImageVector.Builder(
            name = "AI",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(7.78192f, 4.4269f)
                lineTo(8.34692f, 2.9999f)
                curveTo(8.41492f, 2.8669f, 8.60692f, 2.8669f, 8.67492f, 2.9999f)
                lineTo(9.23992f, 4.4269f)
                lineTo(10.3549f, 4.9889f)
                curveTo(10.4899f, 5.0559f, 10.4899f, 5.2469f, 10.3549f, 5.3149f)
                lineTo(9.23992f, 5.8769f)
                lineTo(8.67492f, 7.3039f)
                curveTo(8.60692f, 7.4369f, 8.41492f, 7.4369f, 8.34692f, 7.3039f)
                lineTo(7.78192f, 5.8769f)
                lineTo(6.66692f, 5.3149f)
                curveTo(6.53192f, 5.2469f, 6.53192f, 5.0559f, 6.66692f, 4.9889f)
                lineTo(7.78192f, 4.4269f)
                close()
            }
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(17.6091f, 18.0419f)
                lineTo(18.1741f, 16.6139f)
                curveTo(18.2421f, 16.4809f, 18.4341f, 16.4809f, 18.5021f, 16.6139f)
                lineTo(19.0671f, 18.0419f)
                lineTo(20.1821f, 18.6029f)
                curveTo(20.3161f, 18.6709f, 20.3161f, 18.8619f, 20.1821f, 18.9289f)
                lineTo(19.0671f, 19.4909f)
                lineTo(18.5021f, 20.9179f)
                curveTo(18.4341f, 21.0519f, 18.2421f, 21.0519f, 18.1741f, 20.9179f)
                lineTo(17.6091f, 19.4909f)
                lineTo(16.4941f, 18.9289f)
                curveTo(16.3591f, 18.8619f, 16.3591f, 18.6709f, 16.4941f, 18.6029f)
                lineTo(17.6091f, 18.0419f)
                close()
            }
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(7.64596f, 8.75803f)
                curveTo(7.79696f, 8.45403f, 8.22296f, 8.45403f, 8.37396f, 8.75803f)
                lineTo(8.88796f, 10.092f)
                lineTo(8.47696f, 10.302f)
                curveTo(7.04496f, 11.054f, 7.31796f, 12.454f, 8.44496f, 12.95f)
                lineTo(8.47696f, 12.967f)
                lineTo(11.247f, 14.372f)
                lineTo(11.274f, 14.442f)
                lineTo(9.62596f, 15.295f)
                lineTo(8.37396f, 18.538f)
                curveTo(8.22296f, 18.842f, 7.79696f, 18.842f, 7.64596f, 18.538f)
                lineTo(6.39396f, 15.295f)
                lineTo(3.92396f, 14.019f)
                curveTo(3.62496f, 13.865f, 3.62496f, 13.431f, 3.92396f, 13.277f)
                lineTo(6.39396f, 12.001f)
                lineTo(7.64596f, 8.75803f)
                close()
            }
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(16.3279f, 9.46197f)
                lineTo(14.6339f, 5.14797f)
                curveTo(14.4289f, 4.74397f, 13.8529f, 4.74397f, 13.6479f, 5.14797f)
                lineTo(11.9529f, 9.46197f)
                lineTo(8.60891f, 11.159f)
                curveTo(8.20491f, 11.363f, 8.20491f, 11.94f, 8.60891f, 12.145f)
                lineTo(11.9529f, 13.842f)
                lineTo(13.6479f, 18.156f)
                curveTo(13.8529f, 18.56f, 14.4289f, 18.56f, 14.6339f, 18.156f)
                lineTo(16.3279f, 13.842f)
                lineTo(19.6729f, 12.145f)
                curveTo(20.0759f, 11.94f, 20.0759f, 11.363f, 19.6729f, 11.159f)
                lineTo(16.3279f, 9.46197f)
                close()
            }
        }.build()
}
