package vicent.bellver.fdam1race.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

class GameEngineTest {

    private fun runningEngine(seed: Int = 42): GameEngine {
        val engine = GameEngine(Random(seed), 720f)
        engine.startGame()
        // Desactivem la generació automàtica per controlar cada escenari.
        engine.enemySpawnTimer = 9_999f
        engine.fuelSpawnTimer = 9_999f
        return engine
    }

    private fun GameEngine.run(seconds: Float, step: Float = 0.05f) {
        var remaining = seconds
        while (remaining > 0f) {
            val dt = minOf(step, remaining)
            update(dt)
            remaining -= dt
        }
    }

    @Test
    fun startGame_initialState() {
        val engine = runningEngine()
        assertEquals(GameStatus.RUNNING, engine.status)
        assertEquals(GameConfig.FUEL_CAPACITY, engine.fuel, 0.001f)
        assertEquals(0, engine.scoreInt)
        assertEquals(150f, engine.playerX, 0.001f)
        assertEquals(720f - GameConfig.PLAYER_BOTTOM_OFFSET, engine.playerY, 0.001f)
        assertEquals(GameConfig.BASE_SPEED, engine.roadSpeed, 0.001f)
        assertEquals(GameConfig.BASE_SPEED_KMH, engine.speedKmh)
        assertTrue(engine.enemies.isEmpty())
        assertTrue(engine.fuels.isEmpty())
    }

    @Test
    fun speed_increasesGraduallyUpToMax() {
        val engine = runningEngine()
        engine.run(10f)
        assertEquals(GameConfig.BASE_SPEED + 10f * GameConfig.SPEED_RAMP, engine.roadSpeed, 0.01f)
        assertTrue(engine.speedKmh > GameConfig.BASE_SPEED_KMH)

        // Continuem jugant molt de temps, recarregant combustible per no morir.
        repeat(4000) {
            if (engine.status == GameStatus.RUNNING) {
                engine.addFuel(1, engine.playerY - 5f)
                engine.update(0.05f)
            }
        }
        assertEquals(GameStatus.RUNNING, engine.status)
        assertEquals(GameConfig.MAX_SPEED, engine.roadSpeed, 0.001f)
        assertEquals(217, engine.speedKmh)
    }

    @Test
    fun fuelDrainsAndGameOverWhenEmpty() {
        val engine = runningEngine()
        val events = mutableListOf<Pair<Int, GameOverReason>>()
        engine.onGameOver = { score, reason -> events.add(score to reason) }

        engine.run(12f)
        assertEquals(GameStatus.RUNNING, engine.status)
        assertTrue(engine.fuel < GameConfig.FUEL_CAPACITY)
        assertTrue(engine.fuel > 0f)

        engine.run(18f)
        assertEquals(GameStatus.GAME_OVER, engine.status)
        assertEquals(GameOverReason.OUT_OF_FUEL, engine.gameOverReason)
        assertEquals(0f, engine.fuel, 0.001f)
        assertTrue(engine.isLowFuel)

        engine.run(2f)
        assertEquals(1, events.size)
        assertEquals(GameOverReason.OUT_OF_FUEL, events.first().second)
        assertTrue(events.first().first > 0)
    }

    @Test
    fun crashWithEnemy_endsGameImmediately() {
        val engine = runningEngine()
        val events = mutableListOf<GameOverReason>()
        engine.onGameOver = { _, reason -> events.add(reason) }

        engine.addEnemy(lane = 1, y = engine.playerY - 130f, relSpeedFactor = 0.45f)

        var steps = 0
        while (engine.status == GameStatus.RUNNING && steps < 100) {
            engine.update(0.05f)
            steps++
        }

        assertEquals(GameStatus.GAME_OVER, engine.status)
        assertEquals(GameOverReason.CRASH, engine.gameOverReason)
        assertEquals(listOf(GameOverReason.CRASH), events)
        assertTrue(engine.shake > 0f)
        assertTrue(engine.particles.isNotEmpty())
        assertTrue(engine.crashY > 0f)

        // El callback només s'ha de disparar una vegada.
        engine.run(1f)
        assertEquals(1, events.size)
    }

