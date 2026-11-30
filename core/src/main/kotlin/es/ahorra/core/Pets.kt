package es.ahorra.core

/** Rarezas de las criaturas. Son solo coleccionismo y aspecto: nunca dan ventaja financiera de ningún tipo. */
enum class Rarity { COMMON, RARE, EPIC, LEGENDARY }

/**
 * Afinidad de cada familia. El catálogo actual usa FIRE, EARTH, ELECTRIC y LIGHT (se mapean 1 a 1 por nombre);
 * el resto se conserva para no romper copias ni tarjetas de amigos antiguas.
 */
enum class Element { FIRE, WATER, PLANT, EARTH, AIR, ELECTRIC, ICE, LIGHT, SHADOW }

/** Una forma concreta (una de las 3 etapas de una familia). [id] es estable, p. ej. "E01-2". */
data class Form(
    val id: String,
    val name: String,
    val stageName: String,
    val rarity: Rarity,
    val animal: String,
    val description: String,
)

/**
 * Una FAMILIA del catálogo (40) con sus 3 formas (cría, vigía, guardián): 120 especies en total. [id] es el de la
 * familia ("E01"); [rarity] es la de su forma final. [unlockMajor] es el ahorro total (unidades enteras de moneda, sin
 * convertir divisas) a partir del cual la familia entra en tu colección: cuanto más ahorras, más rara es.
 */
data class Species(
    val id: String,
    val familyName: String,
    val rarity: Rarity,
    val element: Element,
    val unlockMajor: Long,
    val forms: List<Form>,
)

/**
 * Ecosistema de criaturas (catálogo v1: 40 familias x 3 etapas = 120 especies, ver docs/creatures/).
 *
 *  - La FAMILIA que recibe un huevo nuevo depende solo del ahorro total acumulado (sin azar, sin pagos).
 *  - Cada compañera evoluciona dentro de SU familia según el avance de su objetivo: cría al asignarla, vigía al 35 por
 *    ciento y guardián al 75. Una evolución conseguida es PERMANENTE (se guarda en el objetivo): retirar dinero,
 *    pausar o editar el objetivo no la deshace, y recalcularla es idempotente.
 *  - La colección guarda ids de forma ("E01-1"): una familia desbloqueada aporta su cría; vigía y guardián se
 *    descubren al evolucionar una compañera.
 */
object Pets {
    const val STAGES = 3

    /** Avance (puntos básicos: 10 000 = 100 por ciento) a partir del cual se alcanza la etapa 2 y la 3. */
    const val STAGE_2_BPS = 3_500
    const val STAGE_3_BPS = 7_500

    val catalogVersion: String = CATALOG_VERSION

    val all: List<Species> = CATALOG_FAMILIES
    val allForms: List<Form> = all.flatMap { it.forms }

    private val byId: Map<String, Species> = all.associateBy { it.id }
    private val formById: Map<String, Form> = allForms.associateBy { it.id }
    private val familyOfForm: Map<String, Species> = all.flatMap { sp -> sp.forms.map { it.id to sp } }.toMap()
    private val order: Map<String, Int> = allForms.withIndex().associate { it.value.id to it.index }

    /** ¿Es un id de FORMA conocido (el que usan la colección y las tarjetas de amigos)? */
    fun isKnown(id: String): Boolean = id in formById
    fun form(id: String): Form? = formById[id]
    fun familyOfForm(formId: String): Species? = familyOfForm[formId]

    /** Familia por id ("E01"). */
    fun species(id: String): Species? = byId[id]
    fun ofRarity(rarity: Rarity): List<Species> = all.filter { it.rarity == rarity }

    /** Forma de [species] en la etapa [stage] (0..2). */
    fun formOf(species: Species, stage: Int): Form = species.forms[stage.coerceIn(0, STAGES - 1)]

    // ---- Datos de versiones anteriores (45 especies de la fase 3) -----------------------------------------------------

    private val LEGACY = listOf(
        "brotin",
        "gotin",
        "chispin",
        "guijo",
        "plumin",
        "chiti",
        "copin",
        "hojin",
        "burbi",
        "ascuo",
        "terrin",
        "nubi",
        "lucin",
        "umbrin",
        "zapi",
        "nevin",
        "espino",
        "coralin",
        "magmin",
        "cuarzin",
        "cefirin",
        "ampi",
        "solin",
        "noctin",
        "gelin",
        "rubin",
        "perlin",
        "florin",
        "cenizo",
        "nerin",
        "golin",
        "tempi",
        "truenin",
        "borin",
        "sauzin",
        "astrin",
        "eclipsin",
        "ignin",
        "albor",
        "vacuin",
        "ignix",
        "levin",
        "atlin",
        "eolin",
        "fulmin"
    )

    /** Familia que hereda una especie antigua: la de posición equivalente en el nuevo orden de desbloqueo. */
    fun migrateSpeciesId(id: String): String? {
        if (id in byId) return id
        val i = LEGACY.indexOf(id)
        if (i < 0) return null
        return all[i * all.size / LEGACY.size].id
    }

