package com.valsagnapps.dndapp.adapter.inbound.web

import com.valsagnapps.dndapp.application.service.InMemoryCharacterRepository
import com.valsagnapps.dndapp.application.service.SpellbookService
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.ClassLevel
import com.valsagnapps.dndapp.domain.Subclass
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
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import java.util.UUID
import kotlin.test.Test

@WebMvcTest(SpellbookController::class)
@Import(SpellbookControllerTest.Config::class)
class SpellbookControllerTest {
    @TestConfiguration
    class Config {
        @Bean
        fun repository() = InMemoryCharacterRepository()

        @Bean
        fun spellbookService(repository: InMemoryCharacterRepository) = SpellbookService(repository)
    }

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var repository: InMemoryCharacterRepository

    // Wizard 3, INT 16: prepara 6, hasta nivel 2.
    private val wizard
        get() = repository.save(
            character(
                characterClass = CharacterClass.WIZARD,
                level = 3,
                abilityScores = abilityScores(intelligence = 16),
            ),
        ).id.value

    private fun post(url: String, body: String): ResultActionsDsl = mockMvc.post(url) {
        contentType = MediaType.APPLICATION_JSON
        content = body
    }

    private fun put(url: String, body: String): ResultActionsDsl = mockMvc.put(url) {
        contentType = MediaType.APPLICATION_JSON
        content = body
    }

    @Test
    fun `adding a spell returns the character with its spellbook`() {
        post("/api/v1/characters/$wizard/spells", """{ "class": "WIZARD", "spellId": "SHIELD" }""").andExpect {
            status { isOk() }
            jsonPath("$.spellcasting.classes[0].preparation") { value("SPELLBOOK") }
            jsonPath("$.spellcasting.classes[0].maxSpellLevel") { value(2) }
            jsonPath("$.spellcasting.classes[0].cantrips.count") { value(0) }
            jsonPath("$.spellcasting.classes[0].cantrips.max") { value(3) }
            jsonPath("$.spellcasting.classes[0].known.count") { value(1) }
            jsonPath("$.spellcasting.classes[0].known.max") { value(null) }
            jsonPath("$.spellcasting.classes[0].prepared.count") { value(0) }
            jsonPath("$.spellcasting.classes[0].prepared.max") { value(6) }
            jsonPath("$.spellcasting.classes[0].spells[0].spellId") { value("SHIELD") }
            jsonPath("$.spellcasting.classes[0].spells[0].name") { value("Shield") }
            jsonPath("$.spellcasting.classes[0].spells[0].level") { value(1) }
            jsonPath("$.spellcasting.classes[0].spells[0].prepared") { value(false) }
            jsonPath("$.spellcasting.classes[0].spells[0].alwaysPrepared") { value(false) }
            jsonPath("$.spellcasting.classes[0].spells[0].extra") { value(false) }
            jsonPath("$.spellcasting.classes[0].spells[0].note") { value(null) }
            jsonPath("$.spellcasting.classes[0].expandedSpells") { isEmpty() }
        }
    }

    @Test
    fun `adding an extra spell with a note`() {
        val body = """{ "class": "WIZARD", "spellId": "CURE_WOUNDS", "extra": true, "note": "Scroll" }"""
        post("/api/v1/characters/$wizard/spells", body).andExpect {
            status { isOk() }
            jsonPath("$.spellcasting.classes[0].spells[0].extra") { value(true) }
            jsonPath("$.spellcasting.classes[0].spells[0].prepared") { value(true) }
            jsonPath("$.spellcasting.classes[0].spells[0].note") { value("Scroll") }
        }
    }

    @Test
    fun `a broken rule is a conflict with its reason`() {
        post("/api/v1/characters/$wizard/spells", """{ "class": "WIZARD", "spellId": "CURE_WOUNDS" }""").andExpect {
            status { isConflict() }
            jsonPath("$.reason") { value("NOT_ON_CLASS_LIST") }
            jsonPath("$.detail") { value("Cure Wounds is not on the wizard spell list") }
        }
    }

