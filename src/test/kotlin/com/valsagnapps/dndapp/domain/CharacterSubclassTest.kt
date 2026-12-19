package com.valsagnapps.dndapp.domain

import com.valsagnapps.dndapp.domain.CharacterClass.CLERIC
import com.valsagnapps.dndapp.domain.CharacterClass.DRUID
import com.valsagnapps.dndapp.domain.CharacterClass.FIGHTER
import com.valsagnapps.dndapp.domain.CharacterClass.WIZARD
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class CharacterSubclassTest {
    private val lifeCleric = character(classes = listOf(ClassLevel(CLERIC, 5, Subclass.LIFE)))

    @Test
    fun `chooses the subclass of one of its classes`() {
        val character = character(classes = listOf(ClassLevel(FIGHTER, 3), ClassLevel(WIZARD, 2)))

        val updated = character.withSubclass(WIZARD, Subclass.EVOCATION)

        assertEquals(listOf(null, Subclass.EVOCATION), updated.classes.map { it.subclass })
    }

    @Test
    fun `removes the subclass with null`() {
        assertNull(lifeCleric.withSubclass(CLERIC, null).classes.single().subclass)
    }

    @Test
    fun `rejects a subclass for a class the character does not have`() {
        assertFailsWith<IllegalArgumentException> { lifeCleric.withSubclass(WIZARD, Subclass.EVOCATION) }
    }

    @Test
    fun `rejects a subclass of another class`() {
        assertFailsWith<IllegalArgumentException> { lifeCleric.withSubclass(CLERIC, Subclass.EVOCATION) }
    }

    @Test
    fun `rejects a subclass below the level to choose it`() {
        val character = character(classes = listOf(ClassLevel(WIZARD, 1)))

        assertFailsWith<IllegalArgumentException> { character.withSubclass(WIZARD, Subclass.EVOCATION) }
    }

    @Test
    fun `keeps the subclass when the class levels up`() {
        val updated = lifeCleric.withClasses(listOf(ClassLevel(CLERIC, 6)))

        assertEquals(ClassLevel(CLERIC, 6, Subclass.LIFE), updated.classes.single())
    }

    @Test
    fun `keeps the subclass of classes that stay when adding another one`() {
        val updated = lifeCleric.withClasses(listOf(ClassLevel(CLERIC, 5), ClassLevel(FIGHTER, 1)))

        assertEquals(listOf(Subclass.LIFE, null), updated.classes.map { it.subclass })
    }

    @Test
    fun `removes the subclass when the class changes`() {
        val updated = lifeCleric.withClasses(listOf(ClassLevel(FIGHTER, 5)))

        assertEquals(ClassLevel(FIGHTER, 5), updated.classes.single())
    }

    @Test
    fun `removes the subclass when the level drops below the level to choose it`() {
        val evoker = character(classes = listOf(ClassLevel(WIZARD, 4, Subclass.EVOCATION)))

        val updated = evoker.withClasses(listOf(ClassLevel(WIZARD, 1)))

        assertEquals(ClassLevel(WIZARD, 1), updated.classes.single())
    }

    @Test
    fun `uses the subclass of the new classes when they bring one`() {
        val updated = lifeCleric.withClasses(listOf(ClassLevel(CLERIC, 5, Subclass.WAR)))

        assertEquals(Subclass.WAR, updated.classes.single().subclass)
    }

    private val landDruid = character(classes = listOf(ClassLevel(DRUID, 5, Subclass.LAND, LandTerrain.FOREST)))

    @Test
    fun `chooses and removes the land terrain of a circle of the land druid`() {
        val moonless = character(classes = listOf(ClassLevel(DRUID, 5, Subclass.LAND)))

        assertEquals(LandTerrain.SWAMP, moonless.withLandTerrain(LandTerrain.SWAMP).classes.single().landTerrain)
        assertNull(landDruid.withLandTerrain(null).classes.single().landTerrain)
    }

    @Test
    fun `rejects a land terrain without the circle of the land`() {
        val moonDruid = character(classes = listOf(ClassLevel(DRUID, 5, Subclass.MOON)))

        assertFailsWith<IllegalArgumentException> { moonDruid.withLandTerrain(LandTerrain.COAST) }
        assertFailsWith<IllegalArgumentException> { lifeCleric.withLandTerrain(LandTerrain.COAST) }
        assertFailsWith<IllegalArgumentException> { ClassLevel(DRUID, 5, Subclass.MOON, LandTerrain.COAST) }
    }

    @Test
    fun `changing the subclass away from land removes the terrain`() {
        assertNull(landDruid.withSubclass(DRUID, Subclass.MOON).classes.single().landTerrain)
        assertEquals(LandTerrain.FOREST, landDruid.withSubclass(DRUID, Subclass.LAND).classes.single().landTerrain)
    }

    @Test
    fun `replacing the classes keeps the terrain while the subclass stays`() {
        assertEquals(
            LandTerrain.FOREST,
            landDruid.withClasses(listOf(ClassLevel(DRUID, 6))).classes.single().landTerrain,
        )
        assertNull(landDruid.withClasses(listOf(ClassLevel(DRUID, 1))).classes.single().landTerrain)
        assertNull(
            landDruid.withClasses(listOf(ClassLevel(DRUID, 6, Subclass.MOON))).classes.single().landTerrain,
        )
    }
}
