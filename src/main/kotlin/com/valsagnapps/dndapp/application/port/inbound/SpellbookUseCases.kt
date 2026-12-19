package com.valsagnapps.dndapp.application.port.inbound

import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.CharacterClass
import com.valsagnapps.dndapp.domain.CharacterId

// Spellbook de una clase lanzadora. Las reglas violadas tiran SpellbookRuleException; un spell que no existe,
// SpellNotFoundException.
interface AddSpellUseCase {
    fun addSpell(
        id: CharacterId,
        characterClass: CharacterClass,
        spellId: String,
        extra: Boolean,
        note: String?,
    ): Character
}

interface PrepareSpellUseCase {
    fun updatePrepared(id: CharacterId, characterClass: CharacterClass, spellId: String, prepared: Boolean): Character
}

interface RemoveSpellUseCase {
    fun removeSpell(id: CharacterId, characterClass: CharacterClass, spellId: String): Character
}

interface UpdateMysticArcanumSpellUseCase {
    // null quita el spell elegido.
    fun updateMysticArcanumSpell(id: CharacterId, level: Int, spellId: String?): Character
}
