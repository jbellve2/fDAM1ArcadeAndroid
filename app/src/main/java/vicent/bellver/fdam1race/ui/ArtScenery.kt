package vicent.bellver.fdam1race.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import vicent.bellver.fdam1race.game.GameConfig
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Fracció de l'amplada de la pantalla que ocupa l'asfalt. */
internal const val ROAD_FRACTION = 0.70f
internal val TWO_PI_F = (2.0 * PI).toFloat()

internal fun roadLeftPx(width: Float): Float = width * (1f - ROAD_FRACTION) / 2f
internal fun worldScale(width: Float): Float = width * ROAD_FRACTION / GameConfig.ROAD_WIDTH
internal fun worldHeightFor(width: Float, height: Float): Float = height / worldScale(width)
internal fun wrapPeriod(y: Float): Float {
    val p = GameConfig.SCENERY_PERIOD
    return ((y % p) + p) % p
}

/** Paleta de colors del món (carretera, gespa, decorat...). */
internal object Palette {
    val Grass = Color(0xFF4CA65A)
    val GrassDark = Color(0xFF459B52)
    val Sand = Color(0xFFD9C49C)
    val SandDark = Color(0xFFB39C71)
    val CurbRed = Color(0xFFE5484D)
    val CurbWhite = Color(0xFFF5F1E6)
    val AsphaltTop = Color(0xFF3A404B)
    val AsphaltBottom = Color(0xFF292E36)
    val Line = Color(0xFFF7F3E3)
    val PlayerCar = Color(0xFFF03E3E)
}

// ---------------------------------------------------------------------------
// Decorat lateral (arbres, matolls, roques, flors...)
// ---------------------------------------------------------------------------

data class SceneryItem(
    val y: Float,
    val side: Int, // -1 = esquerra, +1 = dreta
    val offset: Float, // distància (unitats de món) des de la vora de l'asfalt
    val radius: Float,
    val tone: Int,
    val variant: Int = 0, // arbres: 0 = planifoli, 1 = pi
    val accent: Int = 0, // arbres: fruits; matolls: flors; roques: forma
)

data class RoadSpeckle(val y: Float, val x: Float, val w: Float, val h: Float, val light: Boolean)
data class RoadPatch(val y: Float, val x: Float, val w: Float, val h: Float)

class Scenery(
    val tufts: List<SceneryItem>,
    val bushes: List<SceneryItem>,
    val rocks: List<SceneryItem>,
    val trees: List<SceneryItem>,
    val speckles: List<RoadSpeckle>,
    val patches: List<RoadPatch>,
)

private val LEAF_PALETTES = arrayOf(
    arrayOf(Color(0xFF1E6B3A), Color(0xFF2F8B4D), Color(0xFF4DB268), Color(0xFF7AD68A)),
    arrayOf(Color(0xFF1B5E3A), Color(0xFF287A4C), Color(0xFF43A862), Color(0xFF72CE86)),
    arrayOf(Color(0xFF2A6F2F), Color(0xFF3D8F42), Color(0xFF5FB357), Color(0xFF8FDB80)),
)

private val PINE_PALETTES = arrayOf(
    arrayOf(Color(0xFF124A2C), Color(0xFF1C6B3F), Color(0xFF2A8A52), Color(0xFF51BA79)),
    arrayOf(Color(0xFF0F4028), Color(0xFF195E39), Color(0xFF257A4A), Color(0xFF48AE70)),
    arrayOf(Color(0xFF154D2E), Color(0xFF206841), Color(0xFF2F8552), Color(0xFF5CC183)),
)

private val BUSH_PALETTES = arrayOf(
    arrayOf(Color(0xFF2B7A44), Color(0xFF3E9E58), Color(0xFF6BC97D)),
    arrayOf(Color(0xFF256B3D), Color(0xFF358C50), Color(0xFF5FBF74)),
    arrayOf(Color(0xFF327F3A), Color(0xFF4CA253), Color(0xFF80D48A)),
)

