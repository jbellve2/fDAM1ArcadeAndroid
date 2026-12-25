package vicent.bellver.fdam1race.game

/** Estat general de la partida. */
enum class GameStatus { MENU, RUNNING, PAUSED, GAME_OVER }

/** Motiu pel qual s'ha acabat la partida. */
enum class GameOverReason { CRASH, OUT_OF_FUEL }

/**
 * Tipus de vehicle del trànsit.
 * Les mides estan en unitats de món: l'amplada de la carretera fa 300 unitats.
 */
enum class CarType(
    val width: Float,
    val length: Float,
    val hitWidth: Float,
    val hitLength: Float,
) {
    SEDAN(54f, 100f, 40f, 80f),
    COMPACT(52f, 88f, 38f, 70f),
    VAN(58f, 116f, 44f, 94f),
}

/** Cotxe controlat per la màquina que baixa per la carretera. */
data class EnemyCar(
    val id: Long,
    val lane: Int,
    var x: Float,
    var y: Float,
    /** Velocitat relativa respecte del jugador (fracció de la velocitat de la carretera). */
    val relSpeedFactor: Float,
    val colorIndex: Int,
    val type: CarType,
)

/** Garrafa de combustible que cau lentament i que el jugador ha de recollir. */
data class FuelCan(
    val id: Long,
    var x: Float,
    var y: Float,
    /** Desfasament per fer que cada garrafa oscil·li de manera diferent. */
    val phase: Float,
)

/** Partícula decorativa (espurnes en recollir combustible, explosió en xocar...). */
data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    var radius: Float,
    val colorArgb: Int,
)
