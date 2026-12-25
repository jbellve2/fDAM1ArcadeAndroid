package vicent.bellver.fdam1race.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vicent.bellver.fdam1race.game.GameEngine
import vicent.bellver.fdam1race.game.GameOverReason
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ---------------------------------------------------------------------------
// Menú principal
// ---------------------------------------------------------------------------

@Composable
fun MenuOverlay(bestScore: Int, onStart: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xE00B132B), Color(0xBF0B132B), Color(0xF50B132B)),
                ),
            )
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center,
    ) {
        PopIn {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                // Etiqueta superior
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x33FFB703))
                        .border(1.dp, Color(0xFFFFB703).copy(alpha = 0.55f), RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "ARCADE DE COTXES",
                        color = GoldLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp,
                    )
                }
                Spacer(Modifier.height(10.dp))

                // Títol
                Text(
                    text = "CAR",
                    color = Color.White,
                    fontSize = 58.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 2.sp,
                    lineHeight = 56.sp,
                    style = TextStyle(shadow = Shadow(Color(0xCC000000), Offset(0f, 6f), 12f)),
                )
                Text(
                    text = "RUNNER",
                    color = Gold,
                    fontSize = 58.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 2.sp,
                    lineHeight = 56.sp,
                    style = TextStyle(shadow = Shadow(Color(0xCC000000), Offset(0f, 6f), 12f)),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Esquiva cotxes, recull combustible i aguanta el màxim de temps possible.",
                    color = Color.White.copy(alpha = 0.80f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp,
                )
                Spacer(Modifier.height(20.dp))

                // Targeta d'instruccions
                Column(
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0x99101726))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp),
                ) {
                    InstructionRow(icon = { CarBadge() }, text = "Arrossega el dit per moure el cotxe entre els tres carrils.")
                    InstructionRow(icon = { FuelBadge() }, text = "Recull les garrafes grogues: et donen +24% de combustible i +50 punts.")
                    InstructionRow(icon = { WarningBadge() }, text = "Si xoques contra un cotxe o et quedes sense combustible, perds.")
                    InstructionRow(icon = { SpeedBadge() }, text = "La velocitat augmenta a poc a poc: cada vegada costa més esquivar!")
                }
                Spacer(Modifier.height(18.dp))

                // Rècord
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xA6101726))
                        .border(1.dp, GoldLight.copy(alpha = 0.4f), RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = "RÈCORD",
                        color = GoldLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.6.sp,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = bestScore.toString(),
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
                Spacer(Modifier.height(20.dp))

                GameButton(
                    text = "COMENÇA",
                    onClick = onStart,
                    fontSize = 22.sp,
                    horizontalPadding = 56.dp,
                    verticalPadding = 17.dp,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Consell: mira sempre la part superior de la carretera.",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun InstructionRow(icon: @Composable () -> Unit, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(38.dp), contentAlignment = Alignment.Center) { icon() }
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 17.sp,
            modifier = Modifier.weight(1f),
        )
    }
}

// ---------------------------------------------------------------------------
// Pausa
// ---------------------------------------------------------------------------

@Composable
fun PauseOverlay(
    engine: GameEngine,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMenu: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC20A101C))
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center,
    ) {
        PopIn {
            OverlayCard(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text = "PAUSA",
                    color = Color.White,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 2.sp,
                    style = TextStyle(shadow = Shadow(Color(0xCC000000), Offset(0f, 4f), 10f)),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "La partida està aturada",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatChip(
                        label = "PUNTS",
                        value = engine.scoreInt.toString(),
                        accent = GoldLight,
                        modifier = Modifier.weight(1f),
                    )
                    StatChip(
                        label = "COMBUSTIBLE",
                        value = "${engine.fuelInt}%",
                        accent = if (engine.isLowFuel) SoftRed else MintGreen,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(22.dp))
                GameButton(
                    text = "CONTINUA",
                    onClick = onResume,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 19.sp,
                )
                Spacer(Modifier.height(10.dp))
                GameButton(
                    text = "REINICIA",
                    onClick = onRestart,
                    modifier = Modifier.fillMaxWidth(),
                    primary = false,
                    fontSize = 16.sp,
                    verticalPadding = 13.dp,
                )
                Spacer(Modifier.height(8.dp))
                GameButton(
                    text = "TORNA AL MENÚ",
                    onClick = onMenu,
                    modifier = Modifier.fillMaxWidth(),
                    primary = false,
                    fontSize = 16.sp,
                    verticalPadding = 13.dp,
                )
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x66101726))
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.65f),
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.2.sp,
        )
        Text(
            text = value,
            color = accent,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
        )
    }
}

// ---------------------------------------------------------------------------
// Game Over
// ---------------------------------------------------------------------------

