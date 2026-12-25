package vicent.bellver.fdam1race.game

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** Constants de configuració del joc (totes les mides en unitats de món). */
object GameConfig {
    // Carretera i carrils
    const val ROAD_WIDTH = 300f
    const val LANE_COUNT = 3
    const val LANE_WIDTH = ROAD_WIDTH / LANE_COUNT
    const val SCENERY_PERIOD = 1000f
    const val DRIVE_LEFT = 14f
    const val DRIVE_RIGHT = 286f

    // Cotxe del jugador
    const val PLAYER_HALF_WIDTH = 27f
    const val PLAYER_HALF_LENGTH = 50f
    const val PLAYER_HIT_HALF_WIDTH = 20f
    const val PLAYER_HIT_HALF_LENGTH = 40f
    const val PLAYER_BOTTOM_OFFSET = 132f
    const val MAX_TILT_DEGREES = 9f

    // Velocitat
    const val BASE_SPEED = 280f
    const val MAX_SPEED = 760f
    const val SPEED_RAMP = 7f
    const val BASE_SPEED_KMH = 80

    // Combustible
    const val FUEL_CAPACITY = 100f
    const val FUEL_PICKUP_BONUS = 24f
    const val FUEL_PICKUP_SCORE = 50
    const val FUEL_DRAIN_BASE = 4.0f
    const val FUEL_DRAIN_RANGE = 1.6f
    const val LOW_FUEL_THRESHOLD = 25f
    const val FUEL_HALF_WIDTH = 24f
    const val FUEL_HALF_HEIGHT = 28f
    const val FUEL_REL_SPEED_FACTOR = 0.35f
    const val MAX_FUEL_ON_SCREEN = 2

    // Puntuació
    const val SCORE_PER_SPEED_SECOND = 0.05f

    // Generació d'obstacles
    const val ENEMY_LANE_CLEAR_Y = 320f
    const val FUEL_SPAWN_LANE_CLEAR_Y = 230f
    const val ENEMY_COLOR_COUNT = 7

    // Animació i control
    const val MENU_SCROLL_SPEED = 150f
    const val MAX_FRAME_DT = 0.05f
}

/**
 * Motor del joc, independent d'Android i de Compose.
 *
 * Totes les coordenades estan en "unitats de món":
 *  - X: 0..300 (amplada de la carretera, 3 carrils de 100 unitats).
 *  - Y: 0 (vora superior) .. worldHeight (vora inferior de la pantalla).
 *
 * El jugador sempre va cap amunt (la carretera i el decorat "baixen" cap al jugador),
 * els cotxes del trànsit es desplacen més a poc a poc i per tant s'apropen des de dalt,
 * i les garrafes de combustible cauen encara més lentament.
 */
