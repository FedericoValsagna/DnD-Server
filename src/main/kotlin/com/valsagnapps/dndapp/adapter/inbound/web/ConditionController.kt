package com.valsagnapps.dndapp.adapter.inbound.web

import com.valsagnapps.dndapp.application.port.inbound.UpdateExhaustionUseCase
import com.valsagnapps.dndapp.application.port.inbound.UpdateInspirationUseCase
import com.valsagnapps.dndapp.domain.CharacterId
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

// Exhaustion e inspiration del personaje. Devuelven el personaje con los efectos ya calculados.
@RestController
@RequestMapping("/api/v1/characters/{id}")
class ConditionController(
    private val updateExhaustion: UpdateExhaustionUseCase,
    private val updateInspiration: UpdateInspirationUseCase,
) {
    @PutMapping("/exhaustion")
    fun updateExhaustion(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateExhaustionRequest,
    ): CharacterResponse =
        CharacterResponse.from(updateExhaustion.updateExhaustion(CharacterId(id), request.exhaustion))

    @PutMapping("/inspiration")
    fun updateInspiration(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateInspirationRequest,
    ): CharacterResponse =
        CharacterResponse.from(updateInspiration.updateInspiration(CharacterId(id), request.inspiration))
}
