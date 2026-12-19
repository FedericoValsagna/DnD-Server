package com.valsagnapps.dndapp.domain

import com.valsagnapps.dndapp.domain.spells.ALWAYS_PREPARED_SPELLS
import com.valsagnapps.dndapp.domain.spells.CIRCLE_SPELLS
import com.valsagnapps.dndapp.domain.spells.EXPANDED_SPELLS
import com.valsagnapps.dndapp.domain.spells.SpellCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SubclassSpellsTest {
    private val clericAndPaladinSubclasses =
        Subclass.entries.filter { it.characterClass in setOf(CharacterClass.CLERIC, CharacterClass.PALADIN) }

    @Test
    fun `every domain and oath has two spells at each of its five levels`() {
        assertEquals(clericAndPaladinSubclasses.toSet(), ALWAYS_PREPARED_SPELLS.keys)
        ALWAYS_PREPARED_SPELLS.forEach { (subclass, byLevel) ->
            assertEquals(5, byLevel.size, "$subclass")
            assertTrue(byLevel.values.all { it.size == 2 }, "$subclass")
        }
    }

    @Test
    fun `every land terrain has two spells at levels 3, 5, 7 and 9`() {
        assertEquals(LandTerrain.entries.toSet(), CIRCLE_SPELLS.keys)
        CIRCLE_SPELLS.forEach { (terrain, byLevel) ->
            assertEquals(listOf(3, 5, 7, 9), byLevel.keys.sorted(), "$terrain")
            assertTrue(byLevel.values.all { it.size == 2 }, "$terrain")
        }
    }

    @Test
    fun `every patron has an expanded list of two spells of each level from 1 to 5`() {
        assertEquals(
            Subclass.entries.filter {
                it.characterClass == CharacterClass.WARLOCK
            }.toSet(),
            EXPANDED_SPELLS.keys,
        )
        EXPANDED_SPELLS.forEach { (patron, ids) ->
            val levels = ids.map { SpellCatalog.find(it)!!.level }
            assertEquals((1..5).flatMap { listOf(it, it) }, levels.sorted(), "$patron")
        }
    }

    @Test
    fun `subclass spells exist in the catalog and get the spell level the class can cast`() {
        val all = ALWAYS_PREPARED_SPELLS.values.flatMap { it.values.flatten() } +
            CIRCLE_SPELLS.values.flatMap { it.values.flatten() } + EXPANDED_SPELLS.values.flatten()
        assertTrue(all.all { SpellCatalog.find(it) != null }, "${all.filter { SpellCatalog.find(it) == null }}")

        // A nivel de clase n, el spell es del nivel más alto que puede lanzar.
        ALWAYS_PREPARED_SPELLS.forEach { (subclass, byLevel) ->
            byLevel.forEach { (classLevel, ids) ->
                val maxLevel = SpellcastingRules.slotMaximums(
                    listOf(ClassLevel(subclass.characterClass, classLevel)),
                ).size
                ids.forEach { assertEquals(maxLevel, SpellCatalog.find(it)!!.level, "$subclass $it") }
            }
        }
        CIRCLE_SPELLS.values.forEach { byLevel ->
            byLevel.forEach { (druidLevel, ids) ->
                val maxLevel = SpellcastingRules.slotMaximums(listOf(ClassLevel(CharacterClass.DRUID, druidLevel))).size
                ids.forEach { assertEquals(maxLevel, SpellCatalog.find(it)!!.level, it) }
            }
        }
    }
}
