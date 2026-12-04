package com.valsagnapps.dndapp.application.port.inbound

import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.CharacterId

interface UpdateMysticArcanumUseCase {
    fun updateMysticArcanumUsed(id: CharacterId, level: Int, used: Boolean): Character
}
