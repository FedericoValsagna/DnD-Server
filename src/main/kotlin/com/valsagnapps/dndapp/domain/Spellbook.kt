package com.valsagnapps.dndapp.domain

import com.valsagnapps.dndapp.domain.spells.ALWAYS_PREPARED_SPELLS
import com.valsagnapps.dndapp.domain.spells.CIRCLE_SPELLS
import com.valsagnapps.dndapp.domain.spells.EXPANDED_SPELLS

// Cómo tiene sus spells una clase: los conoce (Bard, Ranger, Sorcerer, Warlock, Eldritch Knight, Arcane Trickster),
// prepara de toda su lista (Cleric, Druid, Paladin) o prepara de su libro (Wizard). Los cantrips siempre se conocen.
enum class SpellPreparation { KNOWN, PREPARED, SPELLBOOK }

// Un spell que el jugador sumó a una de sus clases. Según la clase es un spell conocido, uno preparado (Cleric, Druid,
// Paladin: sacarlo es despreparlo) o uno del libro del Wizard, que además puede estar preparado. Un spell **extra**
// es la salida a las reglas (un ítem, un feat sin modelar): no cuenta para los límites, no se valida contra la lista
// y siempre está listo; puede llevar una nota.
data class CharacterSpell(
    val characterClass: CharacterClass,
    val spellId: String,
    val prepared: Boolean = true,
    val extra: Boolean = false,
    val note: String? = null,
) {
    init {
        require(note == null || extra) { "only extra spells have a note" }
        require(note == null || note.isNotBlank()) { "the note must not be blank" }
        require(note == null || note.length <= MAX_NOTE_LENGTH) {
            "the note must have at most $MAX_NOTE_LENGTH characters"
        }
    }

    companion object {
        const val MAX_NOTE_LENGTH = 100
    }
}

// Cuántos tiene y cuántos puede tener (null: sin límite). Si bajó de nivel puede tener más que el máximo: no se borra
// nada, la app lo muestra.
data class SpellCount(val count: Int, val max: Int?)

data class SpellbookEntry(
    val spell: Spell,
    // Si lo puede lanzar ahora: conocido, preparado, o extra.
    val prepared: Boolean,
    // Lo da la subclase o la clase (dominio, juramento, círculo, Light del Light Domain, Mage Hand del Arcane
    // Trickster): no se puede sacar y no cuenta para los límites.
    val alwaysPrepared: Boolean = false,
    val extra: Boolean = false,
    val note: String? = null,
)

// Los spells de una clase lanzadora. `known` son los conocidos (KNOWN, con máximo) o los del libro del Wizard (sin
// máximo: copiar spells al libro no tiene tope); las clases que preparan de toda su lista no tienen. `prepared`, solo
// las que preparan. `maxSpellLevel` es el nivel más alto que puede aprender o preparar, contando la clase sola
// (0: solo cantrips). `expandedSpells`, los de la lista ampliada del patrón del Warlock, que también puede elegir.
data class Spellbook(
    val preparation: SpellPreparation,
    val maxSpellLevel: Int,
    val cantrips: SpellCount,
    val known: SpellCount?,
    val prepared: SpellCount?,
    val spells: List<SpellbookEntry>,
    val expandedSpells: List<String>,
)

// Por qué no se puede agregar o preparar un spell. La app lo muestra y ofrece agregarlo como extra.
enum class SpellbookViolation {
    ALREADY_ADDED,
    LEVEL_TOO_HIGH,
    NOT_ON_CLASS_LIST,
    SCHOOL_NOT_ALLOWED,
    CANTRIP_LIMIT,
    KNOWN_LIMIT,
    PREPARED_LIMIT,
}

class SpellbookRuleException(val violation: SpellbookViolation, message: String) : RuntimeException(message)

@Suppress("MagicNumber")
object SpellbookRules {
    // Spells conocidos por nivel de clase (índice 0 = nivel 1).
    private val KNOWN_SPELLS: Map<CharacterClass, List<Int>> = mapOf(
        CharacterClass.BARD to listOf(4, 5, 6, 7, 8, 9, 10, 11, 12, 14, 15, 15, 16, 18, 19, 19, 20, 22, 22, 22),
        CharacterClass.RANGER to listOf(0, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10, 11, 11),
        CharacterClass.SORCERER to listOf(2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 12, 13, 13, 14, 14, 15, 15, 15, 15),
        CharacterClass.WARLOCK to listOf(2, 3, 4, 5, 6, 7, 8, 9, 10, 10, 11, 11, 12, 12, 13, 13, 14, 14, 15, 15),
    )

    // Eldritch Knight y Arcane Trickster comparten la tabla.
    private val THIRD_CASTER_KNOWN_SPELLS =
        listOf(0, 0, 3, 4, 4, 4, 5, 6, 6, 7, 8, 8, 9, 10, 10, 11, 11, 11, 12, 13)

    fun preparationOf(characterClass: CharacterClass): SpellPreparation = when (characterClass) {
        CharacterClass.CLERIC, CharacterClass.DRUID, CharacterClass.PALADIN -> SpellPreparation.PREPARED
        CharacterClass.WIZARD -> SpellPreparation.SPELLBOOK
        else -> SpellPreparation.KNOWN
    }

