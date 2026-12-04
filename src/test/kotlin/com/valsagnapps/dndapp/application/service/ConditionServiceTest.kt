package com.valsagnapps.dndapp.application.service

import com.valsagnapps.dndapp.domain.CharacterId
import com.valsagnapps.dndapp.domain.CharacterNotFoundException
import com.valsagnapps.dndapp.domain.character
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ConditionServiceTest {
    private val repository = InMemoryCharacterRepository()
    private val service = ConditionService(repository)

    @Test
    fun `exhaustion is saved with its effects`() {
        val character = repository.save(character(maxHitPoints = 40))

        val exhausted = service.updateExhaustion(character.id, 4)

        assertEquals(4, exhausted.exhaustion)
        assertEquals(20, exhausted.hitPoints.current)
        assertEquals(exhausted, repository.findById(character.id))
    }

    @Test
    fun `an invalid exhaustion leaves the character as it was`() {
        val character = repository.save(character(exhaustion = 2))

        assertFailsWith<IllegalArgumentException> { service.updateExhaustion(character.id, 7) }
        assertEquals(character, repository.findById(character.id))
    }

    @Test
    fun `inspiration is saved and can be used`() {
        val character = repository.save(character())

        assertTrue(service.updateInspiration(character.id, true).inspiration)
        assertFalse(service.updateInspiration(character.id, false).inspiration)
        assertFalse(repository.findById(character.id)!!.inspiration)
    }

    @Test
    fun `fails when the character does not exist`() {
        assertFailsWith<CharacterNotFoundException> { service.updateExhaustion(CharacterId.new(), 1) }
        assertFailsWith<CharacterNotFoundException> { service.updateInspiration(CharacterId.new(), true) }
    }
}
