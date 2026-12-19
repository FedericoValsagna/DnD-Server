package com.valsagnapps.dndapp.adapter.outbound.persistence

import com.valsagnapps.dndapp.TestcontainersConfiguration
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.CharacterId
import com.valsagnapps.dndapp.domain.ClassLevel
import com.valsagnapps.dndapp.domain.DeathSaves
import com.valsagnapps.dndapp.domain.HitPoints
import com.valsagnapps.dndapp.domain.LandTerrain
import com.valsagnapps.dndapp.domain.Proficiency
import com.valsagnapps.dndapp.domain.Resource
import com.valsagnapps.dndapp.domain.Skill
import com.valsagnapps.dndapp.domain.SkillProficiencies
import com.valsagnapps.dndapp.domain.Subclass
import com.valsagnapps.dndapp.domain.abilityScores
import com.valsagnapps.dndapp.domain.character
import com.valsagnapps.dndapp.domain.withMysticArcanumSpell
import com.valsagnapps.dndapp.domain.withMysticArcanumUsed
import com.valsagnapps.dndapp.domain.withPactSlotsUsed
import com.valsagnapps.dndapp.domain.withSpellAdded
import com.valsagnapps.dndapp.domain.withSpellPrepared
import com.valsagnapps.dndapp.domain.withSpellRemoved
import com.valsagnapps.dndapp.domain.withSpellSlotsUsed
import jakarta.persistence.EntityManager
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.context.annotation.Import
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration::class, CharacterPersistenceAdapter::class)
class CharacterPersistenceAdapterTest {
    @Autowired
    lateinit var adapter: CharacterPersistenceAdapter

    @Autowired
    lateinit var entityManager: EntityManager

    @Test
    fun `saves and loads a character`() {
        val character = character(
            name = "Ember",
            level = 7,
            characterClass = CharacterClass.MONK,
            maxHitPoints = 52,
            abilityScores = abilityScores(
                strength = 8,
                dexterity = 18,
                constitution = 12,
                intelligence = 14,
                wisdom = 16,
                charisma = 9,
            ),
        )

        adapter.save(character)

        assertEquals(character, adapter.findById(character.id))
    }

    @Test
    fun `saves and loads the combat state`() {
        val character = character(
            maxHitPoints = 30,
            hitPoints = HitPoints(
                max = 30,
                current = 0,
                temporary = 4,
                deathSaves = DeathSaves(successes = 2, failures = 1),
            ),
            armorClassOverride = 18,
            baseSpeed = 25,
        )

        adapter.save(character)
        entityManager.flush()
        entityManager.clear()

        assertEquals(character, adapter.findById(character.id))
    }

    @Test
    fun `saves and loads exhaustion and inspiration`() {
        val character = character(
            hitPoints = HitPoints(max = 30, current = 12, maxHalved = true),
            exhaustion = 4,
            inspiration = true,
        )

        adapter.save(character)
        entityManager.flush()
        entityManager.clear()

        assertEquals(character, adapter.findById(character.id))
    }

    @Test
    fun `saves and loads used resources`() {
        val character = character(characterClass = CharacterClass.MONK, level = 5)
            .withResourceUsed(Resource.KI, 3)

        adapter.save(character)

        assertEquals(character, adapter.findById(character.id))
    }

    @Test
    fun `replaces used resources and drops the ones the character no longer has`() {
        val monk = character(
            classes = listOf(ClassLevel(CharacterClass.MONK, 5), ClassLevel(CharacterClass.FIGHTER, 2)),
        )
            .withResourceUsed(Resource.KI, 3)
            .withResourceUsed(Resource.ACTION_SURGE, 1)
        adapter.save(monk)
        entityManager.flush()
        entityManager.clear()

        adapter.save(monk.withClasses(listOf(ClassLevel(CharacterClass.MONK, 5))).withResourceUsed(Resource.KI, 0))
        entityManager.flush()
        entityManager.clear()

        assertEquals(emptyMap(), adapter.findById(monk.id)?.resourcesUsed)
    }

    @Test
    fun `saves and loads used hit dice`() {
        val character = character(
            classes = listOf(ClassLevel(CharacterClass.FIGHTER, 3), ClassLevel(CharacterClass.WIZARD, 2)),
            hitDiceUsed = mapOf(10 to 2, 6 to 1),
        )

        adapter.save(character)

        assertEquals(character, adapter.findById(character.id))
    }

