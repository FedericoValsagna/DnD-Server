package com.valsagnapps.dndapp.adapter.inbound.web

import com.valsagnapps.dndapp.application.port.inbound.UpdateMysticArcanumUseCase
import com.valsagnapps.dndapp.application.port.inbound.UpdatePactSlotsUseCase
import com.valsagnapps.dndapp.application.port.inbound.UpdateSpellSlotsUseCase
import com.valsagnapps.dndapp.domain.CharacterId
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

// Slots gastados: se manda cuántos lleva usados después de gastar o recuperar (0 los recupera todos). Un nivel que el
// personaje no tiene, o más usados que el máximo, es 400. Devuelven el personaje actualizado.
@RestController
@RequestMapping("/api/v1/characters/{id}")
class SpellcastingController(
    private val updateSpellSlots: UpdateSpellSlotsUseCase,
    private val updatePactSlots: UpdatePactSlotsUseCase,
    private val updateMysticArcanum: UpdateMysticArcanumUseCase,
) {
    @PutMapping("/spell-slots/{level}")
    fun updateSpellSlots(
        @PathVariable id: UUID,
        @PathVariable level: Int,
        @Valid @RequestBody request: UpdateSlotsUsedRequest,
    ): CharacterResponse =
        CharacterResponse.from(updateSpellSlots.updateSpellSlotsUsed(CharacterId(id), level, request.used))

    @PutMapping("/pact-slots")
    fun updatePactSlots(
        @PathVariable id: UUID,
        @Valid @RequestBody request: UpdateSlotsUsedRequest,
    ): CharacterResponse = CharacterResponse.from(updatePactSlots.updatePactSlotsUsed(CharacterId(id), request.used))

    @PutMapping("/mystic-arcanum/{level}")
    fun updateMysticArcanum(
        @PathVariable id: UUID,
        @PathVariable level: Int,
        @Valid @RequestBody request: UpdateMysticArcanumRequest,
    ): CharacterResponse = CharacterResponse.from(
        updateMysticArcanum.updateMysticArcanumUsed(CharacterId(id), level, request.used),
    )
}