class GameEngine(
    private val random: Random = Random.Default,
    initialWorldHeight: Float = 720f,
) {
    var status: GameStatus = GameStatus.MENU
        private set
    var gameOverReason: GameOverReason? = null
        private set
    var worldHeight: Float = initialWorldHeight
        private set

    // --- Jugador ---
    var playerX: Float = GameConfig.ROAD_WIDTH / 2f
        private set
    var playerY: Float = worldHeight - GameConfig.PLAYER_BOTTOM_OFFSET
        private set
    var playerTilt: Float = 0f
        private set
    private var prevPlayerX: Float = playerX

    // --- Estat de la partida ---
    var fuel: Float = GameConfig.FUEL_CAPACITY
        private set
    var score: Float = 0f
        private set
    var runTime: Float = 0f
        private set
    var roadSpeed: Float = GameConfig.BASE_SPEED
        private set

    /** Desplaçament acumulat del decorat i de les marques de la carretera. */
    var scroll: Float = 0f
        private set

    /** Temps global d'animació (polsacions, oscil·lacions...). */
    var time: Float = 0f
        private set

    /** Flash verd quan es recull combustible (1 = acaba de recollir, 0 = res). */
    var fuelFlash: Float = 0f
        private set

    /** Intensitat del tremolor de pantalla en xocar (1 = màxim, 0 = res). */
    var shake: Float = 0f
        private set

    var gameOverTime: Float = 0f
        private set
    var crashX: Float = 0f
        private set
    var crashY: Float = 0f
        private set

    private val _enemies = mutableListOf<EnemyCar>()
    val enemies: List<EnemyCar> get() = _enemies

    private val _fuels = mutableListOf<FuelCan>()
    val fuels: List<FuelCan> get() = _fuels

    private val _particles = mutableListOf<Particle>()
    val particles: List<Particle> get() = _particles

    /** Temporitzadors de generació (internal per poder-los controlar als tests). */
    internal var enemySpawnTimer: Float = 0f
    internal var fuelSpawnTimer: Float = 0f

    private var nextId: Long = 1L
    private var lastEnemyColor: Int = -1
    private var outOfFuelSmokeTimer: Float = 0f

    /** Callback que s'executa una sola vegada quan s'acaba la partida. */
    var onGameOver: ((score: Int, reason: GameOverReason) -> Unit)? = null

    val scoreInt: Int get() = score.toInt()
    val fuelInt: Int get() = fuel.roundToInt().coerceIn(0, GameConfig.FUEL_CAPACITY.toInt())
    val fuelRatio: Float get() = (fuel / GameConfig.FUEL_CAPACITY).coerceIn(0f, 1f)
    val isLowFuel: Boolean get() = fuel <= GameConfig.LOW_FUEL_THRESHOLD
    val speedKmh: Int
        get() = (roadSpeed / GameConfig.BASE_SPEED * GameConfig.BASE_SPEED_KMH).roundToInt()
    val speedProgress: Float
        get() = ((roadSpeed - GameConfig.BASE_SPEED) / (GameConfig.MAX_SPEED - GameConfig.BASE_SPEED))
            .coerceIn(0f, 1f)

    private val minPlayerX: Float
        get() = GameConfig.DRIVE_LEFT + GameConfig.PLAYER_HALF_WIDTH
    private val maxPlayerX: Float
        get() = GameConfig.DRIVE_RIGHT - GameConfig.PLAYER_HALF_WIDTH

    /** La interfície ens comunica l'alçada visible de la pantalla (en unitats de món). */
    fun setWorldHeight(height: Float) {
        if (height <= 0f) return
        worldHeight = height
        playerY = height - GameConfig.PLAYER_BOTTOM_OFFSET
    }

    /** Mou el cotxe del jugador horitzontalment (delta en unitats de món). */
    fun movePlayerBy(dx: Float) {
        if (status != GameStatus.RUNNING) return
        playerX = (playerX + dx).coerceIn(minPlayerX, maxPlayerX)
    }

    fun startGame() {
        _enemies.clear()
        _fuels.clear()
        _particles.clear()
        status = GameStatus.RUNNING
        gameOverReason = null
        fuel = GameConfig.FUEL_CAPACITY
        score = 0f
        runTime = 0f
        roadSpeed = GameConfig.BASE_SPEED
        fuelFlash = 0f
        shake = 0f
        gameOverTime = 0f
        outOfFuelSmokeTimer = 0f
        enemySpawnTimer = 0.9f
        fuelSpawnTimer = 0.6f
        playerX = GameConfig.ROAD_WIDTH / 2f
        prevPlayerX = playerX
        playerTilt = 0f
        playerY = worldHeight - GameConfig.PLAYER_BOTTOM_OFFSET
    }

    fun pause() {
        if (status == GameStatus.RUNNING) status = GameStatus.PAUSED
    }

    fun resume() {
        if (status == GameStatus.PAUSED) status = GameStatus.RUNNING
    }

    fun goToMenu() {
        status = GameStatus.MENU
        gameOverReason = null
        _enemies.clear()
        _fuels.clear()
        _particles.clear()
        shake = 0f
        fuelFlash = 0f
        roadSpeed = GameConfig.BASE_SPEED
    }

    /** Bucle principal: s'ha de cridar una vegada per fotograma. */
    fun update(dtRaw: Float) {
        val dt = dtRaw.coerceIn(0f, GameConfig.MAX_FRAME_DT)
        if (dt <= 0f) return
        time += dt
        when (status) {
            GameStatus.MENU -> {
                scroll = (scroll + GameConfig.MENU_SCROLL_SPEED * dt) % GameConfig.SCENERY_PERIOD
                updateParticles(dt)
            }
            GameStatus.RUNNING -> updateRunning(dt)
            GameStatus.GAME_OVER -> updateGameOver(dt)
            GameStatus.PAUSED -> Unit
        }
    }

    private fun updateRunning(dt: Float) {
        runTime += dt
        val speed = min(GameConfig.MAX_SPEED, GameConfig.BASE_SPEED + runTime * GameConfig.SPEED_RAMP)
        roadSpeed = speed
        scroll = (scroll + speed * dt) % GameConfig.SCENERY_PERIOD

        // El cotxe del jugador sempre va lligat a la part inferior de la pantalla.
        playerY = worldHeight - GameConfig.PLAYER_BOTTOM_OFFSET
        playerX = playerX.coerceIn(minPlayerX, maxPlayerX)

        // Inclinació del cotxe segons la velocitat lateral.
        val vx = (playerX - prevPlayerX) / dt
        prevPlayerX = playerX
        val targetTilt = (vx / 900f).coerceIn(-1f, 1f) * GameConfig.MAX_TILT_DEGREES
        playerTilt += (targetTilt - playerTilt) * (1f - exp(-10f * dt))

        // Moure el trànsit (baixa cap al jugador).
        for (e in _enemies) e.y += speed * e.relSpeedFactor * dt
        _enemies.removeAll { it.y - it.type.length / 2f > worldHeight + 80f }

        // Moure les garrafes de combustible (cauen més a poc a poc).
        for (f in _fuels) f.y += speed * GameConfig.FUEL_REL_SPEED_FACTOR * dt

        updateParticles(dt)
        if (fuelFlash > 0f) fuelFlash = max(0f, fuelFlash - dt * 2.4f)

        // Col·lisions amb cotxes.
        for (e in _enemies) {
            if (overlaps(
                    playerX, playerY,
                    GameConfig.PLAYER_HIT_HALF_WIDTH, GameConfig.PLAYER_HIT_HALF_LENGTH,
                    e.x, e.y,
                    e.type.hitWidth / 2f, e.type.hitLength / 2f,
                )
            ) {
                triggerCrash(e)
                return
            }
        }

        // Recollida de combustible.
        val pickupHalfW = GameConfig.PLAYER_HIT_HALF_WIDTH + 10f
        val pickupHalfH = GameConfig.PLAYER_HIT_HALF_LENGTH + 10f
        val fuelIterator = _fuels.iterator()
        while (fuelIterator.hasNext()) {
            val can = fuelIterator.next()
            if (overlaps(
                    playerX, playerY, pickupHalfW, pickupHalfH,
                    can.x, can.y, GameConfig.FUEL_HALF_WIDTH, GameConfig.FUEL_HALF_HEIGHT,
                )
            ) {
                fuelIterator.remove()
                fuel = min(GameConfig.FUEL_CAPACITY, fuel + GameConfig.FUEL_PICKUP_BONUS)
                score += GameConfig.FUEL_PICKUP_SCORE
                fuelFlash = 1f
                spawnPickupParticles(can.x, can.y)
            }
        }
        _fuels.removeAll { it.y - GameConfig.FUEL_HALF_HEIGHT > worldHeight + 40f }

        // Consum de combustible (una mica més ràpid a mesura que augmenta la velocitat).
        val drain = GameConfig.FUEL_DRAIN_BASE + GameConfig.FUEL_DRAIN_RANGE * speedProgress
        fuel -= drain * dt
        if (fuel <= 0f) {
            fuel = 0f
            triggerOutOfFuel()
            return
        }

        // Punts per distància recorreguda.
        score += speed * dt * GameConfig.SCORE_PER_SPEED_SECOND

        // Generació de cotxes.
        enemySpawnTimer -= dt
        if (enemySpawnTimer <= 0f) {
            enemySpawnTimer = if (trySpawnEnemyWave()) nextEnemyInterval() else 0.12f
        }

        // Generació de garrafes.
        fuelSpawnTimer -= dt
        if (fuelSpawnTimer <= 0f) {
            fuelSpawnTimer = if (trySpawnFuel()) nextFuelInterval() else 0.25f
        }
    }

    private fun updateGameOver(dt: Float) {
        gameOverTime += dt
        updateParticles(dt)
        if (gameOverReason == GameOverReason.CRASH) {
            val remaining = (1f - gameOverTime / 0.6f).coerceAtLeast(0f)
            shake = remaining * remaining
        } else {
            shake = 0f
            // Fum del motor quan el cotxe es queda sense combustible.
            if (gameOverTime < 2.4f) {
                outOfFuelSmokeTimer -= dt
                if (outOfFuelSmokeTimer <= 0f) {
                    outOfFuelSmokeTimer = 0.07f
                    val side = if (random.nextBoolean()) 1f else -1f
                    val life = randomRange(0.5f, 0.95f)
                    _particles += Particle(
                        x = playerX + side * randomRange(8f, 22f),
                        y = playerY - randomRange(18f, 34f),
                        vx = side * randomRange(6f, 28f),
                        vy = randomRange(-70f, -25f),
                        life = life,
                        maxLife = life,
                        radius = randomRange(4f, 8f),
                        colorArgb = SMOKE_COLORS[random.nextInt(SMOKE_COLORS.size)],
                    )
                }
            }
        }
    }

    private fun triggerCrash(enemy: EnemyCar) {
        status = GameStatus.GAME_OVER
        gameOverReason = GameOverReason.CRASH
        gameOverTime = 0f
        shake = 1f
        crashX = (playerX + enemy.x) / 2f
        crashY = (playerY + enemy.y) / 2f
        spawnCrashParticles(crashX, crashY)
        onGameOver?.invoke(scoreInt, GameOverReason.CRASH)
    }

    private fun triggerOutOfFuel() {
        status = GameStatus.GAME_OVER
        gameOverReason = GameOverReason.OUT_OF_FUEL
        gameOverTime = 0f
        shake = 0f
        crashX = playerX
        crashY = playerY
        outOfFuelSmokeTimer = 0f
        onGameOver?.invoke(scoreInt, GameOverReason.OUT_OF_FUEL)
    }

    private fun updateParticles(dt: Float) {
        val damping = exp(-2.6f * dt)
        val iterator = _particles.iterator()
        while (iterator.hasNext()) {
            val p = iterator.next()
            p.life -= dt
            if (p.life <= 0f) {
                iterator.remove()
                continue
            }
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.vx *= damping
            p.vy *= damping
            p.radius = max(0.5f, p.radius * (1f - 0.8f * dt))
        }
    }

    // ---------------------------------------------------------------------
    // Generació de trànsit i combustible
    // ---------------------------------------------------------------------

    private fun nextEnemyInterval(): Float {
        val base = lerp(1.35f, 0.72f, speedProgress)
        return base * randomRange(0.85f, 1.15f)
    }

    private fun nextFuelInterval(): Float {
        val base = lerp(1.9f, 1.4f, speedProgress)
        return base * randomRange(0.85f, 1.15f)
    }

    /**
     * Intenta generar una nova tongada de cotxes. Sempre deixa com a mínim un carril lliure
     * a la zona alta de la carretera i evita col·locar cotxes a sobre d'una garrafa.
     */
    internal fun trySpawnEnemyWave(): Boolean {
        val freeLanes = (0 until GameConfig.LANE_COUNT).filter { isLaneFreeForEnemy(it) }
        if (freeLanes.isEmpty()) return false
        val shuffled = freeLanes.shuffled(random)
        val doubleChance = 0.08f + 0.32f * speedProgress
        val count = if (shuffled.size >= 2 && random.nextFloat() < doubleChance) 2 else 1
        for (i in 0 until count) spawnEnemy(shuffled[i])
        return true
    }

    private fun isLaneFreeForEnemy(lane: Int): Boolean {
        val cx = laneCenter(lane)
        if (_enemies.any { it.lane == lane && it.y < GameConfig.ENEMY_LANE_CLEAR_Y }) return false
        if (_fuels.any { abs(it.x - cx) < 32f && it.y < 260f }) return false
        return true
    }

    private fun spawnEnemy(lane: Int) {
        val roll = random.nextFloat()
        val type = when {
            roll < 0.18f -> CarType.VAN
            roll < 0.52f -> CarType.COMPACT
            else -> CarType.SEDAN
        }
        val relSpeed = if (type == CarType.VAN) randomRange(0.44f, 0.52f) else randomRange(0.36f, 0.48f)
        var color = random.nextInt(GameConfig.ENEMY_COLOR_COUNT)
        if (color == lastEnemyColor) {
            color = (color + 1 + random.nextInt(GameConfig.ENEMY_COLOR_COUNT - 1)) % GameConfig.ENEMY_COLOR_COUNT
        }
        lastEnemyColor = color
        addEnemy(lane, -type.length / 2f, type, relSpeed, color)
    }

    /** Afegeix un cotxe manualment (també serveix per als tests). */
    internal fun addEnemy(
        lane: Int,
        y: Float,
        type: CarType = CarType.SEDAN,
        relSpeedFactor: Float = 0.42f,
        colorIndex: Int = 0,
    ): EnemyCar {
        val safeLane = lane.coerceIn(0, GameConfig.LANE_COUNT - 1)
        val enemy = EnemyCar(
            id = nextId++,
            lane = safeLane,
            x = laneCenter(safeLane),
            y = y,
            relSpeedFactor = relSpeedFactor,
            colorIndex = colorIndex,
            type = type,
        )
        _enemies.add(enemy)
        return enemy
    }

    /** Intenta generar una garrafa de combustible en un carril lliure prop de la vora superior. */
    internal fun trySpawnFuel(): Boolean {
        if (_fuels.size >= GameConfig.MAX_FUEL_ON_SCREEN) return false
        val freeLanes = (0 until GameConfig.LANE_COUNT).filter { lane ->
            val cx = laneCenter(lane)
            _enemies.none { abs(it.x - cx) < 34f && it.y < GameConfig.FUEL_SPAWN_LANE_CLEAR_Y } &&
                _fuels.none { abs(it.x - cx) < 34f && it.y < GameConfig.FUEL_SPAWN_LANE_CLEAR_Y }
        }
        if (freeLanes.isEmpty()) return false
        addFuel(freeLanes[random.nextInt(freeLanes.size)], -GameConfig.FUEL_HALF_HEIGHT)
        return true
    }

    /** Afegeix una garrafa manualment (també serveix per als tests). */
    internal fun addFuel(lane: Int, y: Float): FuelCan {
        val safeLane = lane.coerceIn(0, GameConfig.LANE_COUNT - 1)
        val can = FuelCan(
            id = nextId++,
            x = laneCenter(safeLane),
            y = y,
            phase = random.nextFloat() * TWO_PI,
        )
        _fuels.add(can)
        return can
    }

    // ---------------------------------------------------------------------
    // Efectes (partícules)
    // ---------------------------------------------------------------------

    private fun spawnPickupParticles(x: Float, y: Float) {
        repeat(12) {
            val angle = random.nextFloat() * TWO_PI
            val speed = randomRange(50f, 190f)
            val life = randomRange(0.35f, 0.65f)
            _particles += Particle(
                x = x,
                y = y,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed - 25f,
                life = life,
                maxLife = life,
                radius = randomRange(2.2f, 4.8f),
                colorArgb = PICKUP_COLORS[random.nextInt(PICKUP_COLORS.size)],
            )
        }
    }

    private fun spawnCrashParticles(x: Float, y: Float) {
        repeat(32) {
            val angle = random.nextFloat() * TWO_PI
            val speed = randomRange(80f, 460f)
            val life = randomRange(0.35f, 0.95f)
            _particles += Particle(
                x = x,
                y = y,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed,
                life = life,
                maxLife = life,
                radius = randomRange(3f, 7.5f),
                colorArgb = FIRE_COLORS[random.nextInt(FIRE_COLORS.size)],
            )
        }
        repeat(14) {
            val angle = random.nextFloat() * TWO_PI
            val speed = randomRange(25f, 170f)
            val life = randomRange(0.6f, 1.35f)
            _particles += Particle(
                x = x,
                y = y,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed - 20f,
                life = life,
                maxLife = life,
                radius = randomRange(5f, 10f),
                colorArgb = SMOKE_COLORS[random.nextInt(SMOKE_COLORS.size)],
            )
        }
    }

    // ---------------------------------------------------------------------
    // Utilitats
    // ---------------------------------------------------------------------

    private fun overlaps(
        ax: Float, ay: Float, ahw: Float, ahh: Float,
        bx: Float, by: Float, bhw: Float, bhh: Float,
    ): Boolean = abs(ax - bx) < ahw + bhw && abs(ay - by) < ahh + bhh

    private fun laneCenter(lane: Int): Float = GameConfig.LANE_WIDTH * (lane + 0.5f)

    private fun randomRange(from: Float, to: Float): Float = from + random.nextFloat() * (to - from)

    private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t

    companion object {
        private val TWO_PI = (2.0 * PI).toFloat()
        private val PICKUP_COLORS = intArrayOf(
            0xFFFFE066.toInt(), 0xFFFFF3BF.toInt(), 0xFFFFC233.toInt(), 0xFFFFFFFF.toInt(),
        )
        private val FIRE_COLORS = intArrayOf(
            0xFFFFE066.toInt(), 0xFFFFB703.toInt(), 0xFFFF7B00.toInt(),
            0xFFFF4D2E.toInt(), 0xFFFF2D2D.toInt(),
        )
        private val SMOKE_COLORS = intArrayOf(
            0xFF4A4A4A.toInt(), 0xFF6B6B6B.toInt(), 0xFF333333.toInt(),
        )
    }
}
