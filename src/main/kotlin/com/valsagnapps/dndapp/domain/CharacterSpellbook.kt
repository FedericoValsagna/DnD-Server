package com.valsagnapps.dndapp.domain

import com.valsagnapps.dndapp.domain.spells.SpellCatalog

// Agrega un spell a una clase lanzadora: lo aprende (KNOWN), lo prepara (PREPARED) o lo copia al libro sin preparar
// (Wizard; los cantrips, conocidos). Valida las reglas y, si no se puede, tira SpellbookRuleException con el motivo.
// Con `extra` no valida nada más que no esté repetido: es la salida a las reglas.
fun Character.withSpellAdded(
    characterClass: CharacterClass,
    spellId: String,
    extra: Boolean = false,
    note: String? = null,
): Character {
    val current = spellsOfClass(characterClass)
    val spell = requireNotNull(SpellCatalog.find(spellId)) { "there is no spell $spellId" }
    if (current.contains(spellId)) {
        throw SpellbookRuleException(SpellbookViolation.ALREADY_ADDED, "${spell.name} is already added")
    }
    val prepared = extra || spell.level == 0 || current.preparation != SpellPreparation.SPELLBOOK
    val added = copy(spells = spells + CharacterSpell(characterClass, spellId, prepared, extra, note))
    if (!extra) current.checkAdding(spell, added.spellsOfClass(characterClass))
    return added
}

// Prepara o desprepara un spell del libro del Wizard.
fun Character.withSpellPrepared(characterClass: CharacterClass, spellId: String, prepared: Boolean): Character {
    val current = spellsOfClass(characterClass)
    require(current.preparation == SpellPreparation.SPELLBOOK) { "$characterClass doesn't prepare from a spellbook" }
    val entry = current.chosen.find { it.entry.spellId == spellId }
    require(entry != null && !entry.entry.extra && entry.spell.level > 0) {
        "$spellId is not a leveled spell in the $characterClass spellbook"
    }
    val updated = copy(
        spells = spells.map {
            if (it.characterClass == characterClass && it.spellId == spellId) it.copy(prepared = prepared) else it
        },
    )
    if (prepared) current.checkPreparedLimit(updated.spellsOfClass(characterClass))
    return updated
}

// Olvida, desprepara o borra del libro un spell que sumó el jugador. Los que da la subclase no se sacan.
fun Character.withSpellRemoved(characterClass: CharacterClass, spellId: String): Character {
    require(spells.any { it.characterClass == characterClass && it.spellId == spellId }) {
        "$spellId is not added to $characterClass"
    }
    return copy(spells = spells.filterNot { it.characterClass == characterClass && it.spellId == spellId })
}

// Los spells sumados que se guardan: los de clases que lanzan spells y que existen en el catálogo.
val Character.keptSpells: List<CharacterSpell>
    get() {
        val casters = spellcasting?.classes.orEmpty().map { it.characterClass }.toSet()
        return spells.filter { it.characterClass in casters && SpellCatalog.find(it.spellId) != null }
    }

internal fun Character.classSpells(classLevel: ClassLevel, modifier: Int): ClassSpells = ClassSpells(
    classLevel,
    modifier,
    spells.filter { it.characterClass == classLevel.characterClass }
        .mapNotNull { entry -> SpellCatalog.find(entry.spellId)?.let { ChosenSpell(entry, it) } },
)

private fun Character.spellsOfClass(characterClass: CharacterClass): ClassSpells {
    val classLevel = classes.find { it.characterClass == characterClass }
    val caster = classLevel?.let { SpellcastingRules.casterOf(it) }
    require(classLevel != null && caster != null) { "the character has no $characterClass spellcasting" }
    return classSpells(classLevel, abilityScores.modifierOf(caster.ability))
}

internal data class ChosenSpell(val entry: CharacterSpell, val spell: Spell)

// Los spells de una clase y las cuentas para sus límites.
internal class ClassSpells(val classLevel: ClassLevel, private val modifier: Int, val chosen: List<ChosenSpell>) {
    val preparation = SpellbookRules.preparationOf(classLevel.characterClass)

    private val alwaysPrepared: List<Spell> =
        SpellbookRules.alwaysPreparedSpellIds(classLevel).mapNotNull(SpellCatalog::find)

    // Los que siguen las reglas (no extra).
    private val byRules = chosen.filterNot { it.entry.extra }

    private val offList = byRules.filterNot { SpellListRules.isOnList(classLevel, it.spell) }

    // Fuera de la lista y sin contar: el cantrip de Druid de Acolyte of Nature y los de Additional Magical Secrets
    // (primero los de nivel). El resto de los de fuera de la lista son de Magical Secrets.
    private val notCounting: Set<String> = run {
        val nature = offList.filter { it.spell.level == 0 && CharacterClass.DRUID in it.spell.classes }
            .take(SpellListRules.natureCantrips(classLevel))
        val lore = (offList - nature.toSet()).sortedBy { it.spell.level == 0 }
            .take(SpellListRules.additionalMagicalSecrets(classLevel))
        (nature + lore).map { it.entry.spellId }.toSet()
    }