    @Test
    fun enemyInAnotherLane_doesNotCrash() {
        val engine = runningEngine()
        // El jugador és al carril central (x = 150); posem el cotxe al carril esquerre (x = 50).
        engine.addEnemy(lane = 0, y = engine.playerY - 120f, relSpeedFactor = 0.45f)
        engine.run(0.8f)
        assertEquals(GameStatus.RUNNING, engine.status)
    }

    @Test
    fun playerCanDodgeByMovingHorizontally() {
        val engine = runningEngine()
        engine.addEnemy(lane = 1, y = engine.playerY - 170f, relSpeedFactor = 0.45f)
        // Ens movem cap al carril dret abans que ens arribi el cotxe.
        engine.movePlayerBy(100f)
        assertEquals(250f, engine.playerX, 0.001f)
        engine.run(2f)
        assertEquals(GameStatus.RUNNING, engine.status)
    }

    @Test
    fun collectingFuel_rechargesTankAddsScoreAndSparks() {
        val engine = runningEngine()
        engine.run(5f)
        val fuelBefore = engine.fuel
        val scoreBefore = engine.score
        engine.addFuel(lane = 1, y = engine.playerY - 5f)

        engine.update(0.05f)

        assertTrue(engine.fuels.isEmpty())
        assertTrue(engine.fuel > fuelBefore + 20f)
        assertTrue(engine.fuel <= GameConfig.FUEL_CAPACITY)
        assertTrue(engine.score >= scoreBefore + GameConfig.FUEL_PICKUP_SCORE)
        assertTrue(engine.fuelFlash > 0.8f)
        assertTrue(engine.particles.isNotEmpty())
    }

    @Test
    fun fuelNeverExceedsCapacity() {
        val engine = runningEngine()
        engine.run(1f)
        engine.addFuel(lane = 1, y = engine.playerY - 5f)
        engine.update(0.05f)
        assertTrue(engine.fuel <= GameConfig.FUEL_CAPACITY)
        assertTrue(engine.fuel > GameConfig.FUEL_CAPACITY - 1f)
    }

    @Test
    fun fuelFallsSlowerThanEnemies() {
        val engine = runningEngine()
        val can = engine.addFuel(lane = 0, y = 50f)
        val enemy = engine.addEnemy(lane = 2, y = 50f, relSpeedFactor = 0.45f)

        engine.update(0.05f)

        val fuelFall = can.y - 50f
        val enemyFall = enemy.y - 50f
        assertTrue(fuelFall > 0f)
        assertTrue("La garrafa ha de caure més a poc a poc", enemyFall > fuelFall)
    }

    @Test
    fun dragMovesPlayerAndClampsToRoad() {
        val engine = runningEngine()
        engine.movePlayerBy(40f)
        assertEquals(190f, engine.playerX, 0.001f)
        engine.movePlayerBy(500f)
        assertEquals(GameConfig.DRIVE_RIGHT - GameConfig.PLAYER_HALF_WIDTH, engine.playerX, 0.001f)
        engine.movePlayerBy(-2000f)
        assertEquals(GameConfig.DRIVE_LEFT + GameConfig.PLAYER_HALF_WIDTH, engine.playerX, 0.001f)

        // Pausat no s'ha de poder moure.
        engine.pause()
        val x = engine.playerX
        engine.movePlayerBy(30f)
        assertEquals(x, engine.playerX, 0.001f)
    }

    @Test
    fun playerTiltsWhenMovingSideways() {
        val engine = runningEngine()
        engine.update(0.016f)
        assertEquals(0f, engine.playerTilt, 0.001f)
        engine.movePlayerBy(-60f)
        engine.update(0.016f)
        assertTrue(engine.playerTilt < 0f)
    }

