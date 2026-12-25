package vicent.bellver.fdam1race.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vicent.bellver.fdam1race.game.GameEngine
import kotlin.math.sin

/**
 * HUD superposat a la partida: puntuació, nivell de combustible, velocitat i botó de pausa.
 */
@Composable
fun GameHud(engine: GameEngine, frame: Int, onPauseClick: () -> Unit) {
    // 'frame' canvia a cada fotograma i força la recomposició del HUD amb els valors actuals del motor.
    @Suppress("UNUSED_EXPRESSION")
    frame
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                ScorePanel(engine.scoreInt)
                Spacer(Modifier.height(8.dp))
                FuelGauge(
                    ratio = engine.fuelRatio,
                    fuelInt = engine.fuelInt,
                    low = engine.isLowFuel,
                    flash = engine.fuelFlash,
                    time = engine.time,
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                SpeedPanel(engine.speedKmh)
                Spacer(Modifier.height(8.dp))
                PauseButton(onClick = onPauseClick)
            }
        }
    }
}

@Composable
private fun ScorePanel(score: Int) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(PanelDark)
            .border(1.dp, PanelStroke, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = "PUNTS",
            color = GoldLight,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.6.sp,
        )
        Text(
            text = score.toString(),
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            lineHeight = 28.sp,
            style = TextStyle(shadow = Shadow(Color(0x99000000), Offset(0f, 2f), 4f)),
        )
    }
}

@Composable
private fun SpeedPanel(kmh: Int) {
    val hot = kmh >= 150
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(PanelDark)
            .border(1.dp, PanelStroke, RoundedCornerShape(16.dp))
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "VELOCITAT",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = kmh.toString(),
                    color = if (hot) Color(0xFFFF922B) else Color(0xFF74C0FC),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 24.sp,
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = "km/h",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun FuelGauge(ratio: Float, fuelInt: Int, low: Boolean, flash: Float, time: Float) {
    val barColors = when {
        ratio > 0.5f -> listOf(MintGreen, Color(0xFF37B24D))
        ratio > 0.25f -> listOf(GoldLight, Color(0xFFF59F00))
        else -> listOf(Color(0xFFFF8787), Color(0xFFE03131))
    }
    val percentColor = when {
        ratio > 0.5f -> MintGreen
        ratio > 0.25f -> GoldLight
        else -> SoftRed
    }
    val flashAlpha = flash.coerceIn(0f, 1f)
    // Quan queda poc combustible, el percentatge parpelleja.
    val pulse = if (low) 0.62f + 0.38f * (0.5f + 0.5f * sin(time * 10f)) else 1f
    val shape = RoundedCornerShape(18.dp)
    val borderColor = if (flashAlpha > 0.01f) {
        MintGreen.copy(alpha = 0.35f + 0.6f * flashAlpha)
    } else {
        PanelStroke
    }

    Row(
        modifier = Modifier
            .clip(shape)
            .background(PanelDark)
            .border(1.dp, borderColor, shape)
            .padding(start = 7.dp, end = 12.dp, top = 6.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Gold)
                .border(1.5.dp, Color(0xFFFFE08A), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            FuelDropGlyph(modifier = Modifier.size(16.dp), color = Color(0xFF4A3200))
        }
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.width(156.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "COMBUSTIBLE",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.3.sp,
                )
                Text(
                    text = "$fuelInt%",
                    color = percentColor.copy(alpha = pulse),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                )
            }
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color.White.copy(alpha = 0.14f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(ratio.coerceIn(0f, 1f))
                        .clip(RoundedCornerShape(5.dp))
                        .background(Brush.horizontalGradient(barColors)),
                )
                // Brillantor a la part superior de la barra.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.18f)),
                )
            }
        }
    }
}

@Composable
private fun PauseButton(onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f, label = "pauseScale")
    Box(
        modifier = Modifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(PanelDark)
            .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClickLabel = "Pausa",
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(2) {
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(2.5.dp))
                        .background(Color.White),
                )
            }
        }
    }
}