    private val counting = byRules.filterNot { it.entry.spellId in notCounting }

    private val cantripCount = counting.count { it.spell.level == 0 }
    private val leveledCount = counting.count { it.spell.level > 0 }
    private val preparedCount = byRules.count { it.spell.level > 0 && it.entry.prepared }

    private val cantripsMax = SpellbookRules.cantripsKnown(classLevel)
    private val knownMax = SpellbookRules.spellsKnown(classLevel)
    private val preparedMax = SpellbookRules.spellsPrepared(classLevel, modifier)
    private val maxSpellLevel = SpellbookRules.maxSpellLevel(classLevel)

    // Los de Magical Secrets de más (fuera de la lista y sin lugar).
    private val secretsOverflow = offList.size - notCounting.size - SpellListRules.magicalSecrets(classLevel)

    // Los de escuelas que Eldritch Knight y Arcane Trickster no pueden elegir, de más.
    private val schoolOverflow: Int = SpellListRules.restrictedSchools(classLevel)?.let { schools ->
        byRules.count { it.spell.level > 0 && it !in offList && it.spell.school !in schools } -
            SpellListRules.freeSchoolSpells(classLevel)
    } ?: 0

    fun contains(spellId: String): Boolean =
        chosen.any { it.entry.spellId == spellId } || alwaysPrepared.any { it.id == spellId }

    // Valida el estado `after`, que ya tiene `spell`, en el orden en que se muestran los motivos.
    fun checkAdding(spell: Spell, after: ClassSpells) {
        checkList(spell, after)
        when {
            spell.level == 0 && after.cantripCount > cantripsMax && after.cantripCount > cantripCount ->
                violation(SpellbookViolation.CANTRIP_LIMIT, "${classLevel.characterClass} knows $cantripsMax cantrips")
            spell.level > 0 && knownMax != null && after.leveledCount > knownMax && after.leveledCount > leveledCount ->
                violation(SpellbookViolation.KNOWN_LIMIT, "${classLevel.characterClass} knows $knownMax spells")
            spell.level > 0 && preparation == SpellPreparation.PREPARED -> checkPreparedLimit(after)
        }
    }

    // El nivel, la lista y la escuela.
    private fun checkList(spell: Spell, after: ClassSpells) {
        val onList = SpellListRules.isOnList(classLevel, spell)
        when {
            spell.level > maxSpellLevel -> violation(
                SpellbookViolation.LEVEL_TOO_HIGH,
                "${spell.name} is level ${spell.level}, and ${classLevel.characterClass} casts up to level " +
                    "$maxSpellLevel",
            )
            !onList && after.secretsOverflow > 0 ->
                violation(SpellbookViolation.NOT_ON_CLASS_LIST, "${spell.name} is not on the ${listName()} spell list")
            onList && spell.level > 0 && after.schoolOverflow > maxOf(0, schoolOverflow) ->
                violation(SpellbookViolation.SCHOOL_NOT_ALLOWED, "${spell.school} spells are not allowed")
        }
    }

    fun checkPreparedLimit(after: ClassSpells) {
        if (preparedMax != null && after.preparedCount > preparedMax && after.preparedCount > preparedCount) {
            violation(
                SpellbookViolation.PREPARED_LIMIT,
                "${classLevel.characterClass} prepares $preparedMax spells",
            )
        }
    }

    fun spellbook(): Spellbook = Spellbook(
        preparation = preparation,
        maxSpellLevel = maxSpellLevel,
        cantrips = SpellCount(cantripCount, cantripsMax),
        known = when (preparation) {
            SpellPreparation.KNOWN -> SpellCount(leveledCount, knownMax)
            SpellPreparation.SPELLBOOK -> SpellCount(leveledCount, null)
            SpellPreparation.PREPARED -> null
        },
        prepared = preparedMax?.let { SpellCount(preparedCount, it) },
        spells = (
            alwaysPrepared.map { SpellbookEntry(it, prepared = true, alwaysPrepared = true) } +
                chosen.filterNot { chosen -> alwaysPrepared.any { it.id == chosen.spell.id } }.map {
                    SpellbookEntry(it.spell, it.entry.prepared, extra = it.entry.extra, note = it.entry.note)
                }
            ).sortedWith(compareBy({ it.spell.level }, { it.spell.name })),
        expandedSpells = SpellListRules.expandedSpellIds(classLevel),
    )

    private fun listName(): String = SpellListRules.spellListOf(classLevel.characterClass).name.lowercase()

    private fun violation(violation: SpellbookViolation, message: String): Nothing =
        throw SpellbookRuleException(violation, message)
}
