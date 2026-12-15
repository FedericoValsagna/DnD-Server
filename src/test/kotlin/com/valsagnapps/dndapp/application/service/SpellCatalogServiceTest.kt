package com.valsagnapps.dndapp.application.service

import com.valsagnapps.dndapp.domain.SpellNotFoundException
import com.valsagnapps.dndapp.domain.spells.SpellCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SpellCatalogServiceTest {
    private val service = SpellCatalogService()

    @Test
    fun `lists the whole catalog`() {
        assertEquals(SpellCatalog.all, service.listSpells())
    }

    @Test
    fun `gets a spell by id`() {
        assertEquals("Fireball", service.getSpell("FIREBALL").name)
    }

    @Test
    fun `fails for an unknown spell`() {
        assertFailsWith<SpellNotFoundException> { service.getSpell("NOPE") }
    }
}
