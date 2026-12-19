package com.valsagnapps.dndapp.domain

// Lo que el personaje puede lanzar: la CD y el ataque de cada clase lanzadora, los slots (de la tabla de multiclase
// del PHB), el Pact Magic del Warlock aparte y su Mystic Arcanum. Los usados los marca el jugador: la app no tira
// spells. `recoveryResources` son los recursos que recuperan slots (Arcane Recovery, Sorcery Points, Natural
// Recovery), que se muestran en Slots; los slots que recuperan se marcan a mano.
data class Spellcasting(
    val classes: List<SpellcastingClass>,
    val slots: List<SpellSlots>,
    val pactMagic: PactMagic?,
    val mysticArcanum: List<MysticArcanum>,
    val recoveryResources: List<Resource>,
)

// Atributo, CD (8 + PB + modificador) y bonus de ataque (PB + modificador) de una clase lanzadora.
data class SpellcastingClass(
    val characterClass: CharacterClass,
    val ability: Ability,
    val spellSaveDc: Int,
    val spellAttackBonus: Int,
    val spellbook: Spellbook,
)

// Los slots de un nivel de spell (1 a 9).
data class SpellSlots(val level: Int, val max: Int, val used: Int) {
    val remaining: Int
        get() = max - used
}

// Los slots del Warlock: todos del mismo nivel, se recuperan con short rest.
data class PactMagic(val slotLevel: Int, val max: Int, val used: Int) {
    val remaining: Int
        get() = max - used
}

// Un spell de Mystic Arcanum (nivel 6 a 9): se lanza una vez por long rest, sin slot. `spell` es el elegido, si eligió.
data class MysticArcanum(val level: Int, val used: Boolean, val spell: Spell? = null)

// Cuánto aporta una clase a la tabla de slots: completo (Bard, Cleric, Druid, Sorcerer, Wizard), mitad (Paladin,
// Ranger) o tercio (Eldritch Knight, Arcane Trickster). El Warlock tiene Pact Magic, que va aparte.
enum class CasterProgression { FULL, HALF, THIRD, PACT }

// El Spellcasting de una clase: con qué atributo, cómo progresa y desde qué nivel de clase lo tiene.
data class Caster(val ability: Ability, val progression: CasterProgression, val fromLevel: Int)

@Suppress("MagicNumber")
object SpellcastingRules {
    const val MAX_SPELL_LEVEL = 9
    const val DC_BASE = 8

    // Tabla del lanzador completo, que también es la de multiclase: slots de nivel 1 a 9 por nivel de lanzador.
    private val FULL_CASTER_SLOTS: List<List<Int>> = listOf(
        listOf(2),
        listOf(3),
        listOf(4, 2),
        listOf(4, 3),
        listOf(4, 3, 2),
        listOf(4, 3, 3),
        listOf(4, 3, 3, 1),
        listOf(4, 3, 3, 2),
        listOf(4, 3, 3, 3, 1),
        listOf(4, 3, 3, 3, 2),
        listOf(4, 3, 3, 3, 2, 1),
        listOf(4, 3, 3, 3, 2, 1),
        listOf(4, 3, 3, 3, 2, 1, 1),
        listOf(4, 3, 3, 3, 2, 1, 1),
        listOf(4, 3, 3, 3, 2, 1, 1, 1),
        listOf(4, 3, 3, 3, 2, 1, 1, 1),
        listOf(4, 3, 3, 3, 2, 1, 1, 1, 1),
        listOf(4, 3, 3, 3, 3, 1, 1, 1, 1),
        listOf(4, 3, 3, 3, 3, 2, 1, 1, 1),
        listOf(4, 3, 3, 3, 3, 2, 2, 1, 1),
    )

    // Mystic Arcanum: nivel de Warlock en que se gana cada nivel de spell.
    private val MYSTIC_ARCANUM_LEVELS = mapOf(6 to 11, 7 to 13, 8 to 15, 9 to 17)

