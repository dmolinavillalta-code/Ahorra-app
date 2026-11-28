package es.ahorra.core

/** Rarezas de las mascotas. Dependen SOLO de cuánto has ahorrado en total: nunca del azar ni de pagar. */
enum class Rarity { COMMON, RARE, EPIC, LEGENDARY }

/** Elemento de cada especie (como en los juegos de criaturas: fuego, agua, planta…). */
enum class Element { FIRE, WATER, PLANT, EARTH, AIR, ELECTRIC, ICE, LIGHT, SHADOW }

/**
 * Una especie del catálogo. [unlockMajor] es el ahorro total (en unidades enteras de moneda, sin convertir divisas)
 * a partir del cual la especie se desbloquea; cuanto mayor es, más rara es la especie.
 */
data class Species(val id: String, val rarity: Rarity, val element: Element, val unlockMajor: Long)

/**
 * Mascotas coleccionables: 45 especies, cada una con su propia línea evolutiva de 3 fases (cría, joven, adulta).
 *
 *  - La ESPECIE y su RAREZA dependen solo del ahorro total acumulado: al superar la cantidad de una especie, se
 *    desbloquea en tu colección. Un huevo nuevo eclosiona en la especie más rara desbloqueada que ningún otro
 *    objetivo tenga ya de compañera. No hay azar.
 *  - Cada compañera evoluciona dentro de SU propia línea según el avance de su objetivo (0 %, 1/3, 2/3);
 *    una especie nunca se convierte en otra.
 */
object Pets {
    const val STAGES = 3

    private fun s(id: String, rarity: Rarity, element: Element, unlockMajor: Long) = Species(id, rarity, element, unlockMajor)

    val all: List<Species> = listOf(
        s("brotin", Rarity.COMMON, Element.PLANT, 0L),
        s("gotin", Rarity.COMMON, Element.WATER, 15L),
        s("chispin", Rarity.COMMON, Element.FIRE, 40L),
        s("guijo", Rarity.COMMON, Element.EARTH, 80L),
        s("plumin", Rarity.COMMON, Element.AIR, 130L),
        s("chiti", Rarity.COMMON, Element.ELECTRIC, 200L),
        s("copin", Rarity.COMMON, Element.ICE, 300L),
        s("hojin", Rarity.COMMON, Element.PLANT, 420L),
        s("burbi", Rarity.COMMON, Element.WATER, 560L),
        s("ascuo", Rarity.COMMON, Element.FIRE, 720L),
        s("terrin", Rarity.COMMON, Element.EARTH, 900L),
        s("nubi", Rarity.COMMON, Element.AIR, 1100L),
        s("lucin", Rarity.COMMON, Element.LIGHT, 1300L),
        s("umbrin", Rarity.COMMON, Element.SHADOW, 1500L),
        s("zapi", Rarity.COMMON, Element.ELECTRIC, 1800L),
        s("nevin", Rarity.RARE, Element.ICE, 2100L),
        s("espino", Rarity.RARE, Element.PLANT, 2500L),
        s("coralin", Rarity.RARE, Element.WATER, 3000L),
        s("magmin", Rarity.RARE, Element.FIRE, 3600L),
        s("cuarzin", Rarity.RARE, Element.EARTH, 4300L),
        s("cefirin", Rarity.RARE, Element.AIR, 5100L),
        s("ampi", Rarity.RARE, Element.ELECTRIC, 6000L),
        s("solin", Rarity.RARE, Element.LIGHT, 7000L),
        s("noctin", Rarity.RARE, Element.SHADOW, 8200L),
        s("gelin", Rarity.RARE, Element.ICE, 9500L),
        s("rubin", Rarity.RARE, Element.FIRE, 11000L),
        s("perlin", Rarity.RARE, Element.WATER, 12500L),
        s("florin", Rarity.RARE, Element.PLANT, 14000L),
        s("cenizo", Rarity.EPIC, Element.FIRE, 16000L),
        s("nerin", Rarity.EPIC, Element.WATER, 19000L),
        s("golin", Rarity.EPIC, Element.EARTH, 23000L),
        s("tempi", Rarity.EPIC, Element.AIR, 27000L),
        s("truenin", Rarity.EPIC, Element.ELECTRIC, 32000L),
        s("borin", Rarity.EPIC, Element.ICE, 38000L),
        s("sauzin", Rarity.EPIC, Element.PLANT, 45000L),
        s("astrin", Rarity.EPIC, Element.LIGHT, 53000L),
        s("eclipsin", Rarity.EPIC, Element.SHADOW, 62000L),
        s("ignin", Rarity.EPIC, Element.FIRE, 72000L),
        s("albor", Rarity.LEGENDARY, Element.LIGHT, 85000L),
        s("vacuin", Rarity.LEGENDARY, Element.SHADOW, 100000L),
        s("ignix", Rarity.LEGENDARY, Element.FIRE, 120000L),
        s("levin", Rarity.LEGENDARY, Element.WATER, 145000L),
        s("atlin", Rarity.LEGENDARY, Element.EARTH, 175000L),
        s("eolin", Rarity.LEGENDARY, Element.AIR, 215000L),
        s("fulmin", Rarity.LEGENDARY, Element.ELECTRIC, 260000L),
    )