    /** Id de forma de la colección: los ids actuales se conservan y los antiguos pasan a la cría de su familia. */
    fun migrateCollectionId(id: String): String? {
        if (id in formById) return id
        return migrateSpeciesId(id)?.let { byId[it]?.forms?.first()?.id }
    }

    // ---- Ahorro total y desbloqueos ---------------------------------------------------------------------------------

    /** Ahorro total en unidades enteras de moneda (suma de todos los objetivos, sin convertir divisas). */
    fun totalSavedMajor(state: AppState): Long = state.goals.sumOf { g ->
        val digits = MoneyMath.fractionDigits(g.currencyCode)
        var divisor = 1L
        repeat(digits) { divisor *= 10L }
        Ledger.savedMinor(state, g.id) / divisor
    }

    /** Familias que el ahorro total actual ya ha desbloqueado, de la más común a la más rara. */
    fun unlocked(state: AppState): List<Species> {
        val total = totalSavedMajor(state)
        return all.filter { it.unlockMajor <= total }
    }

    /** La siguiente familia por desbloquear, o null si ya están todas. */
    fun nextUnlock(state: AppState): Species? {
        val total = totalSavedMajor(state)
        return all.firstOrNull { it.unlockMajor > total }
    }

    /** Fracción (0..1) del camino entre la última familia desbloqueada y la siguiente. 1 si ya están todas. */
    fun nextUnlockFraction(state: AppState): Float {
        val total = totalSavedMajor(state)
        val next = all.firstOrNull { it.unlockMajor > total } ?: return 1f
        val previous = all.lastOrNull { it.unlockMajor <= total }?.unlockMajor ?: 0L
        val span = (next.unlockMajor - previous).coerceAtLeast(1L)
        return ((total - previous).toFloat() / span).coerceIn(0f, 1f)
    }

    /**
     * Familia del huevo de un objetivo nuevo: la más rara desbloqueada que no sea ya compañera de otro objetivo
     * (o, si todas lo son, la más rara desbloqueada). Es determinista: mismo ahorro, misma familia.
     */
    fun speciesForNewGoal(state: AppState): Species {
        val available = unlocked(state)
        val inUse = state.goals.map { it.petSpecies }.toSet()
        return available.lastOrNull { it.id !in inUse } ?: available.last()
    }

    /** Hash estable (FNV-1a) solo para dar compañera a objetivos antiguos creados antes de este sistema. */
    private fun stableHash(text: String): Int {
        var h = -0x7ee3623b // 2166136261 como Int
        for (ch in text) {
            h = h xor ch.code
            h *= 16777619
        }
        return h and 0x7fffffff
    }

    /** Compañera de un objetivo. Los objetivos antiguos (sin familia guardada) reciben una de las más comunes. */
    fun companionOf(@Suppress("UNUSED_PARAMETER") state: AppState, goal: Goal): Species {
        byId[goal.petSpecies]?.let { return it }
        migrateSpeciesId(goal.petSpecies)?.let { id -> byId[id]?.let { return it } }
        val starters = all.take(10)
        return starters[stableHash(goal.id) % starters.size]
    }

    // ---- Evolución -------------------------------------------------------------------------------------------------

    /** Etapa que corresponde al avance actual del objetivo (sin memoria): 0 cría, 1 vigía, 2 guardián. */
    fun stageForProgress(basisPoints: Int, completed: Boolean = false): Int = when {
        completed || basisPoints >= STAGE_3_BPS -> 2
        basisPoints >= STAGE_2_BPS -> 1
        else -> 0
    }

    /**
     * Etapa de la compañera: la mayor entre la ya conseguida (guardada en el objetivo) y la del avance actual.
     * Nunca retrocede aunque se retire dinero o se pause el objetivo.
     */
    fun stageOf(state: AppState, goal: Goal): Int {
        val bps = PlanCalculator.progressBasisPoints(Ledger.savedMinor(state, goal.id), goal.targetMinor)
        val now = stageForProgress(bps, goal.status == GoalStatus.COMPLETED)
        return maxOf(goal.petStage.coerceIn(0, STAGES - 1), now)
    }

    /**
     * Fija en cada objetivo la etapa alcanzada y añade a la colección lo desbloqueado por el ahorro y las
     * compañeras. Es idempotente y nunca quita nada.
     */
    fun discover(state: AppState): AppState {
        val goals = state.goals.map { g ->
            val stage = stageOf(state, g)
            val species = companionOf(state, g)
            if (stage == g.petStage && species.id == g.petSpecies) g else g.copy(petStage = stage, petSpecies = species.id)
        }
        val withGoals = if (goals == state.goals) state else state.copy(goals = goals)
        val ids = withGoals.collection.mapNotNull(::migrateCollectionId).toMutableSet()
        unlocked(withGoals).forEach { ids += it.forms.first().id }
        withGoals.goals.forEach { g ->
            val sp = companionOf(withGoals, g)
            for (stage in 0..g.petStage.coerceIn(0, STAGES - 1)) ids += sp.forms[stage].id
        }
        val merged = ids.sortedBy { order[it] ?: Int.MAX_VALUE }
        return if (merged == withGoals.collection) withGoals else withGoals.copy(collection = merged)
    }
}
