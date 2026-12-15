package com.valsagnapps.dndapp.domain

// Cambios de HP que tienen en cuenta la exhaustion. Muerto por exhaustion 6, el daño no le hace nada (como a cualquier
// muerto) y lo demás (curar, temporales, death saves, revivir) da 409: se sale bajando el nivel de exhaustion.

fun Character.takeDamage(amount: Int, critical: Boolean = false): Character =
    if (Exhaustion.isDeath(exhaustion)) this else copy(hitPoints = hitPoints.takeDamage(amount, critical))

fun Character.changeHitPoints(change: (HitPoints) -> HitPoints): Character {
    if (Exhaustion.isDeath(exhaustion)) {
        throw CombatActionNotAllowedException("the character died of exhaustion: lower the exhaustion level first")
    }
    return copy(hitPoints = change(hitPoints))
}

// Cambia el nivel de exhaustion (0 a 6). Desde 4, el HP máximo es la mitad y el actual baja con él.
fun Character.withExhaustion(level: Int): Character {
    require(level in 0..Exhaustion.MAX) { "exhaustion must be between 0 and ${Exhaustion.MAX}, was $level" }
    return copy(exhaustion = level, hitPoints = hitPoints.withMaxHalved(Exhaustion.halvesHitPointMax(level)))
}
