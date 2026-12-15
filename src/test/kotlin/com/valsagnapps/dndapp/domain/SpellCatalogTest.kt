package com.valsagnapps.dndapp.domain

import com.valsagnapps.dndapp.domain.spells.SpellCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SpellCatalogTest {
    private val all = SpellCatalog.all

    @Test
    fun `has every spell of the SRD`() {
        assertEquals(319, all.count { it.isSrd })
    }

    @Test
    fun `has the 361 spells of the PHB, the ones outside the SRD with a summary of their own`() {
        assertEquals(361, all.size)
        assertEquals(42, all.count { it.summary != null && it.srdText == null })
    }

    @Test
    fun `ids are unique and look like the rest of the catalog`() {
        assertEquals(all.size, all.map { it.id }.toSet().size)
        assertTrue(all.all { it.id.matches(Regex("[A-Z0-9_]+")) }, "ids in upper snake case")
    }

    @Test
    fun `is sorted by level and name`() {
        assertEquals(all.sortedWith(compareBy({ it.level }, { it.name })), all)
    }

    @Test
    fun `every level from cantrips to 9th has spells`() {
        assertEquals((0..Spell.MAX_LEVEL).toSet(), all.map { it.level }.toSet())
    }

    @Test
    fun `finds a spell by id with its mechanics`() {
        val fireball = SpellCatalog.find("FIREBALL")!!

        assertEquals("Fireball", fireball.name)
        assertEquals(3, fireball.level)
        assertEquals(SpellSchool.EVOCATION, fireball.school)
        assertEquals(listOf(CharacterClass.SORCERER, CharacterClass.WIZARD), fireball.classes)
        assertEquals(CastingTime(1, CastingTimeUnit.ACTION), fireball.castingTime)
        assertEquals("150 feet", fireball.range)
        assertEquals(
            listOf(SpellComponent.VERBAL, SpellComponent.SOMATIC, SpellComponent.MATERIAL),
            fireball.components,
        )
        assertEquals("A tiny ball of bat guano and sulfur.", fireball.material)
        assertTrue(fireball.srdText!!.contains("\n\nAt Higher Levels. "))
    }

    @Test
    fun `knows concentration, rituals and other casting times`() {
        assertTrue(SpellCatalog.find("BLESS")!!.concentration)
        assertTrue(SpellCatalog.find("DETECT_MAGIC")!!.ritual)
        assertEquals(CastingTimeUnit.REACTION, SpellCatalog.find("SHIELD")!!.castingTime.unit)
        assertEquals(CastingTimeUnit.BONUS_ACTION, SpellCatalog.find("HEALING_WORD")!!.castingTime.unit)
        assertEquals(CastingTime(1, CastingTimeUnit.HOUR), SpellCatalog.find("FIND_FAMILIAR")!!.castingTime)
    }

    @Test
    fun `finds a spell outside the SRD`() {
        val hex = SpellCatalog.find("HEX")!!

        assertEquals(1, hex.level)
        assertEquals(listOf(CharacterClass.WARLOCK), hex.classes)
        assertEquals(CastingTimeUnit.BONUS_ACTION, hex.castingTime.unit)
        assertTrue(hex.concentration)
        assertNull(hex.srdText)
    }

    @Test
    fun `returns null for an unknown spell`() {
        assertNull(SpellCatalog.find("WISH_FOR_MORE"))
    }

    @Test
    fun `the SRD text is plain text, without the markdown of the source`() {
        val texts = all.mapNotNull { it.srdText }
        assertTrue(texts.none { it.contains("***") || it.contains("|") || it.contains("'range'") || it.contains("  ") })
    }

    @Test
    fun `tables keep one row per line`() {
        val teleport = SpellCatalog.find("TELEPORT")!!.srdText!!
        assertTrue(teleport.contains("\nFalse destination · 01-50 · 51-100 · -- · --\n"))
    }
}
