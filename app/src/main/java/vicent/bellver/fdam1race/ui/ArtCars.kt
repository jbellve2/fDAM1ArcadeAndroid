package vicent.bellver.fdam1race.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import vicent.bellver.fdam1race.game.CarType
import vicent.bellver.fdam1race.game.EnemyCar
import kotlin.math.sin

/** Colors dels cotxes del trànsit (el vermell està reservat per al jugador). */
internal val ENEMY_CAR_COLORS = listOf(
    Color(0xFF3D7EFF), // blau
    Color(0xFF16B8A6), // turquesa
    Color(0xFFFF9F1C), // taronja
    Color(0xFF9B5DE5), // lila
    Color(0xFFD9DEE7), // plata
    Color(0xFF43B75D), // verd
    Color(0xFFF06595), // rosa
)

internal fun Color.lighter(fraction: Float): Color = Color(
    red = red + (1f - red) * fraction,
    green = green + (1f - green) * fraction,
    blue = blue + (1f - blue) * fraction,
    alpha = alpha,
)

internal fun Color.darker(fraction: Float): Color = Color(
    red = red * (1f - fraction),
    green = green * (1f - fraction),
    blue = blue * (1f - fraction),
    alpha = alpha,
)

private val SHADOW_COLOR = Color(0x4A000000)
private val TIRE_COLOR = Color(0xFF111418)
private val GLASS_GRADIENT = listOf(Color(0xFF86B2D8), Color(0xFF3A5875), Color(0xFF1F2D3D))
private val HEADLIGHT_GLOW = Color(0xFFFFF3B0)
private val HEADLIGHT_COLOR = Color(0xFFFFF6C8)
private val HEADLIGHT_BORDER = Color(0xFFE0B94A)
private val TAILLIGHT_GLOW = Color(0xFFFF3B30)

// ---------------------------------------------------------------------------
// Cotxe del jugador i cotxes del trànsit (vistos des de dalt)
// ---------------------------------------------------------------------------

internal fun DrawScope.drawPlayerCar(cx: Float, cy: Float, u: Float, tiltDegrees: Float) {
    val w = GameConfigPlayer.width * u
    val h = GameConfigPlayer.length * u
    rotate(degrees = tiltDegrees, pivot = Offset(cx, cy)) {
        drawSedan(cx, cy, w, h, Palette.PlayerCar, u, isPlayer = true)
    }
}

internal fun DrawScope.drawEnemyCar(enemy: EnemyCar, cx: Float, cy: Float, u: Float) {
    val color = ENEMY_CAR_COLORS[enemy.colorIndex.mod(ENEMY_CAR_COLORS.size)]
    val w = enemy.type.width * u
    val h = enemy.type.length * u
    if (enemy.type == CarType.VAN) {
        drawVan(cx, cy, w, h, color, u)
    } else {
        drawSedan(cx, cy, w, h, color, u, isPlayer = false)
    }
}

private object GameConfigPlayer {
    const val width = 54f
    const val length = 100f
}

private fun DrawScope.drawWheels(cx: Float, cy: Float, w: Float, h: Float, u: Float, wheelW: Float, wheelH: Float) {
    for (side in intArrayOf(-1, 1)) {
        val wheelCenterX = cx + side * (w / 2f - 1.5f * u)
        for (yOffset in floatArrayOf(-h * 0.27f, h * 0.24f)) {
            drawRoundRect(
                color = TIRE_COLOR,
                topLeft = Offset(wheelCenterX - wheelW / 2f, cy + yOffset - wheelH / 2f),
                size = Size(wheelW, wheelH),
                cornerRadius = CornerRadius(2.5f * u),
            )
        }
    }
}