    // El Spellcasting de la clase, o null si no lanza spells (o todavía no). Eldritch Knight y Arcane Trickster lo
    // tienen solo con su subclase, desde el nivel 3.
    fun casterOf(classLevel: ClassLevel): Caster? {
        val caster = when (classLevel.characterClass) {
            CharacterClass.BARD -> Caster(Ability.CHARISMA, CasterProgression.FULL, 1)
            CharacterClass.CLERIC -> Caster(Ability.WISDOM, CasterProgression.FULL, 1)
            CharacterClass.DRUID -> Caster(Ability.WISDOM, CasterProgression.FULL, 1)
            CharacterClass.SORCERER -> Caster(Ability.CHARISMA, CasterProgression.FULL, 1)
            CharacterClass.WIZARD -> Caster(Ability.INTELLIGENCE, CasterProgression.FULL, 1)
            CharacterClass.PALADIN -> Caster(Ability.CHARISMA, CasterProgression.HALF, 2)
            CharacterClass.RANGER -> Caster(Ability.WISDOM, CasterProgression.HALF, 2)
            CharacterClass.WARLOCK -> Caster(Ability.CHARISMA, CasterProgression.PACT, 1)
            CharacterClass.FIGHTER ->
                Caster(Ability.INTELLIGENCE, CasterProgression.THIRD, 3)
                    .takeIf { classLevel.subclass == Subclass.ELDRITCH_KNIGHT }
            CharacterClass.ROGUE ->
                Caster(Ability.INTELLIGENCE, CasterProgression.THIRD, 3)
                    .takeIf { classLevel.subclass == Subclass.ARCANE_TRICKSTER }
            CharacterClass.BARBARIAN, CharacterClass.MONK -> null
        }
        return caster?.takeIf { classLevel.level >= it.fromLevel }
    }

    // Slots máximos por nivel de spell (índice 0 = nivel 1). Con una sola clase lanzadora (sin contar al Warlock) se
    // usa su propia tabla, que redondea hacia arriba (Paladin 5 = lanzador 3). Con varias, la de multiclase: niveles
    // completos, más la mitad de Paladin y Ranger y un tercio de Eldritch Knight y Arcane Trickster, hacia abajo.
    fun slotMaximums(classes: List<ClassLevel>): List<Int> {
        val casters = classes.mapNotNull { classLevel ->
            casterOf(classLevel)?.takeIf { it.progression != CasterProgression.PACT }?.let { classLevel.level to it }
        }
        val casterLevel = when (casters.size) {
            0 -> 0
            1 -> casters.single().let { (level, caster) -> singleClassCasterLevel(level, caster.progression) }
            else -> casters.sumOf { (level, caster) -> multiclassCasterLevel(level, caster.progression) }
        }
        return if (casterLevel == 0) emptyList() else FULL_CASTER_SLOTS[casterLevel - 1]
    }

    private fun singleClassCasterLevel(level: Int, progression: CasterProgression): Int = when (progression) {
        CasterProgression.FULL -> level
        CasterProgression.HALF -> (level + 1) / 2
        CasterProgression.THIRD -> (level + 2) / 3
        CasterProgression.PACT -> 0
    }

    private fun multiclassCasterLevel(level: Int, progression: CasterProgression): Int = when (progression) {
        CasterProgression.FULL -> level
        CasterProgression.HALF -> level / 2
        CasterProgression.THIRD -> level / 3
        CasterProgression.PACT -> 0
    }

    // Pact Magic por nivel de Warlock: 1 slot de nivel 1 al nivel 1, 2 slots desde el 2, 3 desde el 11 y 4 desde el
    // 17. El nivel de los slots sube cada dos niveles hasta el 5 (nivel 9 de Warlock).
    fun pactSlots(warlockLevel: Int): Int = when {
        warlockLevel >= 17 -> 4
        warlockLevel >= 11 -> 3
        warlockLevel >= 2 -> 2
        else -> 1
    }

    fun pactSlotLevel(warlockLevel: Int): Int = minOf(5, (warlockLevel + 1) / 2)

    // Niveles de spell de Mystic Arcanum ganados con este nivel de Warlock.
    fun mysticArcanumLevels(warlockLevel: Int): List<Int> =
        MYSTIC_ARCANUM_LEVELS.filterValues { warlockLevel >= it }.keys.sorted()
}
