package vicent.bellver.fdam1race.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Color de fons general de l'aplicació (mentre es carrega el joc). */
val GameBackground = Color(0xFF14213D)

/** Colors reutilitzats als panells i botons. */
val GoldLight = Color(0xFFFFE066)
val Gold = Color(0xFFFFB703)
val GoldDeep = Color(0xFFF59F00)
val PanelDark = Color(0xB3101726)
val PanelStroke = Color.White.copy(alpha = 0.14f)
val MintGreen = Color(0xFF8CE99A)
val SoftRed = Color(0xFFFF8787)

/** Botó principal (daurat) o secundari (fosc translúcid) amb efecte de premuda. */
@Composable
fun GameButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    fontSize: TextUnit = 18.sp,
    horizontalPadding: Dp = 30.dp,
    verticalPadding: Dp = 15.dp,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.95f else 1f, label = "buttonScale")
    val shape = RoundedCornerShape(20.dp)
    val background = if (primary) {
        Brush.verticalGradient(listOf(GoldLight, Gold, GoldDeep))
    } else {
        Brush.verticalGradient(listOf(Color(0xCC2B3A55), Color(0xCC1B263B)))
    }
    val contentColor = if (primary) Color(0xFF3A2500) else Color.White
    val borderColor = if (primary) Color(0xFFFFF3BF).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.25f)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (primary) 10.dp else 4.dp,
                shape = shape,
                clip = false,
                ambientColor = Color.Black,
                spotColor = Color.Black,
            )
            .clip(shape)
            .background(background)
            .border(1.5.dp, borderColor, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.4.sp,
            textAlign = TextAlign.Center,
            style = TextStyle(
                shadow = if (primary) {
                    Shadow(Color(0x40FFFFFF), Offset(0f, 1f), 1f)
                } else {
                    Shadow(Color(0x99000000), Offset(0f, 2f), 4f)
                },
            ),
        )
    }
}

/** Targeta fosca amb cantonades arrodonides per als panells de menú, pausa i game over. */
@Composable
fun OverlayCard(
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(28.dp)
    Column(
        modifier = modifier
            .widthIn(max = 380.dp)
            .fillMaxWidth()
            .shadow(18.dp, shape, clip = false, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xF41C2942), Color(0xF4121B2E))))
            .border(1.5.dp, Color.White.copy(alpha = 0.14f), shape)
            .padding(horizontal = 22.dp, vertical = 22.dp),
        horizontalAlignment = horizontalAlignment,
        content = content,
    )
}

/** Petita animació d'aparició (fosa + zoom) per als diàlegs. */
@Composable
fun PopIn(content: @Composable () -> Unit) {
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val alpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(220),
        label = "popInAlpha",
    )
    val scale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.86f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
        label = "popInScale",
    )
    Box(
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha
            scaleX = scale
            scaleY = scale
        },
    ) {
        content()
    }
}

/** Icona d'una gota (combustible). */
@Composable
fun FuelDropGlyph(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.04f)
            cubicTo(w * 0.58f, h * 0.22f, w * 0.86f, h * 0.44f, w * 0.86f, h * 0.64f)
            cubicTo(w * 0.86f, h * 0.84f, w * 0.70f, h * 0.96f, w * 0.5f, h * 0.96f)
            cubicTo(w * 0.30f, h * 0.96f, w * 0.14f, h * 0.84f, w * 0.14f, h * 0.64f)
            cubicTo(w * 0.14f, h * 0.44f, w * 0.42f, h * 0.22f, w * 0.5f, h * 0.04f)
            close()
        }
        drawPath(path, color)
        drawCircle(
            color = Color.White.copy(alpha = 0.45f),
            radius = w * 0.075f,
            center = Offset(w * 0.38f, h * 0.64f),
        )
    }
}
