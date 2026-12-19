package com.valsagnapps.dndapp.adapter.outbound.persistence

import com.valsagnapps.dndapp.application.port.outbound.CharacterRepository
import com.valsagnapps.dndapp.domain.AbilityScores
import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.CharacterId
import com.valsagnapps.dndapp.domain.CharacterSpell
import com.valsagnapps.dndapp.domain.ClassLevel
import com.valsagnapps.dndapp.domain.DeathSaves
import com.valsagnapps.dndapp.domain.Exhaustion
import com.valsagnapps.dndapp.domain.HitPoints
import com.valsagnapps.dndapp.domain.SkillProficiencies
import com.valsagnapps.dndapp.domain.keptSpells
import com.valsagnapps.dndapp.domain.spellcasting
import org.springframework.stereotype.Component

@Component
class CharacterPersistenceAdapter(private val jpaRepository: CharacterJpaRepository) : CharacterRepository {
    override fun save(character: Character): Character = jpaRepository.save(character.toEntity()).toDomain()

    override fun findById(id: CharacterId): Character? = jpaRepository.findById(id.value).orElse(null)?.toDomain()

    override fun findAll(): List<Character> = jpaRepository.findAll().map { it.toDomain() }

    // Las skills, clases, recursos, Hit Dice, slots y spells (element collections) se borran con el personaje.
    override fun delete(id: CharacterId) = jpaRepository.deleteById(id.value)
}

private fun Character.toEntity() = CharacterEntity(
    id = id.value,
    name = name,
    strength = abilityScores.strength,
    dexterity = abilityScores.dexterity,
    constitution = abilityScores.constitution,
    intelligence = abilityScores.intelligence,
    wisdom = abilityScores.wisdom,
    charisma = abilityScores.charisma,
    maxHitPoints = hitPoints.max,
    currentHitPoints = hitPoints.current,
    temporaryHitPoints = hitPoints.temporary,
    deathSaveSuccesses = hitPoints.deathSaves.successes,
    deathSaveFailures = hitPoints.deathSaves.failures,
    armorClassOverride = armorClassOverride,
    baseSpeed = baseSpeed,
    exhaustion = exhaustion,
    inspiration = inspiration,
    skills = skillProficiencies.toMap().toMutableMap(),
    classes = classes.map {
        ClassLevelEmbeddable(it.characterClass, it.level, it.subclass, it.landTerrain)
    }.toMutableList(),
    // Los usados de recursos que ya no tiene (bajó de nivel, cambió de clase) no se guardan.
    resourcesUsed = resources.filter { it.used > 0 }.associate { it.resource to it.used }.toMutableMap(),
    // Igual con los Hit Dice: recortados al total y sin los dados que ya no tiene.
    hitDiceUsed = hitDice.filter { it.used > 0 }.associate { it.die to it.used }.toMutableMap(),
    // Igual con los slots y el Mystic Arcanum: recortados al máximo y sin los niveles que ya no tiene.
    spellSlotsUsed = spellcasting?.slots.orEmpty().filter { it.used > 0 }.associate { it.level to it.used }
        .toMutableMap(),
    pactSlotsUsed = spellcasting?.pactMagic?.used ?: 0,
    mysticArcanumUsed = spellcasting?.mysticArcanum.orEmpty().filter { it.used }.map { it.level }.toMutableSet(),
    // Los spells de clases que ya no lanzan o que no están en el catálogo no se guardan.
    spells = keptSpells.map {
        CharacterSpellEmbeddable(it.characterClass, it.spellId, it.prepared, it.extra, it.note)
    }.toMutableList(),
    // Solo los niveles de Mystic Arcanum que tiene.
    mysticArcanumSpells = spellcasting?.mysticArcanum.orEmpty().mapNotNull { arcanum ->
        arcanum.spell?.let { arcanum.level to it.id }
    }.toMap().toMutableMap(),
)

private fun CharacterEntity.toDomain() = Character(
    id = CharacterId(id),
    name = name,
    classes = classes.map { ClassLevel(it.characterClass, it.level, it.subclass, it.landTerrain) },
    abilityScores = AbilityScores(strength, dexterity, constitution, intelligence, wisdom, charisma),
    hitPoints = HitPoints(
        max = maxHitPoints,
        current = currentHitPoints,
        temporary = temporaryHitPoints,
        deathSaves = DeathSaves(deathSaveSuccesses, deathSaveFailures),
        maxHalved = Exhaustion.halvesHitPointMax(exhaustion),
    ),
    skillProficiencies = SkillProficiencies.of(skills),
    armorClassOverride = armorClassOverride,
    baseSpeed = baseSpeed,
    resourcesUsed = resourcesUsed.toMap(),
    hitDiceUsed = hitDiceUsed.toMap(),
    exhaustion = exhaustion,
    inspiration = inspiration,
    spellSlotsUsed = spellSlotsUsed.toMap(),
    pactSlotsUsed = pactSlotsUsed,
    mysticArcanumUsed = mysticArcanumUsed.toSet(),
    spells = spells.map { CharacterSpell(it.characterClass, it.spellId, it.prepared, it.extra, it.note) },
    mysticArcanumSpells = mysticArcanumSpells.toMap(),
)