    @Test
    fun pauseFreezesGameAndResumeContinues() {
        val engine = runningEngine()
        engine.run(1f)
        engine.pause()
        assertEquals(GameStatus.PAUSED, engine.status)

        val fuelBefore = engine.fuel
        val scoreBefore = engine.score
        val scrollBefore = engine.scroll
        engine.run(2f)
        assertEquals(fuelBefore, engine.fuel, 0.001f)
        assertEquals(scoreBefore, engine.score, 0.001f)
        assertEquals(scrollBefore, engine.scroll, 0.001f)

        engine.resume()
        engine.run(1f)
        assertEquals(GameStatus.RUNNING, engine.status)
        assertTrue(engine.fuel < fuelBefore)
        assertTrue(engine.score > scoreBefore)
    }

    @Test
    fun setWorldHeight_keepsPlayerAnchoredAtBottom() {
        val engine = runningEngine()
        engine.setWorldHeight(900f)
        assertEquals(900f - GameConfig.PLAYER_BOTTOM_OFFSET, engine.playerY, 0.001f)
        engine.update(0.05f)
        assertEquals(900f - GameConfig.PLAYER_BOTTOM_OFFSET, engine.playerY, 0.001f)
    }

    @Test
    fun menuScrollsScenery_andStartResetsRun() {
        val engine = GameEngine(Random(7), 720f)
        assertEquals(GameStatus.MENU, engine.status)
        engine.update(0.05f)
        assertTrue(engine.scroll > 0f)

        engine.startGame()
        engine.run(1f)
        assertTrue(engine.score > 0f)

        engine.goToMenu()
        assertEquals(GameStatus.MENU, engine.status)
        assertTrue(engine.enemies.isEmpty())
        assertTrue(engine.fuels.isEmpty())

        engine.startGame()
        assertEquals(0, engine.scoreInt)
        assertEquals(GameConfig.FUEL_CAPACITY, engine.fuel, 0.001f)
        assertEquals(GameStatus.RUNNING, engine.status)
    }

    @Test
    fun enemyWaves_neverBlockALaneTwiceNearTheTop() {
        val engine = runningEngine()
        engine.addEnemy(lane = 0, y = 100f)

        val first = engine.trySpawnEnemyWave()
        val second = engine.trySpawnEnemyWave()
        val third = engine.trySpawnEnemyWave()

        assertTrue(first)
        assertTrue(second)
        assertFalse(third)
        assertEquals(3, engine.enemies.size)
        assertEquals(1, engine.enemies.count { it.lane == 0 })
        for (enemy in engine.enemies.drop(1)) {
            assertTrue("Els cotxes nous han de néixer per sobre de la pantalla", enemy.y < 0f)
        }
    }

    @Test
    fun fuelSpawns_onlyUpToTwoAtOnceAndAvoidsLanesWithCarsNearTop() {
        val engine = runningEngine()
        repeat(10) { engine.trySpawnFuel() }
        assertEquals(GameConfig.MAX_FUEL_ON_SCREEN, engine.fuels.size)
        for (can in engine.fuels) assertTrue(can.y < 0f)

        val blocked = runningEngine()
        blocked.addEnemy(lane = 1, y = -50f)
        repeat(10) { blocked.trySpawnFuel() }
        assertEquals(2, blocked.fuels.size)
        assertTrue(blocked.fuels.none { abs(it.x - 150f) < 1f })
    }

    @Test
    fun automaticSpawning_producesCarsAndFuel() {
        val engine = GameEngine(Random(3), 720f)
        engine.startGame()
        engine.run(1.3f)
        assertEquals(GameStatus.RUNNING, engine.status)
        assertTrue(engine.enemies.isNotEmpty())
        assertTrue(engine.fuels.isNotEmpty())
        assertEquals(GameStatus.RUNNING, engine.status)
    }
}
