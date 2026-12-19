package com.valsagnapps.dndapp.adapter.inbound.web

import com.fasterxml.jackson.annotation.JsonProperty
import com.valsagnapps.dndapp.application.port.inbound.CreateCharacterCommand
import com.valsagnapps.dndapp.domain.Ability
import com.valsagnapps.dndapp.domain.AbilityScores
import com.valsagnapps.dndapp.domain.ActionType
import com.valsagnapps.dndapp.domain.ArmorProficiency
import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.ClassFeature
import com.valsagnapps.dndapp.domain.ClassLevel
import com.valsagnapps.dndapp.domain.HitPoints
import com.valsagnapps.dndapp.domain.LandTerrain
import com.valsagnapps.dndapp.domain.LifeStatus
import com.valsagnapps.dndapp.domain.Proficiencies
import com.valsagnapps.dndapp.domain.Proficiency
import com.valsagnapps.dndapp.domain.Resource
import com.valsagnapps.dndapp.domain.Skill
import com.valsagnapps.dndapp.domain.SkillChoice
import com.valsagnapps.dndapp.domain.SkillProficiencies
import com.valsagnapps.dndapp.domain.Source
import com.valsagnapps.dndapp.domain.Subclass
import com.valsagnapps.dndapp.domain.ToolCategory
import com.valsagnapps.dndapp.domain.ToolChoice
import com.valsagnapps.dndapp.domain.ToolProficiency
import com.valsagnapps.dndapp.domain.WeaponProficiency
import com.valsagnapps.dndapp.domain.spellcasting
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Size
import java.util.UUID

private const val MIN_LEVEL = Character.MIN_LEVEL.toLong()
private const val MAX_LEVEL = Character.MAX_LEVEL.toLong()
private const val MIN_SCORE = AbilityScores.MIN_SCORE.toLong()
private const val MAX_SCORE = AbilityScores.MAX_SCORE.toLong()
private const val MIN_HIT_POINTS = HitPoints.MIN_MAX.toLong()
private const val MAX_HIT_POINTS = HitPoints.MAX_MAX.toLong()

data class CreateCharacterRequest(
    @field:NotBlank @field:Size(max = Character.MAX_NAME_LENGTH) val name: String,
    @field:NotEmpty @field:Valid val classes: List<ClassLevelDto>,
    @field:Valid val abilityScores: AbilityScoresDto,
    @field:Min(MIN_HIT_POINTS) @field:Max(MAX_HIT_POINTS) val maxHitPoints: Int,
    // Skills que no vienen quedan sin competencia (NONE).
    val skills: Map<Skill, Proficiency> = emptyMap(),
) {
    fun toCommand() = CreateCharacterCommand(
        name = name,
        classes = classes.map { it.toDomain() },
        abilityScores = abilityScores.toDomain(),
        maxHitPoints = maxHitPoints,
        skillProficiencies = SkillProficiencies.of(skills),
    )
}

// Reemplaza todas las competencias: las skills que no vienen quedan en NONE.
data class UpdateSkillsRequest(val skills: Map<Skill, Proficiency>) {
    fun toDomain() = SkillProficiencies.of(skills)
}

// Reemplaza todas las clases; la primera es la clase inicial (la que da las salvaciones).
data class UpdateClassesRequest(@field:NotEmpty @field:Valid val classes: List<ClassLevelDto>) {
    fun toDomain() = classes.map { it.toDomain() }
}

// Elige la subclase de una clase; null (o sin el campo) la quita.
data class UpdateSubclassRequest(val subclass: Subclass? = null)

data class UpdateLandTerrainRequest(val landTerrain: LandTerrain? = null)

data class UpdateHitPointsRequest(@field:Min(MIN_HIT_POINTS) @field:Max(MAX_HIT_POINTS) val maxHitPoints: Int)

data class UpdateNameRequest(@field:NotBlank @field:Size(max = Character.MAX_NAME_LENGTH) val name: String)

// Reemplaza los seis atributos, con el mismo formato que la creación.
data class UpdateAbilityScoresRequest(@field:Valid val abilityScores: AbilityScoresDto)

