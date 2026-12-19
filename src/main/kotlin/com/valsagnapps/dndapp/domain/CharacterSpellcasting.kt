package com.valsagnapps.dndapp.domain

import com.valsagnapps.dndapp.domain.spells.SpellCatalog

// Spellcasting del personaje, calculado de sus clases: null si ninguna lanza spells (todavía). Los usados se
// recortan al máximo, que puede haber bajado con el nivel, y los niveles que ya no tiene no aparecen.
val Character.spellcasting: Spellcasting?
    get() {
        val casters = classes.mapNotNull { classLevel ->
            SpellcastingRules.casterOf(classLevel)?.let { classLevel to it }
        }
        if (casters.isEmpty()) return null
        return Spellcasting(
            classes = casters.map { (classLevel, caster) ->
                val modifier = abilityScores.modifierOf(caster.ability)
                SpellcastingClass(
                    characterClass = classLevel.characterClass,
                    ability = caster.ability,
                    spellSaveDc = SpellcastingRules.DC_BASE + proficiencyBonus + modifier,
                    spellAttackBonus = proficiencyBonus + modifier,
                    spellbook = classSpells(classLevel, modifier).spellbook(),
                )
            },
            slots = SpellcastingRules.slotMaximums(classes).mapIndexed { index, max ->
                val level = index + 1
                SpellSlots(level, max, minOf(max, spellSlotsUsed[level] ?: 0))
            },
            pactMagic = warlockLevel?.let { level ->
                val max = SpellcastingRules.pactSlots(level)
                PactMagic(SpellcastingRules.pactSlotLevel(level), max, minOf(max, pactSlotsUsed))
            },
            mysticArcanum = warlockLevel?.let { level ->
                SpellcastingRules.mysticArcanumLevels(level).map {
                    MysticArcanum(it, it in mysticArcanumUsed, mysticArcanumSpells[it]?.let(SpellCatalog::find))
                }
            }.orEmpty(),
            recoveryResources = resources.map { it.resource }.filter { it in SLOT_RECOVERY_RESOURCES },
        )
    }

// Marca cuántos slots de ese nivel lleva gastados (0 los recupera todos). Recuperar con Arcane Recovery o Sorcery
// Points también es esto: no se valida contra el recurso.
fun Character.withSpellSlotsUsed(level: Int, used: Int): Character {
    val slots = spellcasting?.slots?.find { it.level == level }
    require(slots != null) { "the character has no level $level spell slots" }
    require(used in 0..slots.max) { "level $level spell slots used must be between 0 and ${slots.max}, was $used" }
    return copy(spellSlotsUsed = if (used == 0) spellSlotsUsed - level else spellSlotsUsed + (level to used))
}

fun Character.withPactSlotsUsed(used: Int): Character {
    val pactMagic = spellcasting?.pactMagic
    require(pactMagic != null) { "the character has no pact magic" }
    require(used in 0..pactMagic.max) { "pact slots used must be between 0 and ${pactMagic.max}, was $used" }
    return copy(pactSlotsUsed = used)
}

fun Character.withMysticArcanumUsed(level: Int, used: Boolean): Character {
    require(spellcasting?.mysticArcanum.orEmpty().any { it.level == level }) {
        "the character has no level $level mystic arcanum"
    }
    return copy(mysticArcanumUsed = if (used) mysticArcanumUsed + level else mysticArcanumUsed - level)
}

// Elige (o quita, con null) el spell de un nivel de Mystic Arcanum: un spell de Warlock de ese nivel.
fun Character.withMysticArcanumSpell(level: Int, spellId: String?): Character {
    require(spellcasting?.mysticArcanum.orEmpty().any { it.level == level }) {
        "the character has no level $level mystic arcanum"
    }
    if (spellId == null) return copy(mysticArcanumSpells = mysticArcanumSpells - level)
    val spell = requireNotNull(SpellCatalog.find(spellId)) { "there is no spell $spellId" }
    require(spell.level == level) { "${spell.name} is not a level $level spell" }
    if (CharacterClass.WARLOCK !in spell.classes) {
        throw SpellbookRuleException(SpellbookViolation.NOT_ON_CLASS_LIST, "${spell.name} is not a warlock spell")
    }
    return copy(mysticArcanumSpells = mysticArcanumSpells + (level to spellId))
}

private val Character.warlockLevel: Int?
    get() = classes.find { it.characterClass == CharacterClass.WARLOCK }?.level

// Recursos de clase que recuperan slots: se muestran en la pantalla de Slots.
private val SLOT_RECOVERY_RESOURCES = setOf(
    Resource.ARCANE_RECOVERY,
    Resource.SORCERY_POINTS,
    Resource.NATURAL_RECOVERY,
)