@Composable
fun GameOverOverlay(
    engine: GameEngine,
    bestScore: Int,
    newRecord: Boolean,
    onRetry: () -> Unit,
    onMenu: () -> Unit,
) {
    val isCrash = engine.gameOverReason != GameOverReason.OUT_OF_FUEL
    val title = if (isCrash) "HAS XOCAT!" else "SENSE COMBUSTIBLE!"
    val message = if (isCrash) {
        "El teu cotxe ha xocat contra un altre vehicle."
    } else {
        "T'has quedat sense benzina a mig camí."
    }
    val accent = if (isCrash) Color(0xFFFF8787) else Gold

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xCC0A0F1A), Color(0xEB0A0F1A))),
            )
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center,
    ) {
        PopIn {
            OverlayCard(modifier = Modifier.padding(horizontal = 24.dp)) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f))
                        .border(2.dp, accent.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isCrash) {
                        CrashBadge(modifier = Modifier.size(46.dp))
                    } else {
                        FuelDropGlyph(modifier = Modifier.size(36.dp), color = accent)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "GAME OVER",
                    color = Color.White,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 1.5.sp,
                    lineHeight = 42.sp,
                    style = TextStyle(shadow = Shadow(Color(0xCC000000), Offset(0f, 4f), 10f)),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = title,
                    color = accent,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = message,
                    color = Color.White.copy(alpha = 0.74f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))

                // Puntuació
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0x66101726))
                        .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(20.dp))
                        .padding(vertical = 12.dp),
                ) {
                    Text(
                        text = "PUNTUACIÓ",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.8.sp,
                    )
                    Text(
                        text = engine.scoreInt.toString(),
                        color = Color.White,
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 50.sp,
                    )
                    if (newRecord) {
                        Text(
                            text = "NOU RÈCORD!",
                            color = GoldLight,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp,
                        )
                    } else {
                        Text(
                            text = "Rècord: $bestScore",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                GameButton(
                    text = "TORNA-HO A PROVAR",
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 18.sp,
                )
                Spacer(Modifier.height(10.dp))
                GameButton(
                    text = "MENÚ",
                    onClick = onMenu,
                    modifier = Modifier.fillMaxWidth(),
                    primary = false,
                    fontSize = 16.sp,
                    verticalPadding = 13.dp,
                )
            }
        }
    }
}

@Composable
private fun CrashBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val c = Offset(w / 2f, h / 2f)
        val outer = minOf(w, h) * 0.46f
        val spikes = 10
        val path = Path()
        for (i in 0 until spikes * 2) {
            val angle = (-90f + i * 180f / spikes) * PI.toFloat() / 180f
            val radius = if (i % 2 == 0) outer else outer * 0.62f
            val x = c.x + cos(angle) * radius
            val y = c.y + sin(angle) * radius
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, Color(0xFFFFB703))
        drawCircle(Color(0xFFFF6B3D), outer * 0.55f, c)
        drawCircle(Color(0xFFFFF3BF), outer * 0.26f, c)
    }
}

// ---------------------------------------------------------------------------
// Icones de les instruccions
// ---------------------------------------------------------------------------

@Composable
private fun CarBadge() {
    Canvas(modifier = Modifier.size(38.dp)) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        drawCircle(Color(0xFF21365C), radius = w * 0.48f, center = Offset(cx, cy))
        drawCircle(Color.White.copy(alpha = 0.12f), radius = w * 0.48f, center = Offset(cx, cy), style = Stroke(1.5f))

        val bodyW = w * 0.36f
        val bodyH = h * 0.56f
        val left = cx - bodyW / 2f
        val top = cy - bodyH / 2f
        // Rodes
        val wheelW = w * 0.07f
        val wheelH = bodyH * 0.20f
        for (side in intArrayOf(-1, 1)) {
            val wheelX = cx + side * (bodyW / 2f + w * 0.005f) - wheelW / 2f
            drawRoundRect(Color(0xFF0B0F15), Offset(wheelX, top + bodyH * 0.14f), Size(wheelW, wheelH), CornerRadius(w * 0.025f))
            drawRoundRect(Color(0xFF0B0F15), Offset(wheelX, top + bodyH * 0.66f), Size(wheelW, wheelH), CornerRadius(w * 0.025f))
        }
        // Carrosseria vermella
        drawRoundRect(Color(0xFFFF4D5A), Offset(left, top), Size(bodyW, bodyH), CornerRadius(bodyW * 0.32f))
        // Franges blanques
        val stripeW = bodyW * 0.09f
        for (side in intArrayOf(-1, 1)) {
            drawRoundRect(
                Color.White.copy(alpha = 0.9f),
                Offset(cx + side * bodyW * 0.11f - stripeW / 2f, top + bodyH * 0.05f),
                Size(stripeW, bodyH * 0.90f),
                CornerRadius(stripeW / 2f),
            )
        }
        // Parabrisa i lluneta
        drawRoundRect(Color(0xFF8FD0FF), Offset(cx - bodyW * 0.30f, top + bodyH * 0.24f), Size(bodyW * 0.60f, bodyH * 0.14f), CornerRadius(bodyW * 0.10f))
        drawRoundRect(Color(0xFF6FB2E6), Offset(cx - bodyW * 0.27f, top + bodyH * 0.64f), Size(bodyW * 0.54f, bodyH * 0.11f), CornerRadius(bodyW * 0.08f))
    }
}

