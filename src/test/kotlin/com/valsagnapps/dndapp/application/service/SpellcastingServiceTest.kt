package com.valsagnapps.dndapp.application.service

import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.CharacterId
import com.valsagnapps.dndapp.domain.CharacterNotFoundException
import com.valsagnapps.dndapp.domain.character
import com.valsagnapps.dndapp.domain.spellcasting
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SpellcastingServiceTest {
    private val repository = InMemoryCharacterRepository()
    private val service = SpellcastingService(repository)

    @Test
    fun `used spell slots are saved`() {
        val wizard = repository.save(character(characterClass = CharacterClass.WIZARD, level = 5))

        val updated = service.updateSpellSlotsUsed(wizard.id, level = 3, used = 1)

        assertEquals(1, updated.spellcasting!!.slots[2].used)
        assertEquals(updated, repository.findById(wizard.id))
    }

    @Test
    fun `used pact slots and mystic arcanum are saved`() {
        val warlock = repository.save(character(characterClass = CharacterClass.WARLOCK, level = 11))

        service.updatePactSlotsUsed(warlock.id, used = 2)
        val updated = service.updateMysticArcanumUsed(warlock.id, level = 6, used = true)

        assertEquals(2, updated.pactSlotsUsed)
        assertEquals(setOf(6), updated.mysticArcanumUsed)
        assertEquals(updated, repository.findById(warlock.id))
    }

    @Test
    fun `invalid slots leave the character as it was`() {
        val wizard = repository.save(character(characterClass = CharacterClass.WIZARD, level = 1))

        assertFailsWith<IllegalArgumentException> { service.updateSpellSlotsUsed(wizard.id, level = 1, used = 3) }
        assertFailsWith<IllegalArgumentException> { service.updatePactSlotsUsed(wizard.id, used = 1) }
        assertEquals(wizard, repository.findById(wizard.id))
    }

    @Test
    fun `fails when the character does not exist`() {
        val id = CharacterId.new()

        assertFailsWith<CharacterNotFoundException> { service.updateSpellSlotsUsed(id, level = 1, used = 1) }
        assertFailsWith<CharacterNotFoundException> { service.updatePactSlotsUsed(id, used = 1) }
        assertFailsWith<CharacterNotFoundException> { service.updateMysticArcanumUsed(id, level = 6, used = true) }
    }
}
