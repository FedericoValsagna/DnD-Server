package com.valsagnapps.dndapp.adapter.inbound.web

import com.valsagnapps.dndapp.application.port.inbound.SpellCatalogUseCase
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/spells")
class SpellController(private val spellCatalog: SpellCatalogUseCase) {
    // Lista liviana, sin el texto: la app filtra por clase, nivel y nombre de su lado.
    @GetMapping
    fun list(): List<SpellSummaryResponse> = spellCatalog.listSpells().map(SpellSummaryResponse::from)

    @GetMapping("/{spellId}")
    fun get(@PathVariable spellId: String): SpellResponse = SpellResponse.from(spellCatalog.getSpell(spellId))
}
