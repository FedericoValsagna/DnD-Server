package com.valsagnapps.dndapp.application.service

import com.valsagnapps.dndapp.application.port.inbound.UpdateMysticArcanumUseCase
import com.valsagnapps.dndapp.application.port.inbound.UpdatePactSlotsUseCase
import com.valsagnapps.dndapp.application.port.inbound.UpdateSpellSlotsUseCase
import com.valsagnapps.dndapp.application.port.outbound.CharacterRepository
import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.CharacterId
import com.valsagnapps.dndapp.domain.CharacterNotFoundException
import com.valsagnapps.dndapp.domain.withMysticArcanumUsed
import com.valsagnapps.dndapp.domain.withPactSlotsUsed
import com.valsagnapps.dndapp.domain.withSpellSlotsUsed

// Slots, Pact Magic y Mystic Arcanum gastados. Los máximos los calcula el dominio; acá se guardan los usados.
class SpellcastingService(private val characterRepository: CharacterRepository) :
    UpdateSpellSlotsUseCase,
    UpdatePactSlotsUseCase,
    UpdateMysticArcanumUseCase {
    override fun updateSpellSlotsUsed(id: CharacterId, level: Int, used: Int): Character =
        characterRepository.save(get(id).withSpellSlotsUsed(level, used))

    override fun updatePactSlotsUsed(id: CharacterId, used: Int): Character =
        characterRepository.save(get(id).withPactSlotsUsed(used))

    override fun updateMysticArcanumUsed(id: CharacterId, level: Int, used: Boolean): Character =
        characterRepository.save(get(id).withMysticArcanumUsed(level, used))

    private fun get(id: CharacterId): Character =
        characterRepository.findById(id) ?: throw CharacterNotFoundException(id)
}