internal fun DrawScope.drawSedan(
    cx: Float,
    cy: Float,
    w: Float,
    h: Float,
    color: Color,
    u: Float,
    isPlayer: Boolean,
) {
    val left = cx - w / 2f
    val top = cy - h / 2f

    // Ombra
    drawRoundRect(
        color = SHADOW_COLOR,
        topLeft = Offset(left + 3f * u, top + 5.5f * u),
        size = Size(w, h),
        cornerRadius = CornerRadius(w * 0.30f),
    )

    // Rodes
    drawWheels(cx, cy, w, h, u, wheelW = 6.5f * u, wheelH = 16f * u)

    // Carrosseria
    val bodyRadius = CornerRadius(w * 0.30f)
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(color.lighter(0.30f), color, color.darker(0.28f)),
            startX = left,
            endX = left + w,
        ),
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = bodyRadius,
    )
    drawRoundRect(
        color = color.darker(0.45f).copy(alpha = 0.55f),
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = bodyRadius,
        style = Stroke(width = 1.6f * u),
    )
    // Reflex suau a la part esquerra de la carrosseria
    drawRoundRect(
        color = Color.White.copy(alpha = 0.10f),
        topLeft = Offset(left + w * 0.12f, top + h * 0.03f),
        size = Size(w * 0.34f, h * 0.94f),
        cornerRadius = CornerRadius(w * 0.22f),
    )

    // Franges esportives blanques (només per al jugador)
    if (isPlayer) {
        val stripeColor = Color.White.copy(alpha = 0.92f)
        val stripeW = w * 0.085f
        for (side in intArrayOf(-1, 1)) {
            drawRoundRect(
                color = stripeColor,
                topLeft = Offset(cx + side * w * 0.105f - stripeW / 2f, top + h * 0.04f),
                size = Size(stripeW, h * 0.92f),
                cornerRadius = CornerRadius(stripeW / 2f),
            )
        }
    }

    // Càpsula de vidre (parabrisa, sostre i lluneta)
    val glassLeft = cx - w * 0.37f
    val glassTop = cy - h * 0.31f
    val glassW = w * 0.74f
    val glassH = h * 0.64f
    val glassRadius = CornerRadius(w * 0.17f)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = GLASS_GRADIENT,
            startY = glassTop,
            endY = glassTop + glassH,
        ),
        topLeft = Offset(glassLeft, glassTop),
        size = Size(glassW, glassH),
        cornerRadius = glassRadius,
    )
    // Brillantor del parabrisa
    drawRoundRect(
        color = Color.White.copy(alpha = 0.16f),
        topLeft = Offset(cx - w * 0.30f, glassTop + h * 0.022f),
        size = Size(w * 0.34f, h * 0.05f),
        cornerRadius = CornerRadius(3f * u),
    )

    // Sostre
    val roofLeft = cx - w * 0.27f
    val roofTop = cy - h * 0.19f
    val roofW = w * 0.54f
    val roofH = h * 0.38f
    val roofRadius = CornerRadius(w * 0.10f)
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(color.lighter(0.16f), color.darker(0.10f)),
            startX = roofLeft,
            endX = roofLeft + roofW,
        ),
        topLeft = Offset(roofLeft, roofTop),
        size = Size(roofW, roofH),
        cornerRadius = roofRadius,
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.10f),
        topLeft = Offset(roofLeft + roofW * 0.12f, roofTop + roofH * 0.10f),
        size = Size(roofW * 0.28f, roofH * 0.80f),
        cornerRadius = CornerRadius(roofW * 0.08f),
    )
    if (isPlayer) {
        val stripeColor = Color.White.copy(alpha = 0.92f)
        val stripeW = w * 0.085f
        for (side in intArrayOf(-1, 1)) {
            drawRoundRect(
                color = stripeColor,
                topLeft = Offset(cx + side * w * 0.105f - stripeW / 2f, roofTop + 1.2f * u),
                size = Size(stripeW, roofH - 2.4f * u),
                cornerRadius = CornerRadius(stripeW / 2f),
            )
        }
    }
    drawRoundRect(
        color = color.darker(0.35f).copy(alpha = 0.5f),
        topLeft = Offset(roofLeft, roofTop),
        size = Size(roofW, roofH),
        cornerRadius = roofRadius,
        style = Stroke(width = 1.2f * u),
    )

    // Fars davanters
    val lightTop = top + h * 0.045f
    val lightW = w * 0.20f
    val lightH = h * 0.05f
    for (side in intArrayOf(-1, 1)) {
        val centerX = cx + side * w * 0.29f
        drawCircle(HEADLIGHT_GLOW, radius = w * 0.17f, center = Offset(centerX, lightTop + lightH / 2f), alpha = 0.16f)
        val lightLeft = centerX - lightW / 2f
        drawRoundRect(
            color = HEADLIGHT_COLOR,
            topLeft = Offset(lightLeft, lightTop),
            size = Size(lightW, lightH),
            cornerRadius = CornerRadius(lightH / 2f),
        )
        drawRoundRect(
            color = HEADLIGHT_BORDER,
            topLeft = Offset(lightLeft, lightTop),
            size = Size(lightW, lightH),
            cornerRadius = CornerRadius(lightH / 2f),
            style = Stroke(width = 1.1f * u),
        )
    }

    // Fars del darrere
    val tailTop = top + h * 0.905f
    val tailW = w * 0.22f
    val tailH = h * 0.042f
    for (side in intArrayOf(-1, 1)) {
        val centerX = cx + side * w * 0.28f
        drawCircle(TAILLIGHT_GLOW, radius = w * 0.16f, center = Offset(centerX, tailTop + tailH / 2f), alpha = if (isPlayer) 0.32f else 0.20f)
        val tailLeft = centerX - tailW / 2f
        drawRoundRect(
            color = if (isPlayer) Color(0xFFFF4D4D) else Color(0xFFD92D2D),
            topLeft = Offset(tailLeft, tailTop),
            size = Size(tailW, tailH),
            cornerRadius = CornerRadius(tailH / 2f),
        )
        drawRoundRect(
            color = Color(0xFFFF9A9A).copy(alpha = 0.6f),
            topLeft = Offset(tailLeft + tailW * 0.2f, tailTop + tailH * 0.22f),
            size = Size(tailW * 0.35f, tailH * 0.35f),
            cornerRadius = CornerRadius(tailH * 0.2f),
        )
    }

    // Retrovisors
    val mirrorW = 6f * u
    val mirrorH = 4f * u
    for (side in intArrayOf(-1, 1)) {
        val mirrorLeft = if (side < 0) cx - w / 2f - 1.2f * u - mirrorW else cx + w / 2f + 1.2f * u
        drawRoundRect(
            color = color.darker(0.15f),
            topLeft = Offset(mirrorLeft, cy - h * 0.24f),
            size = Size(mirrorW, mirrorH),
            cornerRadius = CornerRadius(1.8f * u),
        )
    }

    // Pressa d'aire del capó (només per al jugador)
    if (isPlayer) {
        drawRoundRect(
            color = Color(0xFF2A1214).copy(alpha = 0.55f),
            topLeft = Offset(cx - w * 0.11f, top + h * 0.105f),
            size = Size(w * 0.22f, h * 0.018f),
            cornerRadius = CornerRadius(1.2f * u),
        )
    }
}

