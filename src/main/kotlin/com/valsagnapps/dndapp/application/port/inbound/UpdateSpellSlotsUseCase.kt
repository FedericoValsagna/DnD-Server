package com.valsagnapps.dndapp.application.port.inbound

import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.CharacterId

interface UpdateSpellSlotsUseCase {
    fun updateSpellSlotsUsed(id: CharacterId, level: Int, used: Int): Character
}
