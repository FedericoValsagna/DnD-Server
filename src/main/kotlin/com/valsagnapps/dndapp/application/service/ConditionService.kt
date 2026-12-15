package com.valsagnapps.dndapp.application.service

import com.valsagnapps.dndapp.application.port.inbound.UpdateExhaustionUseCase
import com.valsagnapps.dndapp.application.port.inbound.UpdateInspirationUseCase
import com.valsagnapps.dndapp.application.port.outbound.CharacterRepository
import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.CharacterId
import com.valsagnapps.dndapp.domain.CharacterNotFoundException
import com.valsagnapps.dndapp.domain.withExhaustion

// Exhaustion e inspiration: los marca el jugador. Los efectos de la exhaustion viven en el dominio.
class ConditionService(private val characterRepository: CharacterRepository) :
    UpdateExhaustionUseCase,
    UpdateInspirationUseCase {
    override fun updateExhaustion(id: CharacterId, exhaustion: Int): Character =
        characterRepository.save(get(id).withExhaustion(exhaustion))

    override fun updateInspiration(id: CharacterId, inspiration: Boolean): Character =
        characterRepository.save(get(id).copy(inspiration = inspiration))

    private fun get(id: CharacterId): Character =
        characterRepository.findById(id) ?: throw CharacterNotFoundException(id)
}
