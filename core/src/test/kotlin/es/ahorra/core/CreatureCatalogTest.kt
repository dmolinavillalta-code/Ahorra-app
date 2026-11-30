package es.ahorra.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Validación del catálogo incrustado (generado desde docs/creatures/ahorra_species_catalog_v1.json). */
class CreatureCatalogTest {
    @Test
    fun hasExactly40FamiliesWithThreeStagesEach() {
        assertEquals("1.0.0", Pets.catalogVersion)
        assertEquals(40, Pets.all.size)
        assertEquals(120, Pets.allForms.size)
        Pets.all.forEach { f ->
            assertEquals(3, f.forms.size, f.id)
            assertEquals(listOf("Cría", "Vigía", "Guardián"), f.forms.map { it.stageName }, f.id)
            assertEquals(listOf("${f.id}-1", "${f.id}-2", "${f.id}-3"), f.forms.map { it.id })
            assertEquals(f.rarity, f.forms.last().rarity, "la familia lleva la rareza de su forma final")
            assertEquals(Rarity.COMMON, f.forms.first().rarity)
            assertTrue(f.forms.all { it.name.isNotBlank() && it.animal.isNotBlank() && it.description.isNotBlank() })
        }
    }

    @Test
    fun idsAreUniqueAndFamiliesKeepTheirAffinity() {
        assertEquals(120, Pets.allForms.map { it.id }.toSet().size)
        assertEquals(120, Pets.allForms.map { it.name }.toSet().size, "nombres repetidos")
        assertEquals(setOf(Element.EARTH, Element.FIRE, Element.ELECTRIC, Element.LIGHT), Pets.all.map { it.element }.toSet())
        Element.entries.forEach { e -> assertTrue(e.name.isNotEmpty()) } // las 9 afinidades siguen disponibles
        assertEquals(10, Pets.all.count { it.element == Element.EARTH })
        Pets.allForms.forEach { assertEquals(Pets.familyOfForm(it.id)!!.forms.indexOf(it), it.id.last().digitToInt() - 1) }
    }

    @Test
    fun legendaryFamiliesNeedTheMostSavings() {
        val epics = Pets.ofRarity(Rarity.EPIC)
        val legends = Pets.ofRarity(Rarity.LEGENDARY)
        assertEquals(40, epics.size + legends.size)
        assertTrue(epics.maxOf { it.unlockMajor } < legends.minOf { it.unlockMajor })
    }
}
