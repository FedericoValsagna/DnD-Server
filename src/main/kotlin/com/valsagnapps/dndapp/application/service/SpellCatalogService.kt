package com.valsagnapps.dndapp.application.service

import com.valsagnapps.dndapp.application.port.inbound.SpellCatalogUseCase
import com.valsagnapps.dndapp.domain.Spell
import com.valsagnapps.dndapp.domain.SpellNotFoundException
import com.valsagnapps.dndapp.domain.spells.SpellCatalog

// El catálogo vive en el dominio como código: no pasa por la base.
class SpellCatalogService : SpellCatalogUseCase {
    override fun listSpells(): List<Spell> = SpellCatalog.all

    override fun getSpell(id: String): Spell = SpellCatalog.find(id) ?: throw SpellNotFoundException(id)
}
