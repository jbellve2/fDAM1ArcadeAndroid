package vicent.bellver.fdam1race.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import vicent.bellver.fdam1race.game.GameConfig
import vicent.bellver.fdam1race.game.GameEngine
import vicent.bellver.fdam1race.game.GameOverReason
import vicent.bellver.fdam1race.game.GameStatus
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dibuixa tota l'escena del joc: carretera, decorat, cotxes, combustible i efectes.
 * S'ha de cridar des del Canvas amb una mida coneguda.
 */
fun DrawScope.drawGame(engine: GameEngine, scenery: Scenery) {
    val scale = worldScale(size.width)
    val shake = engine.shake
    if (shake > 0.001f) {
        val t = engine.gameOverTime
        val dx = sin(t * 63f) * shake * 10f * scale
        val dy = cos(t * 49f) * shake * 8f * scale
        // Escala lleugerament ampliada perquè el tremolor no deixi veure les vores.
        withTransform({
            translate(dx, dy)
            scale(1.05f, 1.05f, pivot = Offset(size.width / 2f, size.height / 2f))
        }) {
            drawScene(engine, scenery, scale)
        }
    } else {
        drawScene(engine, scenery, scale)
    }
}

private fun DrawScope.drawScene(engine: GameEngine, scenery: Scenery, scale: Float) {
    val width = size.width
    val height = size.height
    val roadLeft = roadLeftPx(width)
    val roadWidth = width * ROAD_FRACTION
    val roadRight = roadLeft + roadWidth
    val worldH = height / scale
    val scroll = engine.scroll

    // 1. Gespa de fons amb franges alternes que es desplacen amb el món.
    drawRect(color = Palette.Grass, topLeft = Offset.Zero, size = Size(width, height))
    val stripePeriod = 120f
    val stripeHeight = 60f
    var stripeTop = (scroll % stripePeriod) - stripePeriod
    while (stripeTop < worldH + 4f) {
        drawRect(
            color = Palette.GrassDark,
            topLeft = Offset(0f, stripeTop * scale),
            size = Size(width, stripeHeight * scale),
        )
        stripeTop += stripePeriod
    }

    // 2. Brins d'herba i floretes.
    drawSceneryLayer(scenery.tufts, scroll, roadLeft, roadRight, scale, worldH) { cx, cy, r, item ->
        drawTuft(cx, cy, r, item)
    }

    // 3. Vores de sorra.
    val curbW = 7f * scale
    val sandW = 5.5f * scale
    drawRect(color = Palette.Sand, topLeft = Offset(roadLeft - curbW - sandW, 0f), size = Size(sandW, height))
    drawRect(color = Palette.Sand, topLeft = Offset(roadRight + curbW, 0f), size = Size(sandW, height))
    val sandEdge = 1.6f * scale
    drawRect(
        color = Palette.SandDark.copy(alpha = 0.75f),
        topLeft = Offset(roadLeft - curbW - sandW - sandEdge, 0f),
        size = Size(sandEdge, height),
    )
    drawRect(
        color = Palette.SandDark.copy(alpha = 0.75f),
        topLeft = Offset(roadRight + curbW + sandW, 0f),
        size = Size(sandEdge, height),
    )

    // 4. Asfalt.
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Palette.AsphaltTop, Palette.AsphaltBottom),
            startY = 0f,
            endY = height,
        ),
        topLeft = Offset(roadLeft, 0f),
        size = Size(roadWidth, height),
    )

    // 5. Petjades de pneumàtics (franges subtilment més fosques).
    for (lane in 0 until GameConfig.LANE_COUNT) {
        val laneCenter = GameConfig.LANE_WIDTH * (lane + 0.5f)
        for (side in intArrayOf(-1, 1)) {
            val centerX = roadLeft + (laneCenter + side * 16f) * scale
            drawRect(
                color = Color.Black.copy(alpha = 0.085f),
                topLeft = Offset(centerX - 4.5f * scale, 0f),
                size = Size(9f * scale, height),
            )
        }
    }

    // 6. Taques de reparació de l'asfalt.
    drawPatches(scenery, scroll, roadLeft, scale, worldH)

    // 7. Textura (pedretes clares i fosques).
    drawSpeckles(scenery, scroll, roadLeft, scale, worldH)

    // 8. Vores alternes vermelles i blanques.
    drawCurbs(scroll, roadLeft, roadRight, curbW, scale, height, worldH)

    // 9. Línies contínues de la vora.
    val edgeLineW = 4f * scale
    val edgeLineColor = Palette.Line.copy(alpha = 0.92f)
    drawRect(
        color = edgeLineColor,
        topLeft = Offset(roadLeft + 12f * scale, 0f),
        size = Size(edgeLineW, height),
    )
    drawRect(
        color = edgeLineColor,
        topLeft = Offset(roadLeft + (GameConfig.ROAD_WIDTH - 12f) * scale - edgeLineW, 0f),
        size = Size(edgeLineW, height),
    )

    // 10. Línies discontínues dels carrils.
    drawLaneDashes(scroll, roadLeft, scale, worldH)

    // 11. Decorat lateral: roques, matolls i arbres.
    drawSceneryLayer(scenery.rocks, scroll, roadLeft, roadRight, scale, worldH) { cx, cy, r, item ->
        drawRock(cx, cy, r, item)
    }
    drawSceneryLayer(scenery.bushes, scroll, roadLeft, roadRight, scale, worldH) { cx, cy, r, item ->
        drawBush(cx, cy, r, item)
    }
    drawSceneryLayer(scenery.trees, scroll, roadLeft, roadRight, scale, worldH) { cx, cy, r, item ->
        drawTree(cx, cy, r, item)
    }

    // 12. Garrafes de combustible.
    for (can in engine.fuels) {
        val cx = roadLeft + can.x * scale
        val cy = can.y * scale
        if (cy < -90f * scale || cy > height + 90f * scale) continue
        drawFuelCan(cx, cy, scale, engine.time, can.phase)
    }

    // 13. Cotxes del trànsit.
    for (enemy in engine.enemies) {
        val cx = roadLeft + enemy.x * scale
        val cy = enemy.y * scale
        val margin = (enemy.type.length + 20f) * scale
        if (cy < -margin || cy > height + margin) continue
        drawEnemyCar(enemy, cx, cy, scale)
    }

    // 14. Cotxe del jugador.
    if (engine.status != GameStatus.MENU) {
        val px = roadLeft + engine.playerX * scale
        val py = engine.playerY * scale
        drawPlayerCar(px, py, scale, engine.playerTilt)

        // Anell daurat en recollir combustible.
        if (engine.fuelFlash > 0f) {
            val flash = engine.fuelFlash
            drawCircle(
                color = Color(0xFF8CE99A),
                radius = (50f + 26f * (1f - flash)) * scale,
                center = Offset(px, py),
                alpha = flash * 0.55f,
                style = Stroke(width = (3f + 3f * flash) * scale),
            )
        }
    }

    // 15. Explosió en xocar.
    if (engine.status == GameStatus.GAME_OVER &&
        engine.gameOverReason == GameOverReason.CRASH &&
        engine.gameOverTime < 0.5f
    ) {
        val progress = (engine.gameOverTime / 0.5f).coerceIn(0f, 1f)
        val center = Offset(roadLeft + engine.crashX * scale, engine.crashY * scale)
        val radius = (34f + 215f * progress) * scale
        val alpha = (1f - progress) * (1f - progress)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF6C2), Color(0xCCFFB703), Color(0x66FF5A1F), Color(0x00FF5A1F)),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
            alpha = alpha,
        )
        drawCircle(
            color = Color(0xFFFFE066),
            radius = radius * 0.92f,
            center = center,
            alpha = alpha * 0.75f,
            style = Stroke(width = (1f - progress) * 6f * scale + 1.5f),
        )
    }

    // 16. Partícules (espurnes, fum, explosió).
    for (particle in engine.particles) {
        val lifeRatio = (particle.life / particle.maxLife).coerceIn(0f, 1f)
        drawCircle(
            color = Color(particle.colorArgb).copy(alpha = lifeRatio),
            radius = particle.radius * scale,
            center = Offset(roadLeft + particle.x * scale, particle.y * scale),
        )
    }
}