data class ClassLevelDto(
    @param:JsonProperty("class") @get:JsonProperty("class") val characterClass: CharacterClass,
    @field:Min(MIN_LEVEL) @field:Max(MAX_LEVEL) val level: Int,
) {
    fun toDomain() = ClassLevel(characterClass, level)
}

data class AbilityScoresDto(
    @field:Min(MIN_SCORE) @field:Max(MAX_SCORE) val strength: Int,
    @field:Min(MIN_SCORE) @field:Max(MAX_SCORE) val dexterity: Int,
    @field:Min(MIN_SCORE) @field:Max(MAX_SCORE) val constitution: Int,
    @field:Min(MIN_SCORE) @field:Max(MAX_SCORE) val intelligence: Int,
    @field:Min(MIN_SCORE) @field:Max(MAX_SCORE) val wisdom: Int,
    @field:Min(MIN_SCORE) @field:Max(MAX_SCORE) val charisma: Int,
) {
    fun toDomain() = AbilityScores(strength, dexterity, constitution, intelligence, wisdom, charisma)
}

data class AbilityResponse(val score: Int, val modifier: Int)

data class SkillResponse(val ability: Ability, val proficiency: Proficiency, val bonus: Int)

data class SavingThrowResponse(val proficiency: Proficiency, val bonus: Int)

// Skills que ofrece la clase (sugerencia, no se valida). Las opciones van en el orden de los enums.
data class SkillChoiceResponse(val count: Int, val options: List<Skill>) {
    companion object {
        fun from(choice: SkillChoice) = SkillChoiceResponse(choice.count, choice.options.sorted())
    }
}

data class SubclassResponse(val id: Subclass, val name: String, val source: Source) {
    companion object {
        fun from(subclass: Subclass) = SubclassResponse(subclass, subclass.displayName, subclass.source)
    }
}

// Feature ganada: la app muestra el resumen; srdText (texto completo del SRD) es null si no es SRD.
// actionType es null en las pasivas. resource: el recurso que gasta o que da (puede no estar en `resources` del
// personaje si es sin límite, como Rage al 20).
data class ClassFeatureResponse(
    val id: String,
    val name: String,
    val level: Int,
    val summary: String,
    val srdText: String?,
    val source: Source,
    val actionType: ActionType?,
    val resource: Resource?,
) {
    companion object {
        fun from(feature: ClassFeature) = ClassFeatureResponse(
            id = feature.id,
            name = feature.name,
            level = feature.level,
            summary = feature.summary,
            srdText = feature.srdText,
            source = feature.source,
            actionType = feature.actionType,
            resource = feature.resource,
        )
    }
}

data class ClassLevelResponse(
    @get:JsonProperty("class") val characterClass: CharacterClass,
    val level: Int,
    val hitDie: Int,
    val skillChoices: SkillChoiceResponse,
    // Nivel de clase en que se elige la subclase; subclass es null si todavía no eligió.
    val subclassLevel: Int,
    val subclass: SubclassResponse?,
    // Terreno del Circle of the Land; null en las demás subclases o si no eligió.
    val landTerrain: LandTerrain?,
    // Features de la clase y la subclase ganadas hasta este nivel, ordenadas por nivel.
    val features: List<ClassFeatureResponse>,
)

data class ToolChoiceResponse(val count: Int, val options: List<ToolCategory>) {
    companion object {
        fun from(choice: ToolChoice) = ToolChoiceResponse(choice.count, choice.options.sorted())
    }
}

data class ProficienciesResponse(
    val armor: List<ArmorProficiency>,
    val weapons: List<WeaponProficiency>,
    val tools: List<ToolProficiency>,
    val toolChoices: List<ToolChoiceResponse>,
) {
    companion object {
        fun from(proficiencies: Proficiencies) = ProficienciesResponse(
            armor = proficiencies.armor.sorted(),
            weapons = proficiencies.weapons.sorted(),
            tools = proficiencies.tools.sorted(),
            toolChoices = proficiencies.toolChoices.map { ToolChoiceResponse.from(it) },
        )
    }
}

