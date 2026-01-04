package com.tapacerto.app

import java.io.Serializable

/**
 * Classe para armazenar as configurações do jogo
 */
data class GameSettings(
    var presentationTime: Int = 5, // segundos
    var gameMode: GameMode = GameMode.UNITARIO,
    var numberOfCards: Int = 2, // para modo múltiplo
    var blinkMode: Boolean = false,
    var blinkTime: Int = 2 // segundos
) : Serializable {
    enum class GameMode {
        UNITARIO,
        MULTIPLO
    }
}