    @Test
    fun `invalid requests are bad requests`() {
        val id = wizard
        post("/api/v1/characters/$id/spells", """{ "class": "FIGHTER", "spellId": "SHIELD" }""").andExpect {
            status { isBadRequest() }
        }
        post("/api/v1/characters/$id/spells", """{ "class": "WIZARD", "spellId": "" }""").andExpect {
            status { isBadRequest() }
        }
        val longNote = "x".repeat(101)
        post(
            "/api/v1/characters/$id/spells",
            """{ "class": "WIZARD", "spellId": "SHIELD", "extra": true, "note": "$longNote" }""",
        ).andExpect { status { isBadRequest() } }
    }

    @Test
    fun `unknown spells and characters are not found`() {
        post("/api/v1/characters/$wizard/spells", """{ "class": "WIZARD", "spellId": "NOPE" }""").andExpect {
            status { isNotFound() }
        }
        post("/api/v1/characters/${UUID.randomUUID()}/spells", """{ "class": "WIZARD", "spellId": "SHIELD" }""")
            .andExpect { status { isNotFound() } }
    }

    @Test
    fun `preparing and removing a spell`() {
        val id = wizard
        post("/api/v1/characters/$id/spells", """{ "class": "WIZARD", "spellId": "SHIELD" }""")

        put("/api/v1/characters/$id/spells/WIZARD/SHIELD/prepared", """{ "prepared": true }""").andExpect {
            status { isOk() }
            jsonPath("$.spellcasting.classes[0].spells[0].prepared") { value(true) }
            jsonPath("$.spellcasting.classes[0].prepared.count") { value(1) }
        }
        mockMvc.delete("/api/v1/characters/$id/spells/WIZARD/SHIELD").andExpect {
            status { isOk() }
            jsonPath("$.spellcasting.classes[0].spells") { isEmpty() }
        }
        mockMvc.delete("/api/v1/characters/$id/spells/WIZARD/SHIELD").andExpect { status { isBadRequest() } }
    }

    @Test
    fun `subclass spells come always prepared`() {
        val id = repository.save(
            character(classes = listOf(ClassLevel(CharacterClass.CLERIC, 1, Subclass.LIFE))),
        ).id.value

        post("/api/v1/characters/$id/spells", """{ "class": "CLERIC", "spellId": "GUIDING_BOLT" }""").andExpect {
            status { isOk() }
            jsonPath("$.spellcasting.classes[0].preparation") { value("PREPARED") }
            jsonPath("$.spellcasting.classes[0].known") { value(null) }
            jsonPath("$.spellcasting.classes[0].spells[*].spellId") {
                value(contains("BLESS", "CURE_WOUNDS", "GUIDING_BOLT"))
            }
            jsonPath("$.spellcasting.classes[0].spells[*].alwaysPrepared") { value(contains(true, true, false)) }
        }
    }

    @Test
    fun `choosing the spell of a mystic arcanum`() {
        val id = repository.save(character(characterClass = CharacterClass.WARLOCK, level = 11)).id.value

        put("/api/v1/characters/$id/mystic-arcanum/6/spell", """{ "spellId": "MASS_SUGGESTION" }""").andExpect {
            status { isOk() }
            jsonPath("$.spellcasting.mysticArcanum[0].spellId") { value("MASS_SUGGESTION") }
            jsonPath("$.spellcasting.mysticArcanum[0].spellName") { value("Mass Suggestion") }
        }
        put("/api/v1/characters/$id/mystic-arcanum/6/spell", """{ "spellId": null }""").andExpect {
            status { isOk() }
            jsonPath("$.spellcasting.mysticArcanum[0].spellId") { value(null) }
        }
        put("/api/v1/characters/$id/mystic-arcanum/6/spell", """{ "spellId": "HEAL" }""").andExpect {
            status { isConflict() }
            jsonPath("$.reason") { value("NOT_ON_CLASS_LIST") }
        }
    }
}