@Composable
private fun FuelBadge() {
    Canvas(modifier = Modifier.size(38.dp)) {
        val w = size.width
        val h = size.height
        val c = Offset(w / 2f, h / 2f)
        drawCircle(Color(0xFF3A2C0A), radius = w * 0.48f, center = c)
        drawCircle(Color(0xFFFFC233).copy(alpha = 0.55f), radius = w * 0.48f, center = c, style = Stroke(1.5f))

        val canW = w * 0.40f
        val canH = h * 0.44f
        val left = c.x - canW / 2f
        val top = c.y - canH * 0.30f + h * 0.07f
        // Nansa i tap
        drawRoundRect(
            color = Color(0xFFFFD43B),
            topLeft = Offset(left - w * 0.01f, top - h * 0.10f),
            size = Size(w * 0.16f, h * 0.13f),
            cornerRadius = CornerRadius(w * 0.05f),
            style = Stroke(width = w * 0.055f),
        )
        drawRoundRect(
            color = Color(0xFF4A3200),
            topLeft = Offset(left + canW * 0.62f, top - h * 0.085f),
            size = Size(canW * 0.30f, h * 0.065f),
            cornerRadius = CornerRadius(w * 0.02f),
        )
        // Cos
        drawRoundRect(Color(0xFFFFD43B), Offset(left, top), Size(canW, canH), CornerRadius(canW * 0.22f))
        // Gota fosca
        val dropX = c.x
        val dropY = top + canH * 0.56f
        val dropR = canW * 0.17f
        val tip = Path().apply {
            moveTo(dropX, dropY - dropR * 1.9f)
            lineTo(dropX + dropR, dropY)
            lineTo(dropX - dropR, dropY)
            close()
        }
        drawPath(tip, Color(0xFF4A3200))
        drawCircle(Color(0xFF4A3200), radius = dropR, center = Offset(dropX, dropY))
    }
}

@Composable
private fun WarningBadge() {
    Canvas(modifier = Modifier.size(38.dp)) {
        val w = size.width
        val h = size.height
        val c = Offset(w / 2f, h / 2f)
        drawCircle(Color(0xFF3A1A1A), radius = w * 0.48f, center = c)
        drawCircle(Color(0xFFFF8787).copy(alpha = 0.55f), radius = w * 0.48f, center = c, style = Stroke(1.5f))

        val triangle = Path().apply {
            moveTo(c.x, h * 0.20f)
            lineTo(w * 0.83f, h * 0.77f)
            lineTo(w * 0.17f, h * 0.77f)
            close()
        }
        drawPath(triangle, Color(0xFFFFD43B))
        drawPath(
            triangle,
            Color(0xFFB37400),
            style = Stroke(width = w * 0.05f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawLine(Color(0xFF4A3200), Offset(c.x, h * 0.38f), Offset(c.x, h * 0.56f), strokeWidth = w * 0.075f, cap = StrokeCap.Round)
        drawCircle(Color(0xFF4A3200), radius = w * 0.042f, center = Offset(c.x, h * 0.67f))
    }
}

@Composable
private fun SpeedBadge() {
    Canvas(modifier = Modifier.size(38.dp)) {
        val w = size.width
        val h = size.height
        val c = Offset(w / 2f, h * 0.54f)
        drawCircle(Color(0xFF102A43), radius = w * 0.48f, center = Offset(w / 2f, h / 2f))
        drawCircle(Color(0xFF74C0FC).copy(alpha = 0.55f), radius = w * 0.48f, center = Offset(w / 2f, h / 2f), style = Stroke(1.5f))

        val arcRadius = w * 0.27f
        drawArc(
            color = Color(0xFF74C0FC),
            startAngle = 150f,
            sweepAngle = 240f,
            useCenter = false,
            topLeft = Offset(c.x - arcRadius, c.y - arcRadius),
            size = Size(arcRadius * 2f, arcRadius * 2f),
            style = Stroke(width = w * 0.07f, cap = StrokeCap.Round),
        )
        val angle = (150f + 240f * 0.72f) * PI.toFloat() / 180f
        drawLine(
            color = Color(0xFFFF6B6B),
            start = c,
            end = Offset(c.x + cos(angle) * arcRadius * 0.85f, c.y + sin(angle) * arcRadius * 0.85f),
            strokeWidth = w * 0.065f,
            cap = StrokeCap.Round,
        )
        drawCircle(Color.White, radius = w * 0.055f, center = c)
        drawCircle(Color(0xFFFF6B6B), radius = w * 0.03f, center = c)
    }
}
