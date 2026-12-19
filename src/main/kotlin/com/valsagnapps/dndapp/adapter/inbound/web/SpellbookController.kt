package com.valsagnapps.dndapp.adapter.inbound.web

import com.valsagnapps.dndapp.application.port.inbound.AddSpellUseCase
import com.valsagnapps.dndapp.application.port.inbound.PrepareSpellUseCase
import com.valsagnapps.dndapp.application.port.inbound.RemoveSpellUseCase
import com.valsagnapps.dndapp.application.port.inbound.UpdateMysticArcanumSpellUseCase
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.CharacterId
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

// Spellbook: agregar (aprender, preparar o copiar al libro según la clase), preparar en el libro del Wizard, sacar y
// elegir el spell de un Mystic Arcanum. Una regla violada es 409 con `reason`; devuelven el personaje actualizado.
@RestController
@RequestMapping("/api/v1/characters/{id}")
class SpellbookController(
    private val addSpell: AddSpellUseCase,
    private val prepareSpell: PrepareSpellUseCase,
    private val removeSpell: RemoveSpellUseCase,
    private val updateMysticArcanumSpell: UpdateMysticArcanumSpellUseCase,
) {
    @PostMapping("/spells")
    fun addSpell(@PathVariable id: UUID, @Valid @RequestBody request: AddSpellRequest): CharacterResponse =
        CharacterResponse.from(
            addSpell.addSpell(CharacterId(id), request.characterClass, request.spellId, request.extra, request.note),
        )

    @PutMapping("/spells/{characterClass}/{spellId}/prepared")
    fun updatePrepared(
        @PathVariable id: UUID,
        @PathVariable characterClass: CharacterClass,
        @PathVariable spellId: String,
        @RequestBody request: UpdatePreparedRequest,
    ): CharacterResponse = CharacterResponse.from(
        prepareSpell.updatePrepared(CharacterId(id), characterClass, spellId, request.prepared),
    )

    @DeleteMapping("/spells/{characterClass}/{spellId}")
    fun removeSpell(
        @PathVariable id: UUID,
        @PathVariable characterClass: CharacterClass,
        @PathVariable spellId: String,
    ): CharacterResponse = CharacterResponse.from(removeSpell.removeSpell(CharacterId(id), characterClass, spellId))

    @PutMapping("/mystic-arcanum/{level}/spell")
    fun updateMysticArcanumSpell(
        @PathVariable id: UUID,
        @PathVariable level: Int,
        @RequestBody request: UpdateMysticArcanumSpellRequest,
    ): CharacterResponse = CharacterResponse.from(
        updateMysticArcanumSpell.updateMysticArcanumSpell(CharacterId(id), level, request.spellId),
    )
}
