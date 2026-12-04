package com.valsagnapps.dndapp.adapter.inbound.web

import com.valsagnapps.dndapp.application.service.InMemoryCharacterRepository
import com.valsagnapps.dndapp.application.service.SpellcastingService
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.ClassLevel
import com.valsagnapps.dndapp.domain.abilityScores
import com.valsagnapps.dndapp.domain.character
import org.hamcrest.Matchers.contains
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.put
import java.util.UUID
import kotlin.test.Test

@WebMvcTest(SpellcastingController::class)
@Import(SpellcastingControllerTest.Config::class)
class SpellcastingControllerTest {
    @TestConfiguration
    class Config {
        @Bean
        fun repository() = InMemoryCharacterRepository()

        @Bean
        fun spellcastingService(repository: InMemoryCharacterRepository) = SpellcastingService(repository)
    }

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var repository: InMemoryCharacterRepository

    // Sorcerer 5 / Warlock 11 (nivel 16, PB +5), CHA 18.
    private val caster
        get() = repository.save(
            character(
                classes = listOf(ClassLevel(CharacterClass.SORCERER, 5), ClassLevel(CharacterClass.WARLOCK, 11)),
                abilityScores = abilityScores(charisma = 18),
            ),
        )

    private val fighter
        get() = repository.save(character(characterClass = CharacterClass.FIGHTER, level = 5))

    private fun put(url: String, body: String): ResultActionsDsl = mockMvc.put(url) {
        contentType = MediaType.APPLICATION_JSON
        content = body
    }

    @Test
    fun `updating spell slots returns the character with its spellcasting`() {
        put("/api/v1/characters/${caster.id.value}/spell-slots/3", """{ "used": 1 }""").andExpect {
            status { isOk() }
            jsonPath("$.spellcasting.classes[0].class") { value("SORCERER") }
            jsonPath("$.spellcasting.classes[0].ability") { value("CHARISMA") }
            jsonPath("$.spellcasting.classes[0].spellSaveDc") { value(17) }
            jsonPath("$.spellcasting.classes[0].spellAttackBonus") { value(9) }
            jsonPath("$.spellcasting.classes[1].class") { value("WARLOCK") }
            jsonPath("$.spellcasting.slots[*].level") { value(contains(1, 2, 3)) }
            jsonPath("$.spellcasting.slots[*].max") { value(contains(4, 3, 2)) }
            jsonPath("$.spellcasting.slots[*].used") { value(contains(0, 0, 1)) }
            jsonPath("$.spellcasting.pactMagic.slotLevel") { value(5) }
            jsonPath("$.spellcasting.pactMagic.max") { value(3) }
            jsonPath("$.spellcasting.pactMagic.used") { value(0) }
            jsonPath("$.spellcasting.mysticArcanum[0].level") { value(6) }
            jsonPath("$.spellcasting.mysticArcanum[0].used") { value(false) }
            jsonPath("$.spellcasting.recoveryResources") { value(contains("SORCERY_POINTS")) }
        }
    }

    @Test
    fun `updating pact slots and mystic arcanum`() {
        val id = caster.id.value

        put("/api/v1/characters/$id/pact-slots", """{ "used": 2 }""").andExpect {
            status { isOk() }
            jsonPath("$.spellcasting.pactMagic.used") { value(2) }
        }
        put("/api/v1/characters/$id/mystic-arcanum/6", """{ "used": true }""").andExpect {
            status { isOk() }
            jsonPath("$.spellcasting.mysticArcanum[0].used") { value(true) }
        }
    }

    @Test
    fun `a character without spellcasting has no spell slots`() {
        put("/api/v1/characters/${fighter.id.value}/spell-slots/1", """{ "used": 1 }""").andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `slots the character doesn't have or too many used are a bad request`() {
        val id = caster.id.value

        put("/api/v1/characters/$id/spell-slots/4", """{ "used": 1 }""").andExpect { status { isBadRequest() } }
        put("/api/v1/characters/$id/spell-slots/1", """{ "used": 5 }""").andExpect { status { isBadRequest() } }
        put("/api/v1/characters/$id/spell-slots/1", """{ "used": -1 }""").andExpect { status { isBadRequest() } }
        put("/api/v1/characters/$id/pact-slots", """{ "used": 4 }""").andExpect { status { isBadRequest() } }
        put("/api/v1/characters/$id/mystic-arcanum/7", """{ "used": true }""").andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `a missing character is not found`() {
        put("/api/v1/characters/${UUID.randomUUID()}/pact-slots", """{ "used": 1 }""").andExpect {
            status { isNotFound() }
        }
    }
}
