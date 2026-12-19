package com.valsagnapps.dndapp.application.port.inbound

import com.valsagnapps.dndapp.domain.Character
import com.valsagnapps.dndapp.domain.CharacterId
import com.valsagnapps.dndapp.domain.LandTerrain

interface UpdateLandTerrainUseCase {
    // Elige el terreno del Circle of the Land; null lo quita.
    fun updateLandTerrain(id: CharacterId, terrain: LandTerrain?): Character
}
