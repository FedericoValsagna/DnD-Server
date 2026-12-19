package com.valsagnapps.dndapp.application.service

import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.CharacterId
import com.valsagnapps.dndapp.domain.CharacterNotFoundException
import com.valsagnapps.dndapp.domain.CharacterSpell
import com.valsagnapps.dndapp.domain.SpellNotFoundException
import com.valsagnapps.dndapp.domain.SpellbookRuleException
import com.valsagnapps.dndapp.domain.SpellbookViolation
import com.valsagnapps.dndapp.domain.abilityScores
import com.valsagnapps.dndapp.domain.character
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SpellbookServiceTest {
    private val repository = InMemoryCharacterRepository()
    private val service = SpellbookService(repository)

    private val wizard
        get() = repository.save(
            character(
                characterClass = CharacterClass.WIZARD,
                level = 3,
                abilityScores = abilityScores(intelligence = 16),
            ),
        )

    @Test
    fun `adds, prepares and removes spells`() {
        val id = wizard.id

        service.addSpell(id, CharacterClass.WIZARD, "SHIELD", extra = false, note = null)
        service.addSpell(id, CharacterClass.WIZARD, "CURE_WOUNDS", extra = true, note = "Scroll")
        val prepared = service.updatePrepared(id, CharacterClass.WIZARD, "SHIELD", prepared = true)

        assertEquals(
            listOf(
                CharacterSpell(CharacterClass.WIZARD, "SHIELD", prepared = true),
                CharacterSpell(CharacterClass.WIZARD, "CURE_WOUNDS", prepared = true, extra = true, note = "Scroll"),
            ),
            prepared.spells,
        )
        val removed = service.removeSpell(id, CharacterClass.WIZARD, "CURE_WOUNDS")
        assertEquals(listOf("SHIELD"), removed.spells.map { it.spellId })
        assertEquals(removed, repository.findById(id))
    }

    @Test
    fun `chooses the spell of a mystic arcanum`() {
        val warlock = repository.save(character(characterClass = CharacterClass.WARLOCK, level = 11))

        val chosen = service.updateMysticArcanumSpell(warlock.id, 6, "MASS_SUGGESTION")

        assertEquals(mapOf(6 to "MASS_SUGGESTION"), chosen.mysticArcanumSpells)
        assertEquals(emptyMap(), service.updateMysticArcanumSpell(warlock.id, 6, null).mysticArcanumSpells)
    }

    @Test
    fun `unknown spells and characters are not found`() {
        val id = wizard.id

        assertFailsWith<SpellNotFoundException> { service.addSpell(id, CharacterClass.WIZARD, "NOPE", false, null) }
        assertFailsWith<SpellNotFoundException> { service.updateMysticArcanumSpell(id, 6, "NOPE") }
        assertFailsWith<CharacterNotFoundException> {
            service.removeSpell(CharacterId.new(), CharacterClass.WIZARD, "SHIELD")
        }
    }

    @Test
    fun `a broken rule leaves the character as it was`() {
        val saved = wizard

        val error = assertFailsWith<SpellbookRuleException> {
            service.addSpell(saved.id, CharacterClass.WIZARD, "FIREBALL", extra = false, note = null)
        }

        assertEquals(SpellbookViolation.LEVEL_TOO_HIGH, error.violation)
        assertEquals(saved, repository.findById(saved.id))
    }
}
