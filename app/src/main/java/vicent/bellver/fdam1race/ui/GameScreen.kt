package vicent.bellver.fdam1race.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import vicent.bellver.fdam1race.game.GameEngine
import vicent.bellver.fdam1race.game.GameStatus

private const val PREFS_NAME = "car_runner_prefs"
private const val KEY_BEST_SCORE = "best_score"

/**
 * Pantalla principal del joc.
 *
 * El bucle de joc s'executa amb [withFrameNanos] (sincronitzat amb la pantalla) i cada
 * fotograma incrementa [frameTick] perquè Compose torni a dibuixar el Canvas i el HUD.
 */
@Composable
fun GameScreen() {
    val context = LocalContext.current
    val engine = remember { GameEngine() }
    val scenery = remember { buildScenery() }
    val prefs = remember {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    var bestScore by remember { mutableIntStateOf(prefs.getInt(KEY_BEST_SCORE, 0)) }
    var newRecord by remember { mutableStateOf(false) }
    var frameTick by remember { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Si l'aplicació passa a segon pla, la partida es posa en pausa automàticament.
    DisposableEffect(lifecycleOwner, engine) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                engine.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Guardem el rècord quan s'acaba la partida.
    DisposableEffect(engine) {
        engine.onGameOver = { score, _ ->
            if (score > bestScore) {
                bestScore = score
                newRecord = true
                prefs.edit().putInt(KEY_BEST_SCORE, score).apply()
            } else {
                newRecord = false
            }
        }
        onDispose { engine.onGameOver = null }
    }

    // Bucle de joc a 60 fps (o la freqüència de refresc del dispositiu).
    LaunchedEffect(engine) {
        var lastFrame = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = (now - lastFrame) / 1_000_000_000f
            lastFrame = now
            engine.update(dt)
            frameTick++
        }
    }

    // Botó enrere d'Android: pausa durant la partida i torna al menú des de la pausa o el game over.
    BackHandler(enabled = engine.status != GameStatus.MENU) {
        when (engine.status) {
            GameStatus.RUNNING -> engine.pause()
            GameStatus.PAUSED, GameStatus.GAME_OVER -> engine.goToMenu()
            else -> Unit
        }
    }

    val frame = frameTick

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GameBackground),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { size ->
                    if (size.width > 0 && size.height > 0) {
                        engine.setWorldHeight(
                            worldHeightFor(size.width.toFloat(), size.height.toFloat()),
                        )
                    }
                }
                .pointerInput(engine) {
                    val dragScale = worldScale(size.width.toFloat())
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        if (dragScale > 0f) {
                            engine.movePlayerBy(dragAmount.x / dragScale)
                        }
                    }
                },
        ) {
            // Llegim l'estat 'frameTick' dins del dibuix perquè el Canvas es redibuixi cada fotograma.
            if (frameTick >= 0) {
                drawGame(engine, scenery)
            }
        }

        if (engine.status == GameStatus.RUNNING || engine.status == GameStatus.PAUSED) {
            GameHud(
                engine = engine,
                frame = frame,
                onPauseClick = { engine.pause() },
            )
        }

        when (engine.status) {
            GameStatus.MENU -> MenuOverlay(
                bestScore = bestScore,
                onStart = {
                    newRecord = false
                    engine.startGame()
                },
            )

            GameStatus.PAUSED -> PauseOverlay(
                engine = engine,
                onResume = { engine.resume() },
                onRestart = {
                    newRecord = false
                    engine.startGame()
                },
                onMenu = { engine.goToMenu() },
            )

            GameStatus.GAME_OVER -> GameOverOverlay(
                engine = engine,
                bestScore = bestScore,
                newRecord = newRecord,
                onRetry = {
                    newRecord = false
                    engine.startGame()
                },
                onMenu = { engine.goToMenu() },
            )

            GameStatus.RUNNING -> Unit
        }
    }
}
