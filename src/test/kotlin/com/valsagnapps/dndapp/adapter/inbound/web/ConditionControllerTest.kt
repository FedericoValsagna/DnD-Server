package com.valsagnapps.dndapp.adapter.inbound.web

import com.valsagnapps.dndapp.application.service.ConditionService
import com.valsagnapps.dndapp.application.service.InMemoryCharacterRepository
import com.valsagnapps.dndapp.domain.character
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

@WebMvcTest(ConditionController::class)
@Import(ConditionControllerTest.Config::class)
class ConditionControllerTest {
    @TestConfiguration
    class Config {
        @Bean
        fun repository() = InMemoryCharacterRepository()

        @Bean
        fun conditionService(repository: InMemoryCharacterRepository) = ConditionService(repository)
    }

    @Autowired
    lateinit var mockMvc: MockMvc

    @Autowired
    lateinit var repository: InMemoryCharacterRepository

    private fun saved() = repository.save(character(maxHitPoints = 40)).id.value

    private fun put(id: UUID, path: String, body: String): ResultActionsDsl =
        mockMvc.put("/api/v1/characters/$id/$path") {
            contentType = MediaType.APPLICATION_JSON
            content = body
        }

    @Test
    fun `sets the exhaustion with its effects`() {
        put(saved(), "exhaustion", """{ "exhaustion": 4 }""").andExpect {
            status { isOk() }
            jsonPath("$.exhaustion") { value(4) }
            jsonPath("$.speed") { value(15) }
            jsonPath("$.maxHitPoints") { value(20) }
            jsonPath("$.baseMaxHitPoints") { value(40) }
            jsonPath("$.currentHitPoints") { value(20) }
            jsonPath("$.lifeStatus") { value("CONSCIOUS") }
        }
    }

    @Test
    fun `exhaustion 6 is dead`() {
        put(saved(), "exhaustion", """{ "exhaustion": 6 }""").andExpect {
            status { isOk() }
            jsonPath("$.lifeStatus") { value("DEAD") }
        }
    }

    @Test
    fun `rejects an exhaustion out of range`() {
        put(saved(), "exhaustion", """{ "exhaustion": 7 }""").andExpect { status { isBadRequest() } }
        put(saved(), "exhaustion", """{ "exhaustion": -1 }""").andExpect { status { isBadRequest() } }
    }

    @Test
    fun `sets and uses the inspiration`() {
        val id = saved()
        put(id, "inspiration", """{ "inspiration": true }""").andExpect {
            status { isOk() }
            jsonPath("$.inspiration") { value(true) }
        }
        put(id, "inspiration", """{ "inspiration": false }""").andExpect {
            jsonPath("$.inspiration") { value(false) }
        }
    }

    @Test
    fun `returns 404 when the character does not exist`() {
        put(UUID.randomUUID(), "exhaustion", """{ "exhaustion": 1 }""").andExpect { status { isNotFound() } }
        put(UUID.randomUUID(), "inspiration", """{ "inspiration": true }""").andExpect { status { isNotFound() } }
    }
}