internal fun DrawScope.drawVan(cx: Float, cy: Float, w: Float, h: Float, color: Color, u: Float) {
    val left = cx - w / 2f
    val top = cy - h / 2f
    val bodyRadius = CornerRadius(w * 0.20f)

    // Ombra
    drawRoundRect(
        color = SHADOW_COLOR,
        topLeft = Offset(left + 3f * u, top + 5.5f * u),
        size = Size(w, h),
        cornerRadius = CornerRadius(w * 0.22f),
    )

    // Rodes
    drawWheels(cx, cy, w, h, u, wheelW = 7f * u, wheelH = 18f * u)

    // Carrosseria
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(color.lighter(0.28f), color, color.darker(0.28f)),
            startX = left,
            endX = left + w,
        ),
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = bodyRadius,
    )
    drawRoundRect(
        color = color.darker(0.45f).copy(alpha = 0.55f),
        topLeft = Offset(left, top),
        size = Size(w, h),
        cornerRadius = bodyRadius,
        style = Stroke(width = 1.6f * u),
    )

    // Parabrisa
    val windshieldTop = cy - h * 0.38f
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = GLASS_GRADIENT,
            startY = windshieldTop,
            endY = windshieldTop + h * 0.11f,
        ),
        topLeft = Offset(cx - w * 0.37f, windshieldTop),
        size = Size(w * 0.74f, h * 0.11f),
        cornerRadius = CornerRadius(w * 0.08f),
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.18f),
        topLeft = Offset(cx - w * 0.28f, windshieldTop + h * 0.015f),
        size = Size(w * 0.30f, h * 0.025f),
        cornerRadius = CornerRadius(2f * u),
    )

    // Vidres laterals de la cabina
    for (side in intArrayOf(-1, 1)) {
        drawRoundRect(
            color = Color(0xFF2C4258),
            topLeft = Offset(cx + side * w * 0.375f - 3.5f * u, cy - h * 0.24f),
            size = Size(7f * u, h * 0.20f),
            cornerRadius = CornerRadius(3f * u),
        )
    }

    // Sostre de càrrega
    val roofLeft = cx - w * 0.34f
    val roofTop = cy - h * 0.22f
    val roofW = w * 0.68f
    val roofH = h * 0.64f
    val roofRadius = CornerRadius(w * 0.09f)
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(color.lighter(0.20f), color.darker(0.04f), color.darker(0.18f)),
            startX = roofLeft,
            endX = roofLeft + roofW,
        ),
        topLeft = Offset(roofLeft, roofTop),
        size = Size(roofW, roofH),
        cornerRadius = roofRadius,
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.10f),
        topLeft = Offset(roofLeft + roofW * 0.10f, roofTop + roofH * 0.08f),
        size = Size(roofW * 0.24f, roofH * 0.84f),
        cornerRadius = CornerRadius(roofW * 0.07f),
    )
    // Nervis del sostre
    val rib = color.darker(0.38f).copy(alpha = 0.55f)
    for (i in 1..2) {
        val ry = roofTop + roofH * (i / 3f)
        drawLine(rib, Offset(roofLeft + 4f * u, ry), Offset(roofLeft + roofW - 4f * u, ry), strokeWidth = 1.6f * u, cap = StrokeCap.Round)
    }
    drawRoundRect(
        color = color.darker(0.40f).copy(alpha = 0.6f),
        topLeft = Offset(roofLeft, roofTop),
        size = Size(roofW, roofH),
        cornerRadius = roofRadius,
        style = Stroke(width = 1.3f * u),
    )

    // Fars davanters
    val lightTop = top + h * 0.035f
    val lightW = w * 0.20f
    val lightH = h * 0.042f
    for (side in intArrayOf(-1, 1)) {
        val centerX = cx + side * w * 0.29f
        drawCircle(HEADLIGHT_GLOW, radius = w * 0.16f, center = Offset(centerX, lightTop + lightH / 2f), alpha = 0.16f)
        val lightLeft = centerX - lightW / 2f
        drawRoundRect(
            color = HEADLIGHT_COLOR,
            topLeft = Offset(lightLeft, lightTop),
            size = Size(lightW, lightH),
            cornerRadius = CornerRadius(lightH / 2f),
        )
        drawRoundRect(
            color = HEADLIGHT_BORDER,
            topLeft = Offset(lightLeft, lightTop),
            size = Size(lightW, lightH),
            cornerRadius = CornerRadius(lightH / 2f),
            style = Stroke(width = 1.1f * u),
        )
    }

    // Fars del darrere
    val tailTop = top + h * 0.918f
    val tailW = w * 0.17f
    val tailH = h * 0.036f
    for (side in intArrayOf(-1, 1)) {
        val centerX = cx + side * w * 0.32f
        drawCircle(TAILLIGHT_GLOW, radius = w * 0.15f, center = Offset(centerX, tailTop + tailH / 2f), alpha = 0.20f)
        drawRoundRect(
            color = Color(0xFFD92D2D),
            topLeft = Offset(centerX - tailW / 2f, tailTop),
            size = Size(tailW, tailH),
            cornerRadius = CornerRadius(tailH / 2f),
        )
    }

    // Retrovisors
    val mirrorW = 6f * u
    val mirrorH = 4.5f * u
    for (side in intArrayOf(-1, 1)) {
        val mirrorLeft = if (side < 0) cx - w / 2f - 1.2f * u - mirrorW else cx + w / 2f + 1.2f * u
        drawRoundRect(
            color = color.darker(0.15f),
            topLeft = Offset(mirrorLeft, cy - h * 0.30f),
            size = Size(mirrorW, mirrorH),
            cornerRadius = CornerRadius(1.8f * u),
        )
    }
}