/** Genera tot el decorat de manera determinista (no canvia entre partides). */
fun buildScenery(): Scenery {
    val rnd = Random(20261225)
    val period = GameConfig.SCENERY_PERIOD
    val trees = mutableListOf<SceneryItem>()
    val bushes = mutableListOf<SceneryItem>()
    val rocks = mutableListOf<SceneryItem>()
    val tufts = mutableListOf<SceneryItem>()

    for (side in intArrayOf(-1, 1)) {
        // Arbres principals (primera fila) i arbres llunyans (segona fila, una mica retallats per la pantalla).
        val segments = 9
        val segLen = period / segments
        for (i in 0 until segments) {
            if (rnd.nextFloat() < 0.84f) {
                trees.add(
                    SceneryItem(
                        y = i * segLen + rnd.nextFloat() * segLen * 0.55f + 6f,
                        side = side,
                        offset = 26f + rnd.nextFloat() * 12f,
                        radius = 15f + rnd.nextFloat() * 7f,
                        tone = rnd.nextInt(3),
                        variant = if (rnd.nextFloat() < 0.34f) 1 else 0,
                        accent = if (rnd.nextFloat() < 0.30f) 1 else 0,
                    ),
                )
            }
            if (rnd.nextFloat() < 0.42f) {
                trees.add(
                    SceneryItem(
                        y = (i + 0.5f) * segLen + rnd.nextFloat() * 24f,
                        side = side,
                        offset = 49f + rnd.nextFloat() * 9f,
                        radius = 11f + rnd.nextFloat() * 5f,
                        tone = rnd.nextInt(3),
                        variant = if (rnd.nextFloat() < 0.45f) 1 else 0,
                        accent = if (rnd.nextFloat() < 0.25f) 1 else 0,
                    ),
                )
            }
        }

        // Matolls arran de la vora de la carretera.
        val bushCount = 22
        for (i in 0 until bushCount) {
            if (rnd.nextFloat() < 0.64f) {
                val accentRoll = rnd.nextFloat()
                bushes.add(
                    SceneryItem(
                        y = i * (period / bushCount) + rnd.nextFloat() * 30f,
                        side = side,
                        offset = 13f + rnd.nextFloat() * 9f,
                        radius = 6f + rnd.nextFloat() * 4f,
                        tone = rnd.nextInt(3),
                        accent = when {
                            accentRoll < 0.30f -> 1
                            accentRoll < 0.55f -> 2
                            else -> 0
                        },
                    ),
                )
            }
        }

        // Roques.
        for (i in 0 until 5) {
            rocks.add(
                SceneryItem(
                    y = rnd.nextFloat() * period,
                    side = side,
                    offset = 9f + rnd.nextFloat() * 9f,
                    radius = 3.4f + rnd.nextFloat() * 3.2f,
                    tone = rnd.nextInt(3),
                    accent = rnd.nextInt(3),
                ),
            )
        }

        // Brins d'herba i floretes.
        for (i in 0 until 52) {
            tufts.add(
                SceneryItem(
                    y = rnd.nextFloat() * period,
                    side = side,
                    offset = 8f + rnd.nextFloat() * 48f,
                    radius = 1.7f + rnd.nextFloat() * 1.5f,
                    tone = rnd.nextInt(2),
                    variant = 0,
                    accent = if (rnd.nextFloat() < 0.24f) 1 else 0,
                ),
            )
        }
    }

    val speckles = List(80) {
        RoadSpeckle(
            y = rnd.nextFloat() * period,
            x = 18f + rnd.nextFloat() * 264f,
            w = 1.5f + rnd.nextFloat() * 5f,
            h = 0.8f + rnd.nextFloat() * 1.8f,
            light = rnd.nextBoolean(),
        )
    }
    val patches = List(5) {
        RoadPatch(
            y = it * 200f + rnd.nextFloat() * 70f,
            x = 26f + rnd.nextFloat() * 100f,
            w = 55f + rnd.nextFloat() * 70f,
            h = 90f + rnd.nextFloat() * 150f,
        )
    }

    return Scenery(tufts, bushes, rocks, trees, speckles, patches)
}

/**
 * Dibuixa una llista d'elements del decorat aplicant l'scroll vertical.
 * Cada element es dibuixa en dues còpies separades pel període per cobrir pantalles molt altes.
 */