private fun DrawScope.drawPatches(scenery: Scenery, scroll: Float, roadLeft: Float, scale: Float, worldH: Float) {
    for (patch in scenery.patches) {
        val baseY = wrapPeriod(patch.y + scroll)
        for (copy in 0..1) {
            val wy = baseY - copy * GameConfig.SCENERY_PERIOD
            if (wy > worldH + 10f || wy + patch.h < -10f) continue
            drawRoundRect(
                color = Color(0xFF1C2026).copy(alpha = 0.26f),
                topLeft = Offset(roadLeft + patch.x * scale, wy * scale),
                size = Size(patch.w * scale, patch.h * scale),
                cornerRadius = CornerRadius(12f * scale),
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.035f),
                topLeft = Offset(roadLeft + (patch.x + 4f) * scale, wy * scale + 2.5f * scale),
                size = Size((patch.w - 8f).coerceAtLeast(1f) * scale, 3f * scale),
                cornerRadius = CornerRadius(1.5f * scale),
            )
        }
    }
}

private fun DrawScope.drawSpeckles(scenery: Scenery, scroll: Float, roadLeft: Float, scale: Float, worldH: Float) {
    for (speckle in scenery.speckles) {
        val baseY = wrapPeriod(speckle.y + scroll)
        for (copy in 0..1) {
            val wy = baseY - copy * GameConfig.SCENERY_PERIOD
            if (wy < -4f || wy > worldH + 4f) continue
            drawRoundRect(
                color = if (speckle.light) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.15f),
                topLeft = Offset(roadLeft + speckle.x * scale, wy * scale),
                size = Size(speckle.w * scale, speckle.h * scale),
                cornerRadius = CornerRadius(speckle.h * scale / 2f),
            )
        }
    }
}

