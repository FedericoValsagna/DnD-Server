package com.valsagnapps.dndapp.application.service

import com.valsagnapps.dndapp.application.port.inbound.AddSpellUseCase
import com.valsagnapps.dndapp.application.port.inbound.PrepareSpellUseCase
import com.valsagnapps.dndapp.application.port.inbound.RemoveSpellUseCase
import com.valsagnapps.dndapp.application.port.inbound.UpdateMysticArcanumSpellUseCase
import com.valsagnapps.dndapp.application.port.outbound.CharacterRepository
import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.CharacterId
import com.valsagnapps.dndapp.domain.CharacterNotFoundException
import com.valsagnapps.dndapp.domain.SpellNotFoundException
import com.valsagnapps.dndapp.domain.spells.SpellCatalog
import com.valsagnapps.dndapp.domain.withMysticArcanumSpell
import com.valsagnapps.dndapp.domain.withSpellAdded
import com.valsagnapps.dndapp.domain.withSpellPrepared
import com.valsagnapps.dndapp.domain.withSpellRemoved

// Spells conocidos, preparados y del libro, y el spell de cada Mystic Arcanum. Las reglas las valida el dominio.
class SpellbookService(private val characterRepository: CharacterRepository) :
    AddSpellUseCase,
    PrepareSpellUseCase,
    RemoveSpellUseCase,
    UpdateMysticArcanumSpellUseCase {
    override fun addSpell(
        id: CharacterId,
        characterClass: CharacterClass,
        spellId: String,
        extra: Boolean,
        note: String?,
    ): Character {
        val character = get(id)
        requireSpell(spellId)
        return characterRepository.save(character.withSpellAdded(characterClass, spellId, extra, note))
    }

    override fun updatePrepared(
        id: CharacterId,
        characterClass: CharacterClass,
        spellId: String,
        prepared: Boolean,
    ): Character = characterRepository.save(get(id).withSpellPrepared(characterClass, spellId, prepared))

    override fun removeSpell(id: CharacterId, characterClass: CharacterClass, spellId: String): Character =
        characterRepository.save(get(id).withSpellRemoved(characterClass, spellId))

    override fun updateMysticArcanumSpell(id: CharacterId, level: Int, spellId: String?): Character {
        val character = get(id)
        spellId?.let(::requireSpell)
        return characterRepository.save(character.withMysticArcanumSpell(level, spellId))
    }

    private fun requireSpell(spellId: String) {
        if (SpellCatalog.find(spellId) == null) throw SpellNotFoundException(spellId)
    }

    private fun get(id: CharacterId): Character =
        characterRepository.findById(id) ?: throw CharacterNotFoundException(id)
}