internal fun DrawScope.drawSceneryLayer(
    items: List<SceneryItem>,
    scroll: Float,
    roadLeft: Float,
    roadRight: Float,
    scale: Float,
    worldHeight: Float,
    draw: DrawScope.(cx: Float, cy: Float, r: Float, item: SceneryItem) -> Unit,
) {
    for (item in items) {
        val baseY = wrapPeriod(item.y + scroll)
        for (copy in 0..1) {
            val wy = baseY - copy * GameConfig.SCENERY_PERIOD
            if (wy < -80f || wy > worldHeight + 80f) continue
            val cx = if (item.side < 0) roadLeft - item.offset * scale else roadRight + item.offset * scale
            draw(cx, wy * scale, item.radius * scale, item)
        }
    }
}

internal fun DrawScope.drawTuft(cx: Float, cy: Float, r: Float, item: SceneryItem) {
    if (item.accent == 1) {
        val petal = if (item.tone == 0) Color(0xFFFFE066) else Color(0xFFFFFFFF)
        val center = if (item.tone == 0) Color(0xFFFF9F1C) else Color(0xFFFFD43B)
        repeat(3) { i ->
            val angle = i * TWO_PI_F / 3f + item.y
            drawCircle(petal, r * 0.9f, Offset(cx + cos(angle) * r * 0.72f, cy + sin(angle) * r * 0.72f))
        }
        drawCircle(center, r * 0.6f, Offset(cx, cy))
    } else {
        val color = if (item.tone == 0) Color(0xFF3B8C4D) else Color(0xFF79D189)
        val w = (r * 0.42f).coerceAtLeast(1f)
        drawLine(color, Offset(cx, cy + r * 0.8f), Offset(cx - r * 0.85f, cy - r * 0.9f), strokeWidth = w, cap = StrokeCap.Round)
        drawLine(color, Offset(cx, cy + r * 0.8f), Offset(cx + r * 0.1f, cy - r * 1.25f), strokeWidth = w, cap = StrokeCap.Round)
        drawLine(color, Offset(cx, cy + r * 0.8f), Offset(cx + r * 0.9f, cy - r * 0.7f), strokeWidth = w, cap = StrokeCap.Round)
    }
}

internal fun DrawScope.drawBush(cx: Float, cy: Float, r: Float, item: SceneryItem) {
    val pal = BUSH_PALETTES[item.tone % BUSH_PALETTES.size]
    drawOval(
        color = Color(0x30000000),
        topLeft = Offset(cx - r * 0.95f + r * 0.25f, cy - r * 0.70f + r * 0.32f),
        size = Size(r * 1.9f, r * 1.4f),
    )
    drawCircle(pal[0], r * 0.90f, Offset(cx, cy))
    drawCircle(pal[1], r * 0.64f, Offset(cx - r * 0.52f, cy + r * 0.12f))
    drawCircle(pal[1], r * 0.60f, Offset(cx + r * 0.50f, cy + r * 0.16f))
    drawCircle(pal[1], r * 0.66f, Offset(cx, cy - r * 0.22f))
    drawCircle(pal[2], r * 0.40f, Offset(cx - r * 0.34f, cy - r * 0.20f))
    drawCircle(pal[2], r * 0.30f, Offset(cx + r * 0.30f, cy - r * 0.26f))
    drawCircle(pal[2].copy(alpha = 0.6f), r * 0.24f, Offset(cx + r * 0.36f, cy + r * 0.26f))

    if (item.accent == 1 || item.accent == 2) {
        val petals = if (item.accent == 1) Color(0xFFFFE066) else Color(0xFFFFFFFF)
        val centers = if (item.accent == 1) Color(0xFFFF9F1C) else Color(0xFFFFD43B)
        val spots = arrayOf(
            floatArrayOf(-0.30f, -0.28f),
            floatArrayOf(0.28f, -0.12f),
            floatArrayOf(0.02f, 0.26f),
            floatArrayOf(0.42f, 0.30f),
        )
        for (s in spots) {
            val fx = cx + s[0] * r
            val fy = cy + s[1] * r
            drawCircle(petals, r * 0.14f, Offset(fx, fy))
            drawCircle(centers, r * 0.07f, Offset(fx, fy))
        }
    }
}