    @Test
    fun `replaces used hit dice and drops the dice the character no longer has`() {
        val character = character(
            classes = listOf(ClassLevel(CharacterClass.FIGHTER, 3), ClassLevel(CharacterClass.WIZARD, 2)),
            hitDiceUsed = mapOf(10 to 2, 6 to 1),
        )
        adapter.save(character)
        entityManager.flush()
        entityManager.clear()

        adapter.save(character.withClasses(listOf(ClassLevel(CharacterClass.FIGHTER, 1))))
        entityManager.flush()
        entityManager.clear()

        assertEquals(mapOf(10 to 1), adapter.findById(character.id)?.hitDiceUsed)
    }

    @Test
    fun `saves and loads used spell slots, pact slots and mystic arcanum`() {
        val character = character(
            classes = listOf(ClassLevel(CharacterClass.SORCERER, 5), ClassLevel(CharacterClass.WARLOCK, 11)),
        )
            .withSpellSlotsUsed(level = 1, used = 3)
            .withSpellSlotsUsed(level = 3, used = 1)
            .withPactSlotsUsed(2)
            .withMysticArcanumUsed(6, used = true)

        adapter.save(character)
        entityManager.flush()
        entityManager.clear()

        assertEquals(character, adapter.findById(character.id))
    }

    @Test
    fun `drops used slots the character no longer has`() {
        val character = character(
            classes = listOf(ClassLevel(CharacterClass.WIZARD, 5), ClassLevel(CharacterClass.WARLOCK, 11)),
        )
            .withSpellSlotsUsed(level = 1, used = 4)
            .withSpellSlotsUsed(level = 3, used = 2)
            .withPactSlotsUsed(3)
            .withMysticArcanumUsed(6, used = true)
        adapter.save(character)
        entityManager.flush()
        entityManager.clear()

        adapter.save(
            character.withClasses(listOf(ClassLevel(CharacterClass.WIZARD, 1), ClassLevel(CharacterClass.WARLOCK, 1))),
        )
        entityManager.flush()
        entityManager.clear()

        val loaded = adapter.findById(character.id)!!
        assertEquals(mapOf(1 to 2), loaded.spellSlotsUsed)
        assertEquals(1, loaded.pactSlotsUsed)
        assertEquals(emptySet(), loaded.mysticArcanumUsed)
    }

    @Test
    fun `saves and loads the spellbook, the mystic arcanum spells and the land terrain`() {
        val character = character(
            classes = listOf(
                ClassLevel(CharacterClass.WIZARD, 3),
                ClassLevel(CharacterClass.WARLOCK, 11),
                ClassLevel(CharacterClass.DRUID, 3, Subclass.LAND, LandTerrain.SWAMP),
            ),
            abilityScores = abilityScores(intelligence = 16),
        )
            .withSpellAdded(CharacterClass.WIZARD, "SHIELD")
            .withSpellAdded(CharacterClass.WIZARD, "FIRE_BOLT")
            .withSpellPrepared(CharacterClass.WIZARD, "SHIELD", true)
            .withSpellAdded(CharacterClass.WARLOCK, "CURE_WOUNDS", extra = true, note = "Ring of healing")
            .withMysticArcanumSpell(6, "MASS_SUGGESTION")

        adapter.save(character)
        entityManager.flush()
        entityManager.clear()

        assertEquals(character, adapter.findById(character.id))
    }

    @Test
    fun `removes a spell from the middle of the list`() {
        val character = character(characterClass = CharacterClass.SORCERER, level = 5)
            .withSpellAdded(CharacterClass.SORCERER, "SHIELD")
            .withSpellAdded(CharacterClass.SORCERER, "SLEEP")
            .withSpellAdded(CharacterClass.SORCERER, "MAGIC_MISSILE")
        adapter.save(character)
        entityManager.flush()
        entityManager.clear()

        val updated = adapter.findById(character.id)!!.withSpellRemoved(CharacterClass.SORCERER, "SHIELD")
        adapter.save(updated)
        entityManager.flush()
        entityManager.clear()

        assertEquals(listOf("SLEEP", "MAGIC_MISSILE"), adapter.findById(character.id)?.spells?.map { it.spellId })
    }

    @Test
    fun `drops spells of classes that no longer cast and mystic arcanum it no longer has`() {
        val character = character(classes = listOf(ClassLevel(CharacterClass.WARLOCK, 11)))
            .withSpellAdded(CharacterClass.WARLOCK, "HEX")
            .withMysticArcanumSpell(6, "MASS_SUGGESTION")
        adapter.save(character)
        entityManager.flush()
        entityManager.clear()

        adapter.save(character.withClasses(listOf(ClassLevel(CharacterClass.WARLOCK, 5))))
        adapter.save(adapter.findById(character.id)!!.withClasses(listOf(ClassLevel(CharacterClass.FIGHTER, 5))))
        entityManager.flush()
        entityManager.clear()

        val loaded = adapter.findById(character.id)!!
        assertEquals(emptyList(), loaded.spells)
        assertEquals(emptyMap(), loaded.mysticArcanumSpells)
    }

