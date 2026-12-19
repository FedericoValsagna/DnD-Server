package com.valsagnapps.dndapp.adapter.inbound.web

import com.fasterxml.jackson.annotation.JsonProperty
import com.valsagnapps.dndapp.domain.Ability
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.Resource
import com.valsagnapps.dndapp.domain.SpellCount
import com.valsagnapps.dndapp.domain.SpellPreparation
import com.valsagnapps.dndapp.domain.Spellbook
import com.valsagnapps.dndapp.domain.SpellbookEntry
import com.valsagnapps.dndapp.domain.Spellcasting
import com.valsagnapps.dndapp.domain.SpellcastingClass
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class UpdateSlotsUsedRequest(@field:Min(0) val used: Int)

data class UpdateMysticArcanumRequest(val used: Boolean)

// `extra` agrega el spell sin validar las reglas (un ítem, un feat sin modelar), con una nota opcional.
data class AddSpellRequest(
    @get:JsonProperty("class")
    val characterClass: CharacterClass,
    @field:NotBlank val spellId: String,
    val extra: Boolean = false,
    @field:Size(max = 100) val note: String? = null,
)

data class UpdatePreparedRequest(val prepared: Boolean)

data class UpdateMysticArcanumSpellRequest(val spellId: String? = null)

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
            classes = spellcasting.classes.map { SpellcastingClassResponse.from(it) },
            slots = spellcasting.slots.map { SpellSlotsResponse(it.level, it.max, it.used) },
            pactMagic = spellcasting.pactMagic?.let { PactMagicResponse(it.slotLevel, it.max, it.used) },
            mysticArcanum = spellcasting.mysticArcanum.map {
                MysticArcanumResponse(it.level, it.used, it.spell?.id, it.spell?.name)
            },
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
    // KNOWN (conoce sus spells), PREPARED (prepara de toda su lista) o SPELLBOOK (prepara de su libro: Wizard).
    val preparation: SpellPreparation,
    // Nivel de spell más alto que puede aprender o preparar, con la clase sola (0: solo cantrips).
    val maxSpellLevel: Int,
    val cantrips: SpellCountResponse,
    // KNOWN: conocidos, con máximo. SPELLBOOK: spells en el libro, sin máximo. PREPARED: null.
    val known: SpellCountResponse?,
    // PREPARED y SPELLBOOK; null en las que conocen.
    val prepared: SpellCountResponse?,
    // Cantrips y spells, ordenados por nivel y nombre: los que sumó el jugador y los que da la subclase.
    val spells: List<SpellbookEntryResponse>,
    // Ids de la lista ampliada del patrón (Warlock): también los puede elegir.
    val expandedSpells: List<String>,
) {
    companion object {
        fun from(spellcasting: SpellcastingClass): SpellcastingClassResponse {
            val book: Spellbook = spellcasting.spellbook
            return SpellcastingClassResponse(
                characterClass = spellcasting.characterClass,
                ability = spellcasting.ability,
                spellSaveDc = spellcasting.spellSaveDc,
                spellAttackBonus = spellcasting.spellAttackBonus,
                preparation = book.preparation,
                maxSpellLevel = book.maxSpellLevel,
                cantrips = SpellCountResponse.from(book.cantrips),
                known = book.known?.let(SpellCountResponse::from),
                prepared = book.prepared?.let(SpellCountResponse::from),
                spells = book.spells.map(SpellbookEntryResponse::from),
                expandedSpells = book.expandedSpells,
            )
        }
    }
}

// `max` null: sin límite (el libro del Wizard). `count` puede pasar a `max` si bajó de nivel.
data class SpellCountResponse(val count: Int, val max: Int?) {
    companion object {
        fun from(count: SpellCount) = SpellCountResponse(count.count, count.max)
    }
}

data class SpellbookEntryResponse(
    val spellId: String,
    val name: String,
    val level: Int,
    // Si lo puede lanzar ahora (conocido, preparado o extra).
    val prepared: Boolean,
    // Lo da la subclase o la clase: no se saca ni cuenta.
    val alwaysPrepared: Boolean,
    val extra: Boolean,
    val note: String?,
) {
    companion object {
        fun from(entry: SpellbookEntry) = SpellbookEntryResponse(
            spellId = entry.spell.id,
            name = entry.spell.name,
            level = entry.spell.level,
            prepared = entry.prepared,
            alwaysPrepared = entry.alwaysPrepared,
            extra = entry.extra,
            note = entry.note,
        )
    }
}

data class SpellSlotsResponse(val level: Int, val max: Int, val used: Int)

data class PactMagicResponse(val slotLevel: Int, val max: Int, val used: Int)

// `spellId` y `spellName`, el spell elegido (null si todavía no eligió).
data class MysticArcanumResponse(val level: Int, val used: Boolean, val spellId: String?, val spellName: String?)
