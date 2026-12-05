package com.valsagnapps.dndapp.application.port.inbound

import com.valsagnapps.dndapp.domain.Spell

interface SpellCatalogUseCase {
    // Catálogo de spells del PHB, ordenado por nivel y nombre.
    fun listSpells(): List<Spell>

    // Lanza SpellNotFoundException si el id no existe.
    fun getSpell(id: String): Spell
}
