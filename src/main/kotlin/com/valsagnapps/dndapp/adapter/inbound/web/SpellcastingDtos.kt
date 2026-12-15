package com.valsagnapps.dndapp.adapter.inbound.web

import com.fasterxml.jackson.annotation.JsonProperty
import com.valsagnapps.dndapp.domain.Ability
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.Resource
import com.valsagnapps.dndapp.domain.Spellcasting
import jakarta.validation.constraints.Min

data class UpdateSlotsUsedRequest(@field:Min(0) val used: Int)

data class UpdateMysticArcanumRequest(val used: Boolean)

// null en el personaje si ninguna clase lanza spells: la app no muestra Spells ni Slots.
data class SpellcastingResponse(
    // Una por clase lanzadora (con multiclase el atributo puede cambiar), en el orden de las clases.
    val classes: List<SpellcastingClassResponse>,
    // Solo los niveles que tiene, de 1 en adelante.
    val slots: List<SpellSlotsResponse>,
    val pactMagic: PactMagicResponse?,
    val mysticArcanum: List<MysticArcanumResponse>,
    // Recursos que recuperan slots (están en `resources` del personaje): se muestran en Slots.
    val recoveryResources: List<Resource>,
) {
    companion object {
        fun from(spellcasting: Spellcasting) = SpellcastingResponse(
            classes = spellcasting.classes.map {
                SpellcastingClassResponse(it.characterClass, it.ability, it.spellSaveDc, it.spellAttackBonus)
            },
            slots = spellcasting.slots.map { SpellSlotsResponse(it.level, it.max, it.used) },
            pactMagic = spellcasting.pactMagic?.let { PactMagicResponse(it.slotLevel, it.max, it.used) },
            mysticArcanum = spellcasting.mysticArcanum.map { MysticArcanumResponse(it.level, it.used) },
            recoveryResources = spellcasting.recoveryResources,
        )
    }
}

data class SpellcastingClassResponse(
    @get:JsonProperty("class")
    val characterClass: CharacterClass,
    val ability: Ability,
    val spellSaveDc: Int,
    val spellAttackBonus: Int,
)

data class SpellSlotsResponse(val level: Int, val max: Int, val used: Int)

data class PactMagicResponse(val slotLevel: Int, val max: Int, val used: Int)

data class MysticArcanumResponse(val level: Int, val used: Boolean)
