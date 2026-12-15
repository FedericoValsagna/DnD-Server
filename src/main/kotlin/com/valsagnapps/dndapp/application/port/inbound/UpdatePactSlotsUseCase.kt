package com.valsagnapps.dndapp.application.port.inbound

import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.CharacterId

interface UpdatePactSlotsUseCase {
    fun updatePactSlotsUsed(id: CharacterId, used: Int): Character
}