// ---------------------------------------------------------------------------
// Garrafa de combustible
// ---------------------------------------------------------------------------

internal fun DrawScope.drawFuelCan(cx: Float, cy: Float, u: Float, time: Float, phase: Float) {
    val pulse = 0.5f + 0.5f * sin(time * 5f + phase)

    // Halo daurat perquè es vegi de lluny
    drawCircle(Color(0xFFFFD43B), radius = (43f + 5f * pulse) * u, center = Offset(cx, cy), alpha = 0.10f + 0.07f * pulse)
    drawCircle(Color(0xFFFFC233), radius = (32f + 2.5f * pulse) * u, center = Offset(cx, cy), alpha = 0.18f + 0.08f * pulse)

    // Ombra
    drawOval(
        color = Color(0x45000000),
        topLeft = Offset(cx - 20f * u + 4f * u, cy - 22f * u + 7f * u),
        size = Size(42f * u, 44f * u),
    )

    rotate(degrees = 7f * sin(time * 3.1f + phase), pivot = Offset(cx, cy)) {
        // Nansa
        drawRoundRect(
            color = Color(0xFFC87A00),
            topLeft = Offset(cx - 15f * u, cy - 29f * u),
            size = Size(15f * u, 17f * u),
            cornerRadius = CornerRadius(5f * u),
            style = Stroke(width = 4.2f * u),
        )
        // Coll i tap
        drawRoundRect(
            color = Color(0xFFC87A00),
            topLeft = Offset(cx + 3f * u, cy - 26f * u),
            size = Size(10f * u, 12f * u),
            cornerRadius = CornerRadius(2.5f * u),
        )
        drawRoundRect(
            color = Color(0xFF4A3200),
            topLeft = Offset(cx + 1.5f * u, cy - 30f * u),
            size = Size(13f * u, 6f * u),
            cornerRadius = CornerRadius(2.5f * u),
        )

        // Cos de la garrafa
        val bodyLeft = cx - 19f * u
        val bodyTop = cy - 17f * u
        val bodyW = 38f * u
        val bodyH = 44f * u
        val bodyRadius = CornerRadius(8f * u)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFD43B), Color(0xFFFFBE0B), Color(0xFFF59F00)),
                startY = bodyTop,
                endY = bodyTop + bodyH,
            ),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = bodyRadius,
        )
        // Brillantor lateral
        drawRoundRect(
            color = Color.White.copy(alpha = 0.32f),
            topLeft = Offset(bodyLeft + 4f * u, bodyTop + 4f * u),
            size = Size(7f * u, bodyH - 8f * u),
            cornerRadius = CornerRadius(3.5f * u),
        )
        // Relleus en X
        val rib = Color(0xFFC97A00).copy(alpha = 0.55f)
        drawLine(rib, Offset(cx - 11f * u, cy - 2f * u), Offset(cx + 11f * u, cy + 21f * u), strokeWidth = 2.6f * u, cap = StrokeCap.Round)
        drawLine(rib, Offset(cx + 11f * u, cy - 2f * u), Offset(cx - 11f * u, cy + 21f * u), strokeWidth = 2.6f * u, cap = StrokeCap.Round)

        // Gota blanca
        val drop = Path().apply {
            moveTo(cx, cy - 5f * u)
            cubicTo(cx + 2f * u, cy, cx + 8.5f * u, cy + 5f * u, cx + 8.5f * u, cy + 10f * u)
            cubicTo(cx + 8.5f * u, cy + 15f * u, cx + 4.5f * u, cy + 18f * u, cx, cy + 18f * u)
            cubicTo(cx - 4.5f * u, cy + 18f * u, cx - 8.5f * u, cy + 15f * u, cx - 8.5f * u, cy + 10f * u)
            cubicTo(cx - 8.5f * u, cy + 5f * u, cx - 2f * u, cy, cx, cy - 5f * u)
            close()
        }
        drawPath(drop, Color(0xFFFFF9E6))
        drawCircle(Color(0xFFFFE9A8), radius = 2.2f * u, center = Offset(cx - 2.8f * u, cy + 10.5f * u), alpha = 0.9f)

        // Contorn
        drawRoundRect(
            color = Color(0xFF7A4A00),
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = bodyRadius,
            style = Stroke(width = 2.2f * u),
        )
    }
}
