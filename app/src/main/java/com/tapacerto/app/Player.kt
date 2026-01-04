package com.tapacerto.app

import java.io.Serializable

/**
 * Classe para representar um jogador
 */
data class Player(
    var name: String,
    var score: Int = 0
) : Serializable {
    fun addPoint() {
        score++
    }
}