    private val byId: Map<String, Species> = all.associateBy { it.id }
    private val order: Map<String, Int> = all.withIndex().associate { it.value.id to it.index }

    fun isKnown(id: String): Boolean = id in byId
    fun species(id: String): Species? = byId[id]
    fun ofRarity(rarity: Rarity): List<Species> = all.filter { it.rarity == rarity }

    /** Hash estable (FNV-1a) solo para dar compañera a objetivos antiguos creados antes de este sistema. */
    private fun stableHash(text: String): Int {
        var h = -0x7ee3623b // 2166136261 como Int
        for (ch in text) {
            h = h xor ch.code
            h *= 16777619
        }
        return h and 0x7fffffff
    }

    /** Ahorro total en unidades enteras de moneda (suma de todos los objetivos, sin convertir divisas). */
    fun totalSavedMajor(state: AppState): Long = state.goals.sumOf { g ->
        val digits = MoneyMath.fractionDigits(g.currencyCode)
        var divisor = 1L
        repeat(digits) { divisor *= 10L }
        Ledger.savedMinor(state, g.id) / divisor
    }

    /** Especies que el ahorro total actual ya ha desbloqueado, de la más común a la más rara. */
    fun unlocked(state: AppState): List<Species> {
        val total = totalSavedMajor(state)
        return all.filter { it.unlockMajor <= total }
    }

    /** La siguiente especie por desbloquear, o null si ya están todas. */
    fun nextUnlock(state: AppState): Species? {
        val total = totalSavedMajor(state)
        return all.firstOrNull { it.unlockMajor > total }
    }

    /** Fracción (0..1) del camino entre la última especie desbloqueada y la siguiente. 1 si ya están todas. */
    fun nextUnlockFraction(state: AppState): Float {
        val total = totalSavedMajor(state)
        val next = all.firstOrNull { it.unlockMajor > total } ?: return 1f
        val previous = all.lastOrNull { it.unlockMajor <= total }?.unlockMajor ?: 0L
        val span = (next.unlockMajor - previous).coerceAtLeast(1L)
        return ((total - previous).toFloat() / span).coerceIn(0f, 1f)
    }

    /**
     * Especie del huevo de un objetivo nuevo: la más rara desbloqueada que no sea ya compañera de otro objetivo
     * (o, si todas lo son, la más rara desbloqueada). Es determinista: mismo ahorro, misma especie.
     */
    fun speciesForNewGoal(state: AppState): Species {
        val available = unlocked(state)
        val inUse = state.goals.map { it.petSpecies }.toSet()
        return available.lastOrNull { it.id !in inUse } ?: available.last()
    }

    /** Compañera de un objetivo. Los objetivos antiguos (sin especie guardada) reciben una común estable. */
    fun companionOf(@Suppress("UNUSED_PARAMETER") state: AppState, goal: Goal): Species {
        byId[goal.petSpecies]?.let { return it }
        val commons = ofRarity(Rarity.COMMON)
        return commons[stableHash(goal.id) % commons.size]
    }

    /** Fase evolutiva (0 cría, 1 joven, 2 adulta) según el avance del objetivo. */
    fun stageOf(state: AppState, goal: Goal): Int {
        if (goal.status == GoalStatus.COMPLETED) return STAGES - 1
        val bps = PlanCalculator.progressBasisPoints(Ledger.savedMinor(state, goal.id), goal.targetMinor)
        return when {
            bps >= 6_667 -> 2
            bps >= 3_333 -> 1
            else -> 0
        }
    }

    /** Añade a la colección lo desbloqueado por el ahorro y las compañeras actuales; nunca quita nada. */
    fun discover(state: AppState): AppState {
        val ids = state.collection.filter(::isKnown).toMutableSet()
        unlocked(state).forEach { ids += it.id }
        state.goals.forEach { ids += companionOf(state, it).id }
        val merged = ids.sortedBy { order[it] ?: Int.MAX_VALUE }
        return if (merged == state.collection) state else state.copy(collection = merged)
    }
}
