package com.valsagnapps.dndapp.adapter.inbound.web

import com.valsagnapps.dndapp.domain.CastingTime
import com.valsagnapps.dndapp.domain.CastingTimeUnit
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.Source
import com.valsagnapps.dndapp.domain.Spell
import com.valsagnapps.dndapp.domain.SpellComponent
import com.valsagnapps.dndapp.domain.SpellSchool

data class CastingTimeResponse(val amount: Int, val unit: CastingTimeUnit) {
    companion object {
        fun from(castingTime: CastingTime) = CastingTimeResponse(castingTime.amount, castingTime.unit)
    }
}

// Entrada de la lista: lo que hace falta para filtrar y dibujar la fila.
data class SpellSummaryResponse(
    val id: String,
    val name: String,
    val level: Int,
    val school: SpellSchool,
    val classes: List<CharacterClass>,
    val castingTime: CastingTimeResponse,
    val duration: String,
    val concentration: Boolean,
    val ritual: Boolean,
    val source: Source,
) {
    companion object {
        fun from(spell: Spell) = SpellSummaryResponse(
            id = spell.id,
            name = spell.name,
            level = spell.level,
            school = spell.school,
            classes = spell.classes,
            castingTime = CastingTimeResponse.from(spell.castingTime),
            duration = spell.duration,
            concentration = spell.concentration,
            ritual = spell.ritual,
            source = spell.source,
        )
    }
}

// Detalle completo. Trae srdText (texto del SRD 5.1) o summary (resumen propio de un spell fuera del SRD).
data class SpellResponse(
    val id: String,
    val name: String,
    val level: Int,
    val school: SpellSchool,
    val classes: List<CharacterClass>,
    val castingTime: CastingTimeResponse,
    val range: String,
    val components: List<SpellComponent>,
    val material: String?,
    val duration: String,
    val concentration: Boolean,
    val ritual: Boolean,
    val srdText: String?,
    val summary: String?,
    val source: Source,
) {
    companion object {
        fun from(spell: Spell) = SpellResponse(
            id = spell.id,
            name = spell.name,
            level = spell.level,
            school = spell.school,
            classes = spell.classes,
            castingTime = CastingTimeResponse.from(spell.castingTime),
            range = spell.range,
            components = spell.components,
            material = spell.material,
            duration = spell.duration,
            concentration = spell.concentration,
            ritual = spell.ritual,
            srdText = spell.srdText,
            summary = spell.summary,
            source = spell.source,
        )
    }
}
