package com.valsagnapps.dndapp.domain

import com.valsagnapps.dndapp.domain.CharacterClass.BARBARIAN
import com.valsagnapps.dndapp.domain.CharacterClass.CLERIC
import com.valsagnapps.dndapp.domain.CharacterClass.DRUID
import com.valsagnapps.dndapp.domain.CharacterClass.FIGHTER
import com.valsagnapps.dndapp.domain.CharacterClass.PALADIN
import com.valsagnapps.dndapp.domain.CharacterClass.RANGER
import com.valsagnapps.dndapp.domain.CharacterClass.ROGUE
import com.valsagnapps.dndapp.domain.CharacterClass.SORCERER
import com.valsagnapps.dndapp.domain.CharacterClass.WARLOCK
import com.valsagnapps.dndapp.domain.CharacterClass.WIZARD
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CharacterSpellcastingTest {
    private fun slotsOf(vararg classes: ClassLevel): List<Int> =
        character(classes = classes.toList()).spellcasting?.slots.orEmpty().map { it.max }

    private fun slots(text: String): List<Int> = if (text.isEmpty()) emptyList() else text.split(" ").map { it.toInt() }

    @ParameterizedTest
    @CsvSource(
        "1, 2",
        "2, 3",
        "3, 4 2",
        "5, 4 3 2",
        "9, 4 3 3 3 1",
        "11, 4 3 3 3 2 1",
        "17, 4 3 3 3 2 1 1 1 1",
        "20, 4 3 3 3 3 2 2 1 1",
    )
    fun `full casters use the full caster table`(level: Int, expected: String) {
        assertEquals(slots(expected), slotsOf(ClassLevel(WIZARD, level)))
        assertEquals(slots(expected), slotsOf(ClassLevel(CLERIC, level)))
    }

    @ParameterizedTest
    @CsvSource("2, 2", "3, 3", "5, 4 2", "9, 4 3 2", "17, 4 3 3 3 1", "20, 4 3 3 3 2")
    fun `half casters round their level up on their own`(level: Int, expected: String) {
        assertEquals(slots(expected), slotsOf(ClassLevel(PALADIN, level)))
        assertEquals(slots(expected), slotsOf(ClassLevel(RANGER, level)))
    }

    @ParameterizedTest
    @CsvSource("3, 2", "4, 3", "7, 4 2", "13, 4 3 2", "19, 4 3 3 1", "20, 4 3 3 1")
    fun `third casters round their level up on their own`(level: Int, expected: String) {
        assertEquals(slots(expected), slotsOf(ClassLevel(FIGHTER, level, Subclass.ELDRITCH_KNIGHT)))
        assertEquals(slots(expected), slotsOf(ClassLevel(ROGUE, level, Subclass.ARCANE_TRICKSTER)))
    }

    @Test
    fun `classes without spellcasting have no spellcasting`() {
        assertNull(character(characterClass = BARBARIAN, level = 20).spellcasting)
        assertNull(character(characterClass = PALADIN, level = 1).spellcasting)
        assertNull(character(classes = listOf(ClassLevel(FIGHTER, 20, Subclass.CHAMPION))).spellcasting)
        assertNull(character(classes = listOf(ClassLevel(ROGUE, 20, Subclass.THIEF))).spellcasting)
    }

    @Test
    fun `multiclass casters add full levels, half of paladin and ranger and a third of the knight, rounded down`() {
        // Wizard 3 + Paladin 3 = lanzador 4; Paladin 3 solo sería lanzador 2.
        assertEquals(listOf(4, 3), slotsOf(ClassLevel(WIZARD, 3), ClassLevel(PALADIN, 3)))
        // Ranger 5 + Eldritch Knight 5 = 2 + 1 = lanzador 3.
        assertEquals(
            listOf(4, 2),
            slotsOf(ClassLevel(RANGER, 5), ClassLevel(FIGHTER, 5, Subclass.ELDRITCH_KNIGHT)),
        )
    }

    @Test
    fun `a single caster class multiclassed with a non caster uses its own table`() {
        assertEquals(listOf(3), slotsOf(ClassLevel(PALADIN, 3), ClassLevel(BARBARIAN, 5)))
        // Paladin 1 todavía no tiene Spellcasting: el Wizard usa su tabla.
        assertEquals(listOf(4, 2), slotsOf(ClassLevel(WIZARD, 3), ClassLevel(PALADIN, 1)))
    }

    @ParameterizedTest
    @CsvSource("1, 1, 1", "2, 1, 2", "3, 2, 2", "5, 3, 2", "9, 5, 2", "11, 5, 3", "17, 5, 4", "20, 5, 4")
    fun `warlocks have pact magic and no spell slots`(level: Int, slotLevel: Int, max: Int) {
        val spellcasting = character(characterClass = WARLOCK, level = level).spellcasting!!

        assertEquals(PactMagic(slotLevel, max, used = 0), spellcasting.pactMagic)
        assertEquals(emptyList(), spellcasting.slots)
    }

    @ParameterizedTest
    @CsvSource("10, ''", "11, 6", "13, 6 7", "15, 6 7 8", "17, 6 7 8 9")
    fun `warlocks gain mystic arcanum from level 11`(level: Int, expected: String) {
        val arcanum = character(characterClass = WARLOCK, level = level).spellcasting!!.mysticArcanum

        assertEquals(slots(expected).map { MysticArcanum(it, used = false) }, arcanum)
    }

    @Test
    fun `pact magic does not count for the multiclass spell slots`() {
        val spellcasting = character(classes = listOf(ClassLevel(SORCERER, 5), ClassLevel(WARLOCK, 2))).spellcasting!!

        assertEquals(listOf(4, 3, 2), spellcasting.slots.map { it.max })
        assertEquals(PactMagic(slotLevel = 1, max = 2, used = 0), spellcasting.pactMagic)
    }

    @Test
    fun `spell save dc and attack bonus use the proficiency bonus and the class ability`() {
        val wizard = character(characterClass = WIZARD, level = 5, abilityScores = abilityScores(intelligence = 18))

        val spellcasting = wizard.spellcasting!!.classes.single()
        assertEquals(
            Triple(WIZARD, Ability.INTELLIGENCE, 15),
            spellcasting.let {
                Triple(it.characterClass, it.ability, it.spellSaveDc)
            },
        )
        assertEquals(7, spellcasting.spellAttackBonus)
    }

    @Test
    fun `each caster class has its own save dc and attack bonus`() {
        val character = character(
            classes = listOf(ClassLevel(CLERIC, 3), ClassLevel(SORCERER, 2), ClassLevel(BARBARIAN, 1)),
            abilityScores = abilityScores(wisdom = 16, charisma = 12),
        )

        assertEquals(
            listOf(
                listOf(CLERIC, Ability.WISDOM, 14, 6),
                listOf(SORCERER, Ability.CHARISMA, 12, 4),
            ),
            character.spellcasting!!.classes.map {
                listOf(it.characterClass, it.ability, it.spellSaveDc, it.spellAttackBonus)
            },
        )
    }

    @Test
    fun `resources that recover slots come with the spellcasting`() {
        val wizard = character(characterClass = WIZARD, level = 2)
        val sorcerer = character(characterClass = SORCERER, level = 2)
        val landDruid = character(classes = listOf(ClassLevel(DRUID, 2, Subclass.LAND)))
        val cleric = character(characterClass = CLERIC, level = 2)

        assertEquals(listOf(Resource.ARCANE_RECOVERY), wizard.spellcasting!!.recoveryResources)
        assertEquals(listOf(Resource.SORCERY_POINTS), sorcerer.spellcasting!!.recoveryResources)
        assertEquals(listOf(Resource.NATURAL_RECOVERY), landDruid.spellcasting!!.recoveryResources)
        assertEquals(emptyList(), cleric.spellcasting!!.recoveryResources)
    }

    @Test
    fun `spending and recovering spell slots`() {
        val wizard = character(characterClass = WIZARD, level = 5)

        val spent = wizard.withSpellSlotsUsed(level = 3, used = 2).withSpellSlotsUsed(level = 1, used = 1)

        assertEquals(listOf(1, 0, 2), spent.spellcasting!!.slots.map { it.used })
        assertEquals(listOf(3, 3, 0), spent.spellcasting!!.slots.map { it.remaining })
        assertEquals(mapOf(1 to 1), spent.withSpellSlotsUsed(level = 3, used = 0).spellSlotsUsed)
    }

    @Test
    fun `spell slots must exist and used must be within the maximum`() {
        val wizard = character(characterClass = WIZARD, level = 5)

        assertFailsWith<IllegalArgumentException> { wizard.withSpellSlotsUsed(level = 4, used = 1) }
        assertFailsWith<IllegalArgumentException> { wizard.withSpellSlotsUsed(level = 3, used = 3) }
        assertFailsWith<IllegalArgumentException> { wizard.withSpellSlotsUsed(level = 1, used = -1) }
        assertFailsWith<IllegalArgumentException> {
            character(characterClass = WARLOCK, level = 5).withSpellSlotsUsed(level = 1, used = 1)
        }
    }

    @Test
    fun `used slots are capped at the maximum when the level goes down`() {
        val wizard = character(characterClass = WIZARD, level = 5).withSpellSlotsUsed(level = 1, used = 4)
            .withSpellSlotsUsed(level = 3, used = 2)

        val lowered = wizard.withClasses(listOf(ClassLevel(WIZARD, 1)))

        assertEquals(listOf(SpellSlots(level = 1, max = 2, used = 2)), lowered.spellcasting!!.slots)
    }

    @Test
    fun `spending and recovering pact slots`() {
        val warlock = character(characterClass = WARLOCK, level = 11)

        assertEquals(2, warlock.withPactSlotsUsed(2).spellcasting!!.pactMagic!!.used)
        assertEquals(1, warlock.withPactSlotsUsed(2).spellcasting!!.pactMagic!!.remaining)
        assertFailsWith<IllegalArgumentException> { warlock.withPactSlotsUsed(4) }
        assertFailsWith<IllegalArgumentException> { warlock.withPactSlotsUsed(-1) }
        assertFailsWith<IllegalArgumentException> { character(characterClass = WIZARD).withPactSlotsUsed(1) }
    }

    @Test
    fun `using and recovering mystic arcanum`() {
        val warlock = character(characterClass = WARLOCK, level = 13)

        val used = warlock.withMysticArcanumUsed(7, used = true)

        assertEquals(
            listOf(MysticArcanum(6, used = false), MysticArcanum(7, used = true)),
            used.spellcasting!!.mysticArcanum,
        )
        assertTrue(used.withMysticArcanumUsed(7, used = false).mysticArcanumUsed.isEmpty())
        assertFailsWith<IllegalArgumentException> { warlock.withMysticArcanumUsed(8, used = true) }
    }
}