private fun rockPath(cx: Float, cy: Float, r: Float, seed: Int): Path {
    val path = Path()
    val points = 6
    val startAngle = seed * 0.71f
    for (i in 0 until points) {
        val angle = startAngle + i * (TWO_PI_F / points)
        val wobble = 0.80f + 0.20f * (((seed * 37 + i * 53) % 7) / 6f)
        val px = cx + cos(angle) * r * wobble
        val py = cy + sin(angle) * r * wobble * 0.88f
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    return path
}

internal fun DrawScope.drawRock(cx: Float, cy: Float, r: Float, item: SceneryItem) {
    val seed = item.tone + item.accent * 3 + (item.side + 2) * 11
    drawOval(
        color = Color(0x33000000),
        topLeft = Offset(cx - r * 0.95f + r * 0.3f, cy - r * 0.7f + r * 0.35f),
        size = Size(r * 1.9f, r * 1.35f),
    )
    val base = rockPath(cx, cy, r, seed)
    drawPath(base, Color(0xFF8D99AE))
    val highlight = rockPath(cx - r * 0.18f, cy - r * 0.20f, r * 0.55f, seed + 2)
    drawPath(highlight, Color(0xFFBAC4D6))
    drawPath(base, Color(0xFF5C677D), style = Stroke(width = (r * 0.16f).coerceAtLeast(1f), join = androidx.compose.ui.graphics.StrokeJoin.Round))
}

private fun spikyPath(cx: Float, cy: Float, r: Float, spikes: Int, innerRatio: Float, rotationDeg: Float): Path {
    val path = Path()
    val rotation = rotationDeg * PI.toFloat() / 180f
    val total = spikes * 2
    for (i in 0 until total) {
        val angle = rotation + i * (TWO_PI_F / total)
        val rr = if (i % 2 == 0) r else r * innerRatio
        val x = cx + cos(angle) * rr
        val y = cy + sin(angle) * rr
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

internal fun DrawScope.drawTree(cx: Float, cy: Float, r: Float, item: SceneryItem) {
    // Ombra
    drawOval(
        color = Color(0x3A000000),
        topLeft = Offset(cx - r * 0.95f + r * 0.28f, cy - r * 0.78f + r * 0.40f),
        size = Size(r * 1.9f, r * 1.56f),
    )

    if (item.variant == 0) {
        // Arbre planifoli: corona rodona amb diverses capes de fullatge.
        val pal = LEAF_PALETTES[item.tone % LEAF_PALETTES.size]
        drawCircle(pal[0], r, Offset(cx, cy))
        for (i in 0 until 6) {
            val angle = i * (TWO_PI_F / 6f) + item.tone * 0.9f
            drawCircle(pal[1], r * 0.46f, Offset(cx + cos(angle) * r * 0.56f, cy + sin(angle) * r * 0.56f))
        }
        drawCircle(pal[1], r * 0.80f, Offset(cx - r * 0.05f, cy - r * 0.06f))
        drawCircle(pal[2], r * 0.52f, Offset(cx - r * 0.22f, cy - r * 0.22f))
        drawCircle(pal[2], r * 0.30f, Offset(cx + r * 0.30f, cy + r * 0.18f))
        drawCircle(pal[3], r * 0.28f, Offset(cx - r * 0.30f, cy - r * 0.32f))
        drawCircle(pal[3], r * 0.14f, Offset(cx + r * 0.10f, cy - r * 0.08f))
        if (item.accent == 1) {
            val fruit = Color(0xFFFF8A3D)
            drawCircle(fruit, r * 0.10f, Offset(cx + r * 0.34f, cy - r * 0.12f))
            drawCircle(fruit, r * 0.09f, Offset(cx - r * 0.08f, cy + r * 0.34f))
            drawCircle(fruit, r * 0.08f, Offset(cx + r * 0.08f, cy + r * 0.10f))
        }
    } else {
        // Pi: corona punxant en forma d'estrella de diverses capes.
        val pal = PINE_PALETTES[item.tone % PINE_PALETTES.size]
        val rotation = item.tone * 17f
        drawPath(spikyPath(cx, cy, r, 11, 0.72f, rotation), pal[0])
        drawPath(spikyPath(cx - r * 0.04f, cy - r * 0.05f, r * 0.84f, 11, 0.70f, rotation + 8f), pal[1])
        drawPath(spikyPath(cx - r * 0.12f, cy - r * 0.12f, r * 0.58f, 10, 0.68f, rotation + 14f), pal[2])
        drawCircle(pal[3], r * 0.20f, Offset(cx - r * 0.16f, cy - r * 0.20f))
        drawCircle(pal[3].copy(alpha = 0.85f), r * 0.10f, Offset(cx + r * 0.05f, cy - r * 0.02f))
    }
}
