package com.valsagnapps.dndapp.application.service

import com.valsagnapps.dndapp.application.port.inbound.CreateCharacterCommand
import com.valsagnapps.dndapp.application.port.inbound.CreateCharacterUseCase
import com.valsagnapps.dndapp.application.port.inbound.DeleteCharacterUseCase
import com.valsagnapps.dndapp.application.port.inbound.GetCharacterUseCase
import com.valsagnapps.dndapp.application.port.inbound.ListCharactersUseCase
import com.valsagnapps.dndapp.application.port.inbound.UpdateAbilityScoresUseCase
import com.valsagnapps.dndapp.application.port.inbound.UpdateClassesUseCase
import com.valsagnapps.dndapp.application.port.inbound.UpdateHitPointsUseCase
import com.valsagnapps.dndapp.application.port.inbound.UpdateLandTerrainUseCase
import com.valsagnapps.dndapp.application.port.inbound.UpdateNameUseCase
import com.valsagnapps.dndapp.application.port.inbound.UpdateSkillsUseCase
import com.valsagnapps.dndapp.application.port.inbound.UpdateSubclassUseCase
import com.valsagnapps.dndapp.application.port.outbound.CharacterRepository
import com.valsagnapps.dndapp.domain.AbilityScores
import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.CharacterId
import com.valsagnapps.dndapp.domain.CharacterNotFoundException
import com.valsagnapps.dndapp.domain.ClassLevel
import com.valsagnapps.dndapp.domain.HitPoints
import com.valsagnapps.dndapp.domain.LandTerrain
import com.valsagnapps.dndapp.domain.SkillProficiencies
import com.valsagnapps.dndapp.domain.Subclass

class CharacterService(private val characterRepository: CharacterRepository) :
    CreateCharacterUseCase,
    GetCharacterUseCase,
    ListCharactersUseCase,
    UpdateSkillsUseCase,
    UpdateClassesUseCase,
    UpdateSubclassUseCase,
    UpdateLandTerrainUseCase,
    UpdateHitPointsUseCase,
    UpdateNameUseCase,
    UpdateAbilityScoresUseCase,
    DeleteCharacterUseCase {
    override fun create(command: CreateCharacterCommand): Character = characterRepository.save(
        Character(
            id = CharacterId.new(),
            name = command.name,
            classes = command.classes,
            abilityScores = command.abilityScores,
            hitPoints = HitPoints(max = command.maxHitPoints),
            skillProficiencies = command.skillProficiencies,
        ),
    )

    override fun get(id: CharacterId): Character =
        characterRepository.findById(id) ?: throw CharacterNotFoundException(id)

    override fun list(): List<Character> = characterRepository.findAll().sortedBy { it.name.lowercase() }

    override fun updateSkills(id: CharacterId, skillProficiencies: SkillProficiencies): Character =
        characterRepository.save(get(id).copy(skillProficiencies = skillProficiencies))

    override fun updateClasses(id: CharacterId, classes: List<ClassLevel>): Character =
        characterRepository.save(get(id).withClasses(classes))

    override fun updateSubclass(id: CharacterId, characterClass: CharacterClass, subclass: Subclass?): Character =
        characterRepository.save(get(id).withSubclass(characterClass, subclass))

    override fun updateLandTerrain(id: CharacterId, terrain: LandTerrain?): Character =
        characterRepository.save(get(id).withLandTerrain(terrain))

    override fun updateMaxHitPoints(id: CharacterId, maxHitPoints: Int): Character =
        characterRepository.save(get(id).withMaxHitPoints(maxHitPoints))

    override fun updateName(id: CharacterId, name: String): Character =
        characterRepository.save(get(id).copy(name = name))

    override fun updateAbilityScores(id: CharacterId, abilityScores: AbilityScores): Character =
        characterRepository.save(get(id).copy(abilityScores = abilityScores))

    // Borra el personaje con todo lo suyo (skills y clases). 404 si no existe.
    override fun delete(id: CharacterId) = characterRepository.delete(get(id).id)
}
