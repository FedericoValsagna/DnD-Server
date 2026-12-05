package com.valsagnapps.dndapp.domain

import kotlin.test.Test
import kotlin.test.assertFailsWith

class SpellTest {
    private fun spell(
        level: Int = 1,
        classes: List<CharacterClass> = listOf(CharacterClass.WIZARD),
        components: List<SpellComponent> = listOf(SpellComponent.VERBAL),
        material: String? = null,
        srdText: String? = "Text.",
        summary: String? = null,
    ) = Spell(
        id = "TEST",
        name = "Test",
        level = level,
        school = SpellSchool.EVOCATION,
        classes = classes,
        castingTime = CastingTime(1, CastingTimeUnit.ACTION),
        range = "Self",
        components = components,
        material = material,
        duration = "Instantaneous",
        srdText = srdText,
        summary = summary,
    )

    @Test
    fun `the level goes from cantrip to 9th`() {
        spell(level = 0)
        spell(level = 9)
        assertFailsWith<IllegalArgumentException> { spell(level = 10) }
        assertFailsWith<IllegalArgumentException> { spell(level = -1) }
    }

    @Test
    fun `has either the SRD text or a summary`() {
        spell(srdText = null, summary = "Summary.")
        assertFailsWith<IllegalArgumentException> { spell(srdText = null) }
        assertFailsWith<IllegalArgumentException> { spell(summary = "Summary.") }
    }

    @Test
    fun `is on some class list`() {
        assertFailsWith<IllegalArgumentException> { spell(classes = emptyList()) }
    }

    @Test
    fun `has a material exactly when it has the M component`() {
        spell(components = listOf(SpellComponent.MATERIAL), material = "A feather.")
        assertFailsWith<IllegalArgumentException> { spell(components = listOf(SpellComponent.MATERIAL)) }
        assertFailsWith<IllegalArgumentException> { spell(material = "A feather.") }
    }

    @Test
    fun `the casting time is at least 1`() {
        assertFailsWith<IllegalArgumentException> { CastingTime(0, CastingTimeUnit.MINUTE) }
    }
}