    @Test
    fun `finds all characters`() {
        val characters = listOf(character(name = "Lidda"), character(name = "Krusk"))
        characters.forEach { adapter.save(it) }

        assertTrue(adapter.findAll().containsAll(characters))
    }

    @Test
    fun `returns null when the character does not exist`() {
        assertNull(adapter.findById(CharacterId.new()))
    }

    @Test
    fun `saves and loads skill proficiencies`() {
        val character = character(
            skills = mapOf(Skill.STEALTH to Proficiency.EXPERTISE, Skill.PERCEPTION to Proficiency.PROFICIENT),
        )

        adapter.save(character)
        entityManager.flush()
        entityManager.clear()

        assertEquals(character, adapter.findById(character.id))
    }

    @Test
    fun `replaces skill proficiencies when saving an existing character`() {
        val character = character(skills = mapOf(Skill.STEALTH to Proficiency.PROFICIENT))
        adapter.save(character)
        entityManager.flush()
        entityManager.clear()

        val updated = character.copy(
            skillProficiencies = SkillProficiencies.of(mapOf(Skill.ARCANA to Proficiency.EXPERTISE)),
        )
        adapter.save(updated)
        entityManager.flush()
        entityManager.clear()

        assertEquals(updated, adapter.findById(character.id))
        assertEquals(updated, adapter.findAll().single { it.id == character.id })
    }

    @Test
    fun `saves and loads classes in order`() {
        val character = character(
            classes = listOf(
                ClassLevel(CharacterClass.WIZARD, 3),
                ClassLevel(CharacterClass.FIGHTER, 2),
                ClassLevel(CharacterClass.CLERIC, 1),
            ),
        )

        adapter.save(character)
        entityManager.flush()
        entityManager.clear()

        assertEquals(character, adapter.findById(character.id))
    }

    @Test
    fun `replaces classes and hit points when saving an existing character`() {
        val character = character(
            classes = listOf(ClassLevel(CharacterClass.FIGHTER, 4), ClassLevel(CharacterClass.ROGUE, 2)),
        )
        adapter.save(character)
        entityManager.flush()
        entityManager.clear()

        val updated = character.copy(classes = listOf(ClassLevel(CharacterClass.RANGER, 5))).withMaxHitPoints(42)
        adapter.save(updated)
        entityManager.flush()
        entityManager.clear()

        assertEquals(updated, adapter.findById(character.id))
    }

    @Test
    fun `saves and loads subclasses`() {
        val character = character(
            classes = listOf(ClassLevel(CharacterClass.CLERIC, 5, Subclass.LIFE), ClassLevel(CharacterClass.WIZARD, 1)),
        )

        adapter.save(character)
        entityManager.flush()
        entityManager.clear()

        assertEquals(character, adapter.findById(character.id))
    }

    @Test
    fun `removes the subclass when saving an existing character without it`() {
        val character = character(classes = listOf(ClassLevel(CharacterClass.FIGHTER, 3, Subclass.CHAMPION)))
        adapter.save(character)
        entityManager.flush()
        entityManager.clear()

        val updated = character.withSubclass(CharacterClass.FIGHTER, null)
        adapter.save(updated)
        entityManager.flush()
        entityManager.clear()

        assertEquals(updated, adapter.findById(character.id))
    }

    @Test
    fun `deletes a character with its skills and classes`() {
        val deleted = character(
            name = "Mialee",
            skills = mapOf(Skill.ARCANA to Proficiency.PROFICIENT),
            classes = listOf(
                ClassLevel(CharacterClass.WIZARD, 3, Subclass.EVOCATION),
                ClassLevel(CharacterClass.ROGUE, 1),
            ),
        )
        val kept = character(name = "Tordek")
        adapter.save(deleted)
        adapter.save(kept)
        entityManager.flush()
        entityManager.clear()
        assertEquals(1, countRows("character_skills", deleted.id))
        assertEquals(2, countRows("character_classes", deleted.id))

        adapter.delete(deleted.id)
        entityManager.flush()
        entityManager.clear()

        assertNull(adapter.findById(deleted.id))
        assertEquals(kept, adapter.findById(kept.id))
        assertEquals(0, countRows("character_skills", deleted.id))
        assertEquals(0, countRows("character_classes", deleted.id))
    }

    private fun countRows(table: String, id: CharacterId): Int =
        entityManager.createNativeQuery("SELECT COUNT(*) FROM $table WHERE character_id = :id")
            .setParameter("id", id.value)
            .singleResult.let { (it as Number).toInt() }
}
