package com.schwarckstudio.lionfitness.ui.components.exercises

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.PathParser
import com.schwarckstudio.lionfitness.data.model.Muscle

/**
 * El cuerpo dibujado a mano, de frente y de espaldas, en un lienzo de 200 × 430. Cada trazo es la mitad
 * izquierda; la derecha es su espejo. Así el mapa muscular no depende de imágenes ni de licencias de nadie.
 */
internal class BodyShapes private constructor(base: String, muscles: Map<Muscle, String>) {
    val silhouette: Path = mirrored(base)
    val muscles: Map<Muscle, Path> = muscles.mapValues { mirrored(it.value) }
    val bounds: Map<Muscle, Rect> = this.muscles.mapValues { it.value.getBounds() }

    companion object {
        const val WIDTH = 200f
        const val HEIGHT = 430f
        val front by lazy { BodyShapes(BASE, FRONT) }
        val back by lazy { BodyShapes(BASE, BACK) }
    }
}

private fun mirrored(half: String): Path {
    val left = PathParser().parsePathString(half).toPath()
    val right = Path().apply {
        addPath(left)
        transform(Matrix().apply { translate(x = BodyShapes.WIDTH); scale(x = -1f) })
    }
    return Path().apply { addPath(left); addPath(right) }
}

private const val BASE =
    "M100 4 C88 4 81 13 82 27 C82 36 86 43 90 48 L90 57 C84 63 74 65 64 68 C50 72 43 82 43 97 C42 112 37 126 34 140 C29 156 25 172 23 188 C20 194 16 202 17 210 C18 218 23 222 28 218 C32 214 34 205 35 196 C42 182 50 166 54 150 C58 138 61 126 63 116 C65 130 67 144 67 156 C65 170 60 186 59 204 C57 224 59 246 64 264 C65 272 65 280 64 288 C60 304 60 322 65 342 C67 358 69 374 70 388 C68 396 62 404 60 410 C60 416 68 418 78 417 C85 416 88 410 87 402 C86 394 85 384 86 372 C89 352 92 330 91 308 C90 296 90 286 91 276 C94 258 97 236 98 212 L100 204 Z"

private val FRONT = mapOf(
    Muscle.TRAPS to "M89 53 C87 60 80 64 70 66.5 C78 68 88 68.5 96 70 L93 58 Z",
    Muscle.DELTS to "M68 69 C55 71 46.5 81 46 96 C46 101 47.5 105 50 107 C55 101 62 96 66.5 89 C69 82 69.5 75 68 69 Z",
    Muscle.CHEST to "M98.5 73 C90 69.5 80 69 71.5 70.5 C72 79 70 88 64.5 94.5 C66 107 77 114 89 111.5 C95 110 98.5 107 98.5 102 Z",
    Muscle.BICEPS to "M63 97 C59 102 54 106 49 110.5 C44.5 119 41.5 129 41.5 138 C44 144 49.5 146 54 142 C58.5 131 62 113 63 97 Z",
    Muscle.FOREARMS to "M39.5 141 C33.5 154 29 170 27 186 C28.5 191 33 192 35.5 189 C42.5 176 49 161 52 147.5 C47.5 149.5 42.5 146.5 39.5 141 Z",
    Muscle.ABDOMINALS to "M98.5 111.5 C95 114.5 91 115.5 87.5 115.5 C86.5 119 86.3 123 86.5 127 L98.5 127 Z M98.5 130 L86.6 130 C86.7 135 87 139.5 87.4 144 L98.5 144 Z M98.5 147 L87.7 147 C88.2 153 88.8 158 89.6 163 L98.5 163 Z M98.5 166 L90 166 C91 176 94 188 98.5 197 Z",
    Muscle.OBLIQUES to "M83.5 115.5 C76.5 114.5 70 111 66 106 C67.5 122 70 138 70 153 C71.5 162 78 171 87.5 178 C85 160 83 137 83.5 115.5 Z",
    Muscle.ADDUCTORS to "M89 183 C92 192 96 201 97.5 207 C97 222 95.5 238 93 250 C94 228 93 205 85.5 187 Z",
    Muscle.QUADS to "M69 165 C63.5 180 60.5 198 61.5 218 C62 236 64 250 67.5 262 C70.5 262 73 258 73.8 251 C76 226 75.5 196 69 165 Z M72.5 168 C80 178 88 192 90.3 212 C91.5 232 90 252 87.5 264 C84 270 78 268 76.3 259 C78.5 230 78.5 198 72.5 168 Z",
    Muscle.CALVES to "M65 291 C61.5 306 62 324 67 342 C69.5 330 70 308 65 291 Z M89.5 291 C91.5 308 89.5 328 85.5 346 C83 330 84 306 89.5 291 Z"
)

private val BACK = mapOf(
    Muscle.TRAPS to "M91.5 50 C90 60 82 64.5 69 67 C78 71.5 84 77 88 86 C92 98 95.5 110 98.5 124 L98.5 48 Z",
    Muscle.DELTS to "M66.5 69 C54 71.5 46 82 46 97 C46.5 101 48 104 50 106 C57 101 67 93 75.5 85.5 C74 78 71 72 66.5 69 Z",
    Muscle.UPPER_BACK to "M78 87 C71 92.5 65.5 97 63.5 101 C64.5 107 67 111 70.5 113 C79 112 87 108 92.3 104 C90 96.5 87 88 83.5 82.5 Z",
    Muscle.LATS to "M66 112.5 C67.5 126 70 139 73.5 151 C80 154 86 157 90 163 C93.5 152 96 139 96.5 126 C95.5 118.5 94.5 112.5 93.3 107.5 C86 112.5 75 116 66 112.5 Z",
    Muscle.TRICEPS to "M61.5 101 C57 105 53 108 49.5 111 C44.5 119 41 130 41 139 C44 145.5 49 147 53.5 143 C58.5 132 62 115 61.5 101 Z",
    Muscle.FOREARMS to "M39.5 141 C33.5 154 29 170 27 186 C28.5 191 33 192 35.5 189 C42.5 176 49 161 52 147.5 C47.5 149.5 42.5 146.5 39.5 141 Z",
    Muscle.LOWER_BACK to "M98.5 130 C97 143 94 156 90.5 166.5 C92 172 95 177 98.5 181 Z M71 154 C70.5 160 69.5 165 68 170 C75 168.5 82 170 87 173 C86.5 164 80 158 71 154 Z",
    Muscle.GLUTES to "M67 173.5 C61.5 183 60 196 62.5 209 C70 219 88 219 98.5 208 L98.5 186 C91 176.5 78 171 67 173.5 Z",
    Muscle.ADDUCTORS to "M98 213 C95.5 215.5 93 217 90.5 218 C93 230 93 242 91.5 254 C95.5 242 97.5 228 98 213 Z",
    Muscle.HAMSTRINGS to "M62 214 C61 230 62.5 248 66.5 264 C70 268 73.5 264 74.5 256 C76.5 244 77 231 75.5 219.5 C70.5 219 66 217 62 214 Z M78.5 219.8 C80 233 79.5 247 77.5 259 C79.5 268 86 270 88.3 264 C90.8 249 90.5 232 87.5 218.8 C84.5 219.8 81.5 220 78.5 219.8 Z",
    Muscle.CALVES to "M66 285 C61 297 60.5 313 64.5 328 C68 335 74 334 76 326 C77 312 74 296 66 285 Z M89 285 C93 298 93 314 88.5 328 C85 334 79.5 332 79 325 C78.5 311 82 296 89 285 Z"
)