private fun DrawScope.drawCurbs(
    scroll: Float,
    roadLeft: Float,
    roadRight: Float,
    curbW: Float,
    scale: Float,
    height: Float,
    worldH: Float,
) {
    val period = 60f
    val segment = 30f
    var y = (scroll % period) - period
    while (y < worldH + 4f) {
        val mid = y + segment
        // Segment vermell
        drawRect(Palette.CurbRed, Offset(roadLeft - curbW, y * scale), Size(curbW, segment * scale))
        drawRect(Palette.CurbRed, Offset(roadRight, y * scale), Size(curbW, segment * scale))
        // Segment blanc
        drawRect(Palette.CurbWhite, Offset(roadLeft - curbW, mid * scale), Size(curbW, segment * scale))
        drawRect(Palette.CurbWhite, Offset(roadRight, mid * scale), Size(curbW, segment * scale))
        y += period
    }
    // Relleu exterior de les voreres i ombra interior a l'asfalt.
    val edge = 1.4f * scale
    drawRect(Color.Black.copy(alpha = 0.28f), Offset(roadLeft - curbW - edge, 0f), Size(edge, height))
    drawRect(Color.Black.copy(alpha = 0.28f), Offset(roadRight + curbW, 0f), Size(edge, height))
    drawRect(Color.Black.copy(alpha = 0.16f), Offset(roadLeft, 0f), Size(2.2f * scale, height))
    drawRect(Color.Black.copy(alpha = 0.16f), Offset(roadRight - 2.2f * scale, 0f), Size(2.2f * scale, height))
}

private fun DrawScope.drawLaneDashes(scroll: Float, roadLeft: Float, scale: Float, worldH: Float) {
    val dashLength = 46f
    val dashGap = 42f
    val period = dashLength + dashGap
    val dashW = 5.5f * scale
    var y = (scroll % period) - period
    while (y < worldH + period) {
        if (y + dashLength > 0f) {
            for (divider in 1 until GameConfig.LANE_COUNT) {
                val worldX = divider * GameConfig.LANE_WIDTH
                val left = roadLeft + worldX * scale - dashW / 2f
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.18f),
                    topLeft = Offset(left + 1.2f * scale, y * scale + 1.5f * scale),
                    size = Size(dashW, dashLength * scale),
                    cornerRadius = CornerRadius(dashW / 2f),
                )
                drawRoundRect(
                    color = Palette.Line.copy(alpha = 0.92f),
                    topLeft = Offset(left, y * scale),
                    size = Size(dashW, dashLength * scale),
                    cornerRadius = CornerRadius(dashW / 2f),
                )
            }
        }
        y += period
    }
}
