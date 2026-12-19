package com.valsagnapps.dndapp.domain

import com.valsagnapps.dndapp.domain.CharacterClass.BARD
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
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CharacterSpellbookTest {
    private fun Character.book(characterClass: CharacterClass): Spellbook =
        spellcasting!!.classes.single { it.characterClass == characterClass }.spellbook

    private fun Character.ids(characterClass: CharacterClass): List<String> = book(characterClass).spells.map {
        it.spell.id
    }

    private fun Character.adding(characterClass: CharacterClass, vararg ids: String): Character =
        ids.fold(this) { character, id -> character.withSpellAdded(characterClass, id) }

    private fun violationOf(block: () -> Unit): SpellbookViolation =
        assertFailsWith<SpellbookRuleException> { block() }.violation

    private val sorcerer = character(characterClass = SORCERER, level = 1)
    private val cleric = character(characterClass = CLERIC, level = 1, abilityScores = abilityScores(wisdom = 14))
    private val wizard = character(characterClass = WIZARD, level = 3, abilityScores = abilityScores(intelligence = 16))

    @Test
    fun `each class has its kind of preparation`() {
        assertEquals(SpellPreparation.KNOWN, sorcerer.book(SORCERER).preparation)
        assertEquals(SpellPreparation.PREPARED, cleric.book(CLERIC).preparation)
        assertEquals(SpellPreparation.SPELLBOOK, wizard.book(WIZARD).preparation)
    }

    @ParameterizedTest
    @CsvSource(
        "BARD, 1, 2, 4",
        "BARD, 10, 4, 14",
        "SORCERER, 4, 5, 5",
        "WARLOCK, 20, 4, 15",
        "RANGER, 2, 0, 2",
        "RANGER, 20, 0, 11",
    )
    fun `known casters have cantrips and spells known by level`(
        characterClass: CharacterClass,
        level: Int,
        cantrips: Int,
        known: Int,
    ) {
        val book = character(characterClass = characterClass, level = level).book(characterClass)

        assertEquals(SpellCount(0, cantrips), book.cantrips)
        assertEquals(SpellCount(0, known), book.known)
        assertNull(book.prepared)
    }

    @Test
    fun `eldritch knight and arcane trickster use the third caster table`() {
        val knight = character(classes = listOf(ClassLevel(FIGHTER, 10, Subclass.ELDRITCH_KNIGHT))).book(FIGHTER)
        val trickster = character(classes = listOf(ClassLevel(ROGUE, 3, Subclass.ARCANE_TRICKSTER))).book(ROGUE)

        assertEquals(SpellCount(0, 3), knight.cantrips)
        assertEquals(SpellCount(0, 7), knight.known)
        // Mage Hand va aparte, siempre preparado.
        assertEquals(SpellCount(0, 2), trickster.cantrips)
        assertEquals(listOf("MAGE_HAND"), trickster.spells.map { it.spell.id })
    }

    @Test
    fun `preparing casters prepare their modifier plus their level`() {
        assertEquals(SpellCount(0, 3), cleric.book(CLERIC).prepared)
        assertNull(cleric.book(CLERIC).known)
        assertEquals(SpellCount(0, 6), wizard.book(WIZARD).prepared)
        assertEquals(SpellCount(0, null), wizard.book(WIZARD).known)
        val paladin = character(characterClass = PALADIN, level = 5, abilityScores = abilityScores(charisma = 16))
        assertEquals(SpellCount(0, 5), paladin.book(PALADIN).prepared)
        assertEquals(SpellCount(0, 0), paladin.book(PALADIN).cantrips)
    }

    @Test
    fun `prepared spells are at least one`() {
        val weak = character(characterClass = CLERIC, level = 1, abilityScores = abilityScores(wisdom = 3))

        assertEquals(1, weak.book(CLERIC).prepared!!.max)
    }

    @Test
    fun `the max spell level is that of the class on its own`() {
        val multiclass = character(classes = listOf(ClassLevel(WIZARD, 5), ClassLevel(CLERIC, 1)))

        assertEquals(3, multiclass.book(WIZARD).maxSpellLevel)
        assertEquals(1, multiclass.book(CLERIC).maxSpellLevel)
        assertEquals(5, character(characterClass = WARLOCK, level = 9).book(WARLOCK).maxSpellLevel)
    }

    @Test
    fun `a known caster learns spells and cantrips of its list`() {
        val learned = sorcerer.adding(SORCERER, "FIRE_BOLT", "MAGIC_MISSILE")

        val book = learned.book(SORCERER)
        assertEquals(listOf("FIRE_BOLT", "MAGIC_MISSILE"), book.spells.map { it.spell.id })
        assertTrue(book.spells.all { it.prepared && !it.alwaysPrepared && !it.extra })
        assertEquals(1, book.cantrips.count)
        assertEquals(1, book.known!!.count)
    }

    @Test
    fun `rejects a spell already added`() {
        val learned = sorcerer.adding(SORCERER, "MAGIC_MISSILE")

        assertEquals(
            SpellbookViolation.ALREADY_ADDED,
            violationOf {
                learned.withSpellAdded(SORCERER, "MAGIC_MISSILE")
            },
        )
    }

    @Test
    fun `rejects a spell above the max spell level`() {
        assertEquals(SpellbookViolation.LEVEL_TOO_HIGH, violationOf { sorcerer.withSpellAdded(SORCERER, "SHATTER") })
    }

    @Test
    fun `rejects a spell off the class list`() {
        assertEquals(
            SpellbookViolation.NOT_ON_CLASS_LIST,
            violationOf {
                sorcerer.withSpellAdded(SORCERER, "CURE_WOUNDS")
            },
        )
    }

    @Test
    fun `rejects cantrips and spells over the limit`() {
        val full = sorcerer.adding(SORCERER, "FIRE_BOLT", "LIGHT", "MAGE_HAND", "PRESTIDIGITATION", "SHIELD", "SLEEP")

        assertEquals(SpellbookViolation.CANTRIP_LIMIT, violationOf { full.withSpellAdded(SORCERER, "RAY_OF_FROST") })
        assertEquals(SpellbookViolation.KNOWN_LIMIT, violationOf { full.withSpellAdded(SORCERER, "MAGIC_MISSILE") })
    }

    @Test
    fun `an extra spell skips the rules and does not count`() {
        val withExtra = sorcerer.withSpellAdded(SORCERER, "CURE_WOUNDS", extra = true, note = "Ring")
            .withSpellAdded(SORCERER, "WISH", extra = true)

        val book = withExtra.book(SORCERER)
        assertEquals(SpellCount(0, 2), book.known)
        val cure = book.spells.first()
        assertTrue(cure.extra && cure.prepared)
        assertEquals("Ring", cure.note)
        assertEquals(
            SpellbookViolation.ALREADY_ADDED,
            violationOf { withExtra.withSpellAdded(SORCERER, "WISH", extra = true) },
        )
    }

    @Test
    fun `only extra spells have a note, of at most 100 characters`() {
        assertFailsWith<IllegalArgumentException> { CharacterSpell(SORCERER, "SHIELD", note = "Ring") }
        assertFailsWith<IllegalArgumentException> { CharacterSpell(SORCERER, "SHIELD", extra = true, note = " ") }
        assertFailsWith<IllegalArgumentException> {
            CharacterSpell(SORCERER, "SHIELD", extra = true, note = "x".repeat(101))
        }
    }

    @Test
    fun `a preparing caster prepares spells of its list up to the limit`() {
        val prepared = cleric.adding(CLERIC, "BLESS", "CURE_WOUNDS", "GUIDING_BOLT")

        assertEquals(SpellCount(3, 3), prepared.book(CLERIC).prepared)
        assertEquals(SpellbookViolation.PREPARED_LIMIT, violationOf { prepared.withSpellAdded(CLERIC, "SANCTUARY") })
        val unprepared = prepared.withSpellRemoved(CLERIC, "BLESS")
        assertEquals(listOf("CURE_WOUNDS", "GUIDING_BOLT"), unprepared.ids(CLERIC))
    }

    @Test
    fun `domain spells are always prepared, do not count and can not be added again`() {
        val life = character(classes = listOf(ClassLevel(CLERIC, 3, Subclass.LIFE)))

        val book = life.book(CLERIC)
        assertEquals(
            listOf("BLESS", "CURE_WOUNDS", "LESSER_RESTORATION", "SPIRITUAL_WEAPON"),
            book.spells.map { it.spell.id },
        )
        assertTrue(book.spells.all { it.alwaysPrepared && it.prepared })
        assertEquals(0, book.prepared!!.count)
        assertEquals(SpellbookViolation.ALREADY_ADDED, violationOf { life.withSpellAdded(CLERIC, "BLESS") })
        assertFailsWith<IllegalArgumentException> { life.withSpellRemoved(CLERIC, "BLESS") }
    }

    @Test
    fun `oath and circle spells come with their level and terrain`() {
        val vengeance = character(classes = listOf(ClassLevel(PALADIN, 5, Subclass.VENGEANCE)))
        val landWithoutTerrain = character(classes = listOf(ClassLevel(DRUID, 3, Subclass.LAND)))
        val coast = landWithoutTerrain.withLandTerrain(LandTerrain.COAST)

        assertEquals(listOf("BANE", "HUNTERS_MARK", "HOLD_PERSON", "MISTY_STEP"), vengeance.ids(PALADIN))
        assertEquals(emptyList(), landWithoutTerrain.ids(DRUID))
        assertEquals(listOf("MIRROR_IMAGE", "MISTY_STEP"), coast.ids(DRUID))
        // Bonus Cantrip del Circle of the Land.
        assertEquals(3, coast.book(DRUID).cantrips.max)
    }

    @Test
    fun `the light domain knows light on top of its cantrips`() {
        val light = character(classes = listOf(ClassLevel(CLERIC, 1, Subclass.LIGHT)))

        assertEquals(listOf("LIGHT", "BURNING_HANDS", "FAERIE_FIRE"), light.ids(CLERIC))
        assertEquals(SpellCount(0, 3), light.book(CLERIC).cantrips)
    }

    @Test
    fun `a warlock can choose spells of its patron expanded list`() {
        val fiend = character(classes = listOf(ClassLevel(WARLOCK, 1, Subclass.FIEND)))

        assertTrue("BURNING_HANDS" in fiend.book(WARLOCK).expandedSpells)
        assertEquals(listOf("BURNING_HANDS"), fiend.adding(WARLOCK, "BURNING_HANDS").ids(WARLOCK))
        assertEquals(
            SpellbookViolation.NOT_ON_CLASS_LIST,
            violationOf { character(characterClass = WARLOCK).withSpellAdded(WARLOCK, "BURNING_HANDS") },
        )
    }

    @Test
    fun `a wizard copies spells to its book unprepared and prepares them up to the limit`() {
        val copied = wizard.adding(WIZARD, "FIRE_BOLT", "MAGIC_MISSILE", "SHIELD")

        val book = copied.book(WIZARD)
        assertEquals(SpellCount(2, null), book.known)
        assertEquals(listOf(true, false, false), book.spells.map { it.prepared })
        val prepared = copied.withSpellPrepared(WIZARD, "SHIELD", true)
        assertEquals(SpellCount(1, 6), prepared.book(WIZARD).prepared)
        assertFalse(prepared.withSpellPrepared(WIZARD, "SHIELD", false).book(WIZARD).spells.last().prepared)
    }

    @Test
    fun `a wizard can not prepare more than its limit`() {
        val weak = character(characterClass = WIZARD, level = 1, abilityScores = abilityScores(intelligence = 8))
            .adding(WIZARD, "MAGIC_MISSILE", "SHIELD")
            .withSpellPrepared(WIZARD, "MAGIC_MISSILE", true)

        assertEquals(
            SpellbookViolation.PREPARED_LIMIT,
            violationOf { weak.withSpellPrepared(WIZARD, "SHIELD", true) },
        )
    }

    @Test
    fun `only leveled spells in a wizard book can be prepared`() {
        val copied = wizard.adding(WIZARD, "FIRE_BOLT")

        assertFailsWith<IllegalArgumentException> { copied.withSpellPrepared(WIZARD, "FIRE_BOLT", true) }
        assertFailsWith<IllegalArgumentException> { copied.withSpellPrepared(WIZARD, "SHIELD", true) }
        assertFailsWith<IllegalArgumentException> {
            cleric.adding(CLERIC, "BLESS").withSpellPrepared(CLERIC, "BLESS", true)
        }
    }

    @Test
    fun `magical secrets let a bard learn spells of any list that count as known`() {
        val bard = character(characterClass = BARD, level = 10)
        val secrets = bard.adding(BARD, "FIREBALL", "COUNTERSPELL")

        assertEquals(2, secrets.book(BARD).known!!.count)
        assertEquals(SpellbookViolation.NOT_ON_CLASS_LIST, violationOf { secrets.withSpellAdded(BARD, "FLY") })
        assertEquals(
            SpellbookViolation.NOT_ON_CLASS_LIST,
            violationOf { character(characterClass = BARD, level = 9).withSpellAdded(BARD, "FIREBALL") },
        )
    }

    @Test
    fun `additional magical secrets of the college of lore do not count as known`() {
        val lore = character(classes = listOf(ClassLevel(BARD, 6, Subclass.LORE)))
        val secrets = lore.adding(BARD, "FIREBALL", "COUNTERSPELL", "HEALING_WORD")

        assertEquals(1, secrets.book(BARD).known!!.count)
        assertEquals(SpellbookViolation.NOT_ON_CLASS_LIST, violationOf { secrets.withSpellAdded(BARD, "FLY") })
    }

    @Test
    fun `the nature domain learns a druid cantrip that does not count`() {
        val nature = character(classes = listOf(ClassLevel(CLERIC, 1, Subclass.NATURE)))
        val acolyte = nature.adding(CLERIC, "SHILLELAGH")

        assertEquals(0, acolyte.book(CLERIC).cantrips.count)
        assertEquals(SpellbookViolation.NOT_ON_CLASS_LIST, violationOf { acolyte.withSpellAdded(CLERIC, "DRUIDCRAFT") })
        assertEquals(SpellbookViolation.NOT_ON_CLASS_LIST, violationOf { nature.withSpellAdded(CLERIC, "FIRE_BOLT") })
    }

    @Test
    fun `an eldritch knight learns abjuration and evocation except at some levels`() {
        val knight = character(classes = listOf(ClassLevel(FIGHTER, 3, Subclass.ELDRITCH_KNIGHT)))
        val one = knight.adding(FIGHTER, "SLEEP")

        assertEquals(SpellbookViolation.SCHOOL_NOT_ALLOWED, violationOf { one.withSpellAdded(FIGHTER, "CHARM_PERSON") })
        assertEquals(listOf("SHIELD", "SLEEP"), one.adding(FIGHTER, "SHIELD").ids(FIGHTER))
        assertEquals(
            SpellbookViolation.NOT_ON_CLASS_LIST,
            violationOf {
                knight.withSpellAdded(FIGHTER, "CURE_WOUNDS")
            },
        )
    }

    @Test
    fun `a class without spellcasting can not add spells`() {
        assertFailsWith<IllegalArgumentException> { sorcerer.withSpellAdded(WIZARD, "SHIELD") }
        assertFailsWith<IllegalArgumentException> {
            character(characterClass = FIGHTER).withSpellAdded(FIGHTER, "SHIELD")
        }
        assertFailsWith<IllegalArgumentException> { sorcerer.withSpellAdded(SORCERER, "NOPE") }
        assertFailsWith<IllegalArgumentException> { sorcerer.withSpellRemoved(SORCERER, "SHIELD") }
    }

    @Test
    fun `losing levels keeps the spells over the limit`() {
        val learned = character(
            characterClass = SORCERER,
            level = 3,
        ).adding(SORCERER, "SHIELD", "SLEEP", "MAGIC_MISSILE")

        val lower = learned.withClasses(listOf(ClassLevel(SORCERER, 1)))

        assertEquals(SpellCount(3, 2), lower.book(SORCERER).known)
        assertEquals(SpellbookViolation.KNOWN_LIMIT, violationOf { lower.withSpellAdded(SORCERER, "CHARM_PERSON") })
    }

    @Test
    fun `kept spells drop classes that no longer cast and unknown spells`() {
        val character = character(
            classes = listOf(ClassLevel(SORCERER, 1), ClassLevel(FIGHTER, 1)),
            spells = listOf(
                CharacterSpell(SORCERER, "SHIELD"),
                CharacterSpell(SORCERER, "GONE"),
                CharacterSpell(FIGHTER, "SHIELD"),
                CharacterSpell(RANGER, "CURE_WOUNDS"),
            ),
        )

        assertEquals(listOf(CharacterSpell(SORCERER, "SHIELD")), character.keptSpells)
        assertEquals(listOf("SHIELD"), character.ids(SORCERER))
    }

    @Test
    fun `a spell can not be added twice to the same class in the model`() {
        assertFailsWith<IllegalArgumentException> {
            character(characterClass = SORCERER, spells = List(2) { CharacterSpell(SORCERER, "SHIELD") })
        }
    }

    @Test
    fun `a warlock chooses the spell of each mystic arcanum`() {
        val warlock = character(characterClass = WARLOCK, level = 11)

        val chosen = warlock.withMysticArcanumSpell(6, "MASS_SUGGESTION")

        assertEquals("MASS_SUGGESTION", chosen.spellcasting!!.mysticArcanum.single().spell!!.id)
        assertNull(chosen.withMysticArcanumSpell(6, null).spellcasting!!.mysticArcanum.single().spell)
        assertFailsWith<IllegalArgumentException> { warlock.withMysticArcanumSpell(7, "FINGER_OF_DEATH") }
        assertFailsWith<IllegalArgumentException> { warlock.withMysticArcanumSpell(6, "FINGER_OF_DEATH") }
        assertFailsWith<IllegalArgumentException> { warlock.withMysticArcanumSpell(6, "NOPE") }
        assertEquals(SpellbookViolation.NOT_ON_CLASS_LIST, violationOf { warlock.withMysticArcanumSpell(6, "HEAL") })
    }
}
