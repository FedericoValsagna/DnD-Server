package com.valsagnapps.dndapp.domain

import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class CharacterExhaustionTest {
    @Test
    fun `a new character has no exhaustion nor inspiration`() {
        val character = character()
        assertEquals(0, character.exhaustion)
        assertFalse(character.inspiration)
    }

    @ParameterizedTest
    @ValueSource(ints = [-1, 7])
    fun `exhaustion goes from 0 to 6`(level: Int) {
        assertFailsWith<IllegalArgumentException> { character().withExhaustion(level) }
    }

    @ParameterizedTest
    @CsvSource("0, 30", "1, 30", "2, 15", "3, 15", "4, 15", "5, 0", "6, 0")
    fun `exhaustion halves the speed from 2 and stops it from 5`(level: Int, speed: Int) {
        assertEquals(speed, character().withExhaustion(level).speed)
    }

    @Test
    fun `exhaustion applies after the class bonuses, rounding down`() {
        // Monk 2: 35 + 10.
        val monk = character(characterClass = CharacterClass.MONK, level = 2, baseSpeed = 35)
        assertEquals(22, monk.withExhaustion(2).speed)
    }

    @ParameterizedTest
    @CsvSource("3, 45", "4, 22")
    fun `exhaustion halves the hit point maximum from 4`(level: Int, max: Int) {
        assertEquals(max, character(maxHitPoints = 45).withExhaustion(level).maxHitPoints)
    }

    @Test
    fun `halving the maximum lowers the current hit points`() {
        val character = character(hitPoints = HitPoints(max = 40, current = 30)).withExhaustion(4)
        assertEquals(20, character.hitPoints.current)
        assertEquals(40, character.hitPoints.max)
    }

    @Test
    fun `restoring the maximum doesn't raise the current hit points`() {
        val character = character(maxHitPoints = 40).withExhaustion(4).withExhaustion(3)
        assertEquals(20, character.hitPoints.current)
        assertEquals(40, character.maxHitPoints)
    }

    @Test
    fun `the hit point maximum must match the exhaustion`() {
        assertFailsWith<IllegalArgumentException> {
            character(exhaustion = 4, hitPoints = HitPoints(max = 40))
        }
    }

    @Test
    fun `exhaustion 6 is death`() {
        assertEquals(LifeStatus.DEAD, character().withExhaustion(6).lifeStatus)
    }

    @Test
    fun `lowering exhaustion from 6 brings the character back`() {
        assertEquals(LifeStatus.CONSCIOUS, character().withExhaustion(6).withExhaustion(5).lifeStatus)
    }

    @Test
    fun `below 6 the life status comes from the hit points`() {
        val dying = character(hitPoints = HitPoints(max = 10, current = 0)).withExhaustion(5)
        assertEquals(LifeStatus.DYING, dying.lifeStatus)
    }

    @Test
    fun `damage does nothing to a character dead of exhaustion`() {
        val dead = character().withExhaustion(6)
        assertSame(dead, dead.takeDamage(5))
    }

    @Test
    fun `damage hurts a character with less exhaustion`() {
        assertEquals(15, character(maxHitPoints = 40).withExhaustion(5).takeDamage(5).hitPoints.current)
    }

    @Test
    fun `other hit point changes aren't allowed to a character dead of exhaustion`() {
        val dead = character(hitPoints = HitPoints(max = 10, current = 5)).withExhaustion(6)
        assertFailsWith<CombatActionNotAllowedException> { dead.changeHitPoints { it.heal(1) } }
    }

    @Test
    fun `hit point changes apply below exhaustion 6`() {
        val hurt = character(hitPoints = HitPoints(max = 10, current = 5))
        assertEquals(6, hurt.changeHitPoints { it.heal(1) }.hitPoints.current)
    }

    @Test
    fun `inspiration is kept as given`() {
        assertTrue(character(inspiration = true).inspiration)
    }
}
