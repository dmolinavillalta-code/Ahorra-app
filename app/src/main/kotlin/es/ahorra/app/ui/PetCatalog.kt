package es.ahorra.app.ui

import androidx.annotation.StringRes
import es.ahorra.app.R
import es.ahorra.core.Element
import es.ahorra.core.Form
import es.ahorra.core.Pets
import es.ahorra.core.Species

/** Nombre de la especie en una etapa concreta (0 cría, 1 vigía, 2 guardián), tal como está en el catálogo. */
fun Species.stageName(stage: Int): String = Pets.formOf(this, stage).name

/** Nombre de la familia en su forma final (la más reconocible). */
fun Species.lineName(): String = forms.last().name

/** Nombre de una forma o, si aún no se ha descubierto, el de relleno. */
fun Form.displayName(discovered: Boolean, unknown: String): String = if (discovered) name else unknown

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
