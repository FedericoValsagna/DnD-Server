package com.valsagnapps.dndapp.domain

// Un spell del catálogo (5e 2014). Los del SRD 5.1 llevan el texto completo en `srdText`; los del PHB que no son SRD,
// la mecánica y un resumen propio en `summary`, nunca el texto del libro. `level` 0 es un cantrip. `classes` son las
// listas de clase base que lo tienen (las de dominio, juramento, círculo y patrón van con el spellbook).
data class Spell(
    val id: String,
    val name: String,
    val level: Int,
    val school: SpellSchool,
    val classes: List<CharacterClass>,
    val castingTime: CastingTime,
    val range: String,
    val components: List<SpellComponent>,
    val material: String? = null,
    val duration: String,
    val concentration: Boolean = false,
    val ritual: Boolean = false,
    val srdText: String? = null,
    val summary: String? = null,
    val source: Source = Source.PHB,
) {
    init {
        require(level in 0..MAX_LEVEL) { "$id: level must be between 0 and $MAX_LEVEL, was $level" }
        require((srdText == null) != (summary == null)) { "$id must have either the SRD text or a summary" }
        require(classes.isNotEmpty()) { "$id must be on some class list" }
        require((material != null) == (SpellComponent.MATERIAL in components)) {
            "$id must have a material exactly when it has the M component"
        }
    }

    val isSrd: Boolean
        get() = srdText != null

    companion object {
        const val MAX_LEVEL = 9
    }
}

enum class SpellSchool {
    ABJURATION,
    CONJURATION,
    DIVINATION,
    ENCHANTMENT,
    EVOCATION,
    ILLUSION,
    NECROMANCY,
    TRANSMUTATION,
}

enum class SpellComponent { VERBAL, SOMATIC, MATERIAL }

// "1 action", "1 bonus action", "1 reaction", "10 minutes", "8 hours".
data class CastingTime(val amount: Int, val unit: CastingTimeUnit) {
    init {
        require(amount >= 1) { "casting time must be at least 1, was $amount" }
    }
}

enum class CastingTimeUnit { ACTION, BONUS_ACTION, REACTION, MINUTE, HOUR }
