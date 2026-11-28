package es.ahorra.app.ui

import androidx.annotation.StringRes
import es.ahorra.app.R
import es.ahorra.core.Element
import es.ahorra.core.Species

/**
 * Nombres de cada línea evolutiva (cría, joven, adulta). Son nombres inventados, iguales en todos los idiomas,
 * para que cada especie tenga personalidad propia y ninguna evolución se parezca a otra especie.
 */
private val StageNames: Map<String, List<String>> = mapOf(
    "brotin" to listOf("Brotín", "Frondal", "Arbolón"),
    "gotin" to listOf("Gotín", "Riachu", "Cascadón"),
    "chispin" to listOf("Chispín", "Llamero", "Hogarón"),
    "guijo" to listOf("Guijo", "Roquete", "Peñasco"),
    "plumin" to listOf("Plumín", "Brisal", "Ventarro"),
    "chiti" to listOf("Chiti", "Voltín", "Rayón"),
    "copin" to listOf("Copín", "Escarín", "Glaciarón"),
    "hojin" to listOf("Hojín", "Musgarro", "Selvador"),
    "burbi" to listOf("Burbi", "Marejo", "Oceanto"),
    "ascuo" to listOf("Ascuo", "Candelo", "Pirarro"),
    "terrin" to listOf("Terrín", "Cantero", "Montarro"),
    "nubi" to listOf("Nubi", "Nimbal", "Tormentón"),
    "lucin" to listOf("Lucín", "Destelo", "Auralis"),
    "umbrin" to listOf("Umbrín", "Sombrel", "Penumbrón"),
    "zapi" to listOf("Zapi", "Chasqui", "Fulgorán"),
    "nevin" to listOf("Nevín", "Cellisco", "Cellisquero"),
    "espino" to listOf("Espino", "Zarzal", "Espinarca"),
    "coralin" to listOf("Coralín", "Arrecio", "Abisaro"),
    "magmin" to listOf("Magmín", "Lavero", "Volcarón"),
    "cuarzin" to listOf("Cuarzín", "Geodón", "Titanito"),
    "cefirin" to listOf("Cefirín", "Alisio", "Huracano"),
    "ampi" to listOf("Ampi", "Dinamar", "Megavolto"),
    "solin" to listOf("Solín", "Solano", "Solarión"),
    "noctin" to listOf("Noctín", "Nocturo", "Nocturión"),
    "gelin" to listOf("Gelín", "Gelarro", "Gelarión"),
    "rubin" to listOf("Rubín", "Rubiel", "Rubirex"),
    "perlin" to listOf("Perlín", "Perlano", "Perlaris"),
    "florin" to listOf("Florín", "Floranto", "Florescón"),
    "cenizo" to listOf("Cenizo", "Pirofeno", "Fenixar"),
    "nerin" to listOf("Nerín", "Nereo", "Nereón"),
    "golin" to listOf("Golín", "Golemo", "Golemar"),
    "tempi" to listOf("Tempi", "Tempestal", "Tempestario"),
    "truenin" to listOf("Truenín", "Tronador", "Tronarca"),
    "borin" to listOf("Borín", "Boreal", "Borealis"),
    "sauzin" to listOf("Sauzín", "Sauzal", "Sauzarcano"),
    "astrin" to listOf("Astrín", "Astral", "Astralón"),
    "eclipsin" to listOf("Eclipsín", "Eclipso", "Eclipsarca"),
    "ignin" to listOf("Ignín", "Ignáceo", "Ignatón"),
    "albor" to listOf("Albor", "Alborel", "Alborión"),
    "vacuin" to listOf("Vacuín", "Vacío", "Vacuarca"),
    "ignix" to listOf("Ígnix", "Ignarx", "Ignatrix"),
    "levin" to listOf("Levín", "Leviatán", "Leviatario"),
    "atlin" to listOf("Atlín", "Atlas", "Atlantor"),
    "eolin" to listOf("Eolín", "Eolo", "Eolarca"),
    "fulmin" to listOf("Fulmín", "Fulmen", "Fulmenarca"),
)

/** Nombre de la especie en una fase concreta (0 cría, 1 joven, 2 adulta). */
fun Species.stageName(stage: Int): String = StageNames[id]?.getOrNull(stage.coerceIn(0, 2)) ?: id

/** Nombre de la especie (el de su fase adulta, la más reconocible). */
fun Species.lineName(): String = StageNames[id]?.last() ?: id

@StringRes
fun Element.labelRes(): Int = when (this) {
    Element.FIRE -> R.string.element_fire
    Element.WATER -> R.string.element_water
    Element.PLANT -> R.string.element_plant
    Element.EARTH -> R.string.element_earth
    Element.AIR -> R.string.element_air
    Element.ELECTRIC -> R.string.element_electric
    Element.ICE -> R.string.element_ice
    Element.LIGHT -> R.string.element_light
    Element.SHADOW -> R.string.element_shadow
}

@StringRes
fun stageLabelRes(stage: Int): Int = when (stage.coerceIn(0, 2)) {
    0 -> R.string.stage_baby
    1 -> R.string.stage_young
    else -> R.string.stage_adult
}
