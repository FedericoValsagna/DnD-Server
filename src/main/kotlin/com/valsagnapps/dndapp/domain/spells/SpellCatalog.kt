package com.valsagnapps.dndapp.domain.spells

import com.valsagnapps.dndapp.domain.Spell

// Todos los spells del catálogo, ordenados por nivel y nombre. Los del SRD salen de 5e-database (generados con un
// script, ver ../docs/features/spellcasting.md); los del PHB que no son SRD están en PhbSpells.kt, cargados a mano.
object SpellCatalog {
    val all: List<Spell> =
        (
            SRD_CANTRIPS + SRD_LEVEL_1 + SRD_LEVEL_2 + SRD_LEVEL_3 + SRD_LEVEL_4 + SRD_LEVEL_5 + SRD_LEVEL_6 +
                SRD_LEVEL_7 + SRD_LEVEL_8 + SRD_LEVEL_9 + PHB_SPELLS
            )
            .sortedWith(compareBy({ it.level }, { it.name }))

    private val byId: Map<String, Spell> = all.associateBy { it.id }

    fun find(id: String): Spell? = byId[id]
}
