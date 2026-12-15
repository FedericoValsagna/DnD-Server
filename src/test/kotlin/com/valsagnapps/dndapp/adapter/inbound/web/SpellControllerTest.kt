package com.valsagnapps.dndapp.adapter.inbound.web

import com.valsagnapps.dndapp.application.service.SpellCatalogService
import org.hamcrest.Matchers.contains
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import kotlin.test.Test

@WebMvcTest(SpellController::class)
@Import(SpellControllerTest.Config::class)
class SpellControllerTest {
    @TestConfiguration
    class Config {
        @Bean
        fun spellCatalogService() = SpellCatalogService()
    }

    @Autowired
    lateinit var mockMvc: MockMvc

    @Test
    fun `lists the spells without their text`() {
        mockMvc.get("/api/v1/spells").andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(361) }
            jsonPath("$[0].level") { value(0) }
            jsonPath("$[?(@.id == 'FIREBALL')].level") { value(contains(3)) }
            jsonPath("$[?(@.id == 'FIREBALL')].school") { value(contains("EVOCATION")) }
            jsonPath("$[?(@.id == 'FIREBALL')].castingTime.unit") { value(contains("ACTION")) }
            jsonPath("$[?(@.id == 'HEX')].concentration") { value(contains(true)) }
            jsonPath("$[0].srdText") { doesNotExist() }
            jsonPath("$[0].summary") { doesNotExist() }
        }
    }

    @Test
    fun `gets the detail of an SRD spell`() {
        mockMvc.get("/api/v1/spells/FIREBALL").andExpect {
            status { isOk() }
            jsonPath("$.name") { value("Fireball") }
            jsonPath("$.range") { value("150 feet") }
            jsonPath("$.components") { value(contains("VERBAL", "SOMATIC", "MATERIAL")) }
            jsonPath("$.material") { exists() }
            jsonPath("$.duration") { value("Instantaneous") }
            jsonPath("$.classes") { value(contains("SORCERER", "WIZARD")) }
            jsonPath("$.srdText") { exists() }
            jsonPath("$.summary") { value(null) }
            jsonPath("$.source") { value("PHB") }
        }
    }

    @Test
    fun `gets the summary of a spell outside the SRD`() {
        mockMvc.get("/api/v1/spells/HEX").andExpect {
            status { isOk() }
            jsonPath("$.srdText") { value(null) }
            jsonPath("$.summary") { exists() }
        }
    }

    @Test
    fun `returns 404 for an unknown spell`() {
        mockMvc.get("/api/v1/spells/NOPE").andExpect {
            status { isNotFound() }
        }
    }
}