// used: los gastados en short rests, que vuelven con el long rest.
data class HitDiceResponse(val die: Int, val count: Int, val used: Int)

data class CharacterResponse(
    val id: UUID,
    val name: String,
    val level: Int,
    val classes: List<ClassLevelResponse>,
    val proficiencyBonus: Int,
    // maxHitPoints es el tope actual: baseMaxHitPoints (el que se cargó) o su mitad con exhaustion 4+.
    val maxHitPoints: Int,
    val baseMaxHitPoints: Int,
    val currentHitPoints: Int,
    val temporaryHitPoints: Int,
    // DEAD también con exhaustion 6.
    val lifeStatus: LifeStatus,
    val deathSaves: DeathSavesResponse,
    val hitDice: List<HitDiceResponse>,
    val abilities: Map<Ability, AbilityResponse>,
    val savingThrows: Map<Ability, SavingThrowResponse>,
    val skills: Map<Skill, SkillResponse>,
    val passivePerception: Int,
    val proficiencies: ProficienciesResponse,
    // armorClass ya tiene aplicado el override (null si es la calculada).
    val armorClass: Int,
    val armorClassOverride: Int?,
    val initiative: Int,
    // speed es baseSpeed más lo que suman las clases, reducida por la exhaustion.
    val speed: Int,
    val baseSpeed: Int,
    val exhaustion: Int,
    val inspiration: Boolean,
    // Recursos con usos que dan las features, en el orden de las clases.
    val resources: List<ResourceResponse>,
    // null si ninguna clase lanza spells (todavía).
    val spellcasting: SpellcastingResponse?,
) {
    companion object {
        fun from(character: Character) = CharacterResponse(
            id = character.id.value,
            name = character.name,
            level = character.level,
            classes = character.classes.zip(character.skillChoices) { classLevel, skillChoice ->
                ClassLevelResponse(
                    characterClass = classLevel.characterClass,
                    level = classLevel.level,
                    hitDie = classLevel.characterClass.hitDie,
                    skillChoices = SkillChoiceResponse.from(skillChoice),
                    subclassLevel = classLevel.characterClass.subclassLevel,
                    subclass = classLevel.subclass?.let { SubclassResponse.from(it) },
                    landTerrain = classLevel.landTerrain,
                    features = classLevel.features.map { ClassFeatureResponse.from(it) },
                )
            },
            proficiencyBonus = character.proficiencyBonus,
            maxHitPoints = character.maxHitPoints,
            baseMaxHitPoints = character.hitPoints.max,
            currentHitPoints = character.hitPoints.current,
            temporaryHitPoints = character.hitPoints.temporary,
            lifeStatus = character.lifeStatus,
            deathSaves = character.hitPoints.deathSaves.let { DeathSavesResponse(it.successes, it.failures) },
            hitDice = character.hitDice.map { HitDiceResponse(it.die, it.count, it.used) },
            abilities = Ability.entries.associateWith {
                AbilityResponse(
                    score = character.abilityScores.scoreOf(it),
                    modifier = character.abilityScores.modifierOf(it),
                )
            },
            savingThrows = Ability.entries.associateWith {
                SavingThrowResponse(
                    proficiency = character.savingThrowProficiency(it),
                    bonus = character.savingThrowBonus(it),
                )
            },
            skills = Skill.entries.associateWith {
                SkillResponse(
                    ability = it.ability,
                    proficiency = character.skillProficiencies.of(it),
                    bonus = character.skillBonus(it),
                )
            },
            passivePerception = character.passivePerception,
            proficiencies = ProficienciesResponse.from(character.proficiencies),
            armorClass = character.armorClass,
            armorClassOverride = character.armorClassOverride,
            initiative = character.initiative,
            speed = character.speed,
            baseSpeed = character.baseSpeed,
            exhaustion = character.exhaustion,
            inspiration = character.inspiration,
            resources = character.resources.map { ResourceResponse.from(it) },
            spellcasting = character.spellcasting?.let { SpellcastingResponse.from(it) },
        )
    }
}
