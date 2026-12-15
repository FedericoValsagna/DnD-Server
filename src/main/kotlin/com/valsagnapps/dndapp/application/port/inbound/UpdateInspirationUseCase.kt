package com.valsagnapps.dndapp.application.port.inbound

import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.CharacterId

interface UpdateInspirationUseCase {
    fun updateInspiration(id: CharacterId, inspiration: Boolean): Character
}