    // Cantrips que elige el jugador. Mage Hand del Arcane Trickster y Light del Light Domain se suman aparte; Circle
    // of the Land suma uno (Bonus Cantrip).
    fun cantripsKnown(classLevel: ClassLevel): Int {
        val level = classLevel.level
        val byTier = { first: Int -> first + (if (level >= 4) 1 else 0) + (if (level >= 10) 1 else 0) }
        return when (classLevel.characterClass) {
            CharacterClass.BARD, CharacterClass.DRUID, CharacterClass.WARLOCK -> byTier(2)
            CharacterClass.CLERIC, CharacterClass.WIZARD -> byTier(3)
            CharacterClass.SORCERER -> byTier(4)
            CharacterClass.FIGHTER -> if (level >= 10) 3 else 2
            CharacterClass.ROGUE -> if (level >= 10) 3 else 2
            else -> 0
        } + (if (classLevel.subclass == Subclass.LAND) 1 else 0)
    }

    // Conocidos de las clases KNOWN; null para las demás.
    fun spellsKnown(classLevel: ClassLevel): Int? {
        val table = when (classLevel.characterClass) {
            CharacterClass.FIGHTER, CharacterClass.ROGUE -> THIRD_CASTER_KNOWN_SPELLS
            else -> KNOWN_SPELLS[classLevel.characterClass]
        }
        return table?.get(classLevel.level - 1)
    }

    // Preparados: modificador más el nivel de clase (Paladin: la mitad, hacia abajo), mínimo 1. Null si no prepara.
    fun spellsPrepared(classLevel: ClassLevel, modifier: Int): Int? = when (classLevel.characterClass) {
        CharacterClass.CLERIC, CharacterClass.DRUID, CharacterClass.WIZARD -> maxOf(1, modifier + classLevel.level)
        CharacterClass.PALADIN -> maxOf(1, modifier + classLevel.level / 2)
        else -> null
    }

    // El nivel de spell más alto de la clase sola: los de su tabla de slots, o el nivel del Pact Magic.
    fun maxSpellLevel(classLevel: ClassLevel): Int = if (classLevel.characterClass == CharacterClass.WARLOCK) {
        SpellcastingRules.pactSlotLevel(classLevel.level)
    } else {
        SpellcastingRules.slotMaximums(listOf(classLevel)).size
    }

    // Los que da la subclase o la clase, siempre preparados: dominio, juramento, círculo (con su terreno), Light del
    // Light Domain y Mage Hand del Arcane Trickster.
    fun alwaysPreparedSpellIds(classLevel: ClassLevel): List<String> {
        val bySubclass = classLevel.subclass?.let { ALWAYS_PREPARED_SPELLS[it] }.orEmpty()
        val byTerrain = classLevel.landTerrain?.let { CIRCLE_SPELLS[it] }.orEmpty()
        val gained = (bySubclass + byTerrain).filterKeys { it <= classLevel.level }.values.flatten()
        val bonusCantrip = when (classLevel.subclass) {
            Subclass.LIGHT -> "LIGHT"
            Subclass.ARCANE_TRICKSTER -> "MAGE_HAND"
            else -> null
        }
        return (listOfNotNull(bonusCantrip) + gained).distinct()
    }
}

// Qué spells puede elegir cada clase: su lista, la ampliada del patrón y lo que permite salir de ella (Magical
// Secrets, Acolyte of Nature) o la limita (las escuelas de Eldritch Knight y Arcane Trickster).
@Suppress("MagicNumber")
object SpellListRules {
    // Niveles en que Eldritch Knight y Arcane Trickster aprenden un spell de cualquier escuela.
    private val FREE_SCHOOL_LEVELS = listOf(3, 8, 14, 20)

    private val RESTRICTED_SCHOOLS: Map<Subclass, Set<SpellSchool>> = mapOf(
        Subclass.ELDRITCH_KNIGHT to setOf(SpellSchool.ABJURATION, SpellSchool.EVOCATION),
        Subclass.ARCANE_TRICKSTER to setOf(SpellSchool.ENCHANTMENT, SpellSchool.ILLUSION),
    )

    // La lista de la que elige: Eldritch Knight y Arcane Trickster usan la del Wizard.
    fun spellListOf(characterClass: CharacterClass): CharacterClass = when (characterClass) {
        CharacterClass.FIGHTER, CharacterClass.ROGUE -> CharacterClass.WIZARD
        else -> characterClass
    }

    fun expandedSpellIds(classLevel: ClassLevel): List<String> =
        classLevel.subclass?.let { EXPANDED_SPELLS[it] }.orEmpty()

    fun isOnList(classLevel: ClassLevel, spell: Spell): Boolean =
        spellListOf(classLevel.characterClass) in spell.classes || spell.id in expandedSpellIds(classLevel)

    // Magical Secrets del Bard (10, 14 y 18): spells de cualquier lista que cuentan como conocidos.
    fun magicalSecrets(classLevel: ClassLevel): Int = if (classLevel.characterClass ==
        CharacterClass.BARD
    ) {
        2 * listOf(10, 14, 18).count { classLevel.level >= it }
    } else {
        0
    }

    // Additional Magical Secrets del College of Lore (6): de cualquier lista y no cuentan como conocidos.
    fun additionalMagicalSecrets(classLevel: ClassLevel): Int =
        if (classLevel.subclass == Subclass.LORE && classLevel.level >= 6) 2 else 0

    // Acolyte of Nature: un cantrip de Druid que no cuenta como cantrip de Cleric.
    fun natureCantrips(classLevel: ClassLevel): Int = if (classLevel.subclass == Subclass.NATURE) 1 else 0

    // Escuelas a las que se limitan Eldritch Knight y Arcane Trickster, o null si no tiene límite.
    fun restrictedSchools(classLevel: ClassLevel): Set<SpellSchool>? =
        classLevel.subclass?.let { RESTRICTED_SCHOOLS[it] }

    // Cuántos spells de cualquier escuela pueden conocer Eldritch Knight y Arcane Trickster.
    fun freeSchoolSpells(classLevel: ClassLevel): Int = FREE_SCHOOL_LEVELS.count { classLevel.level >= it }
}
