package com.valsagnapps.dndapp.domain

// Niveles de exhaustion (PHB, apéndice A), de 0 a 6. El server calcula los efectos con número: velocidad a la mitad
// (2+), HP máximo a la mitad (4+), velocidad 0 (5+) y muerte (6). Las desventajas no se muestran.
object Exhaustion {
    const val MAX = 6
    private const val HALF_SPEED_LEVEL = 2
    private const val HALF_HIT_POINTS_LEVEL = 4
    private const val NO_SPEED_LEVEL = 5

    fun halvesHitPointMax(level: Int): Boolean = level >= HALF_HIT_POINTS_LEVEL

    fun isDeath(level: Int): Boolean = level >= MAX

    // La mitad redondeada abajo.
    fun speed(level: Int, speed: Int): Int = when {
        level >= NO_SPEED_LEVEL -> 0
        level >= HALF_SPEED_LEVEL -> speed / 2
        else -> speed
    }
}
