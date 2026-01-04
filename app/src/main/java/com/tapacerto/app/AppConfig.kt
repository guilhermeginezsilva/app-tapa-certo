package com.tapacerto.app

/**
 * Configuração centralizada do aplicativo
 * Aqui ficam os paths dos arquivos de áudio e outras configurações
 */
object AppConfig {
    // Paths dos arquivos de áudio (serão colocados em res/raw/)
    // Nomes dos arquivos sem extensão (Android usa res/raw/)
    const val SOUND_BUTTON_CLICK = "button_click" // button_click.mp3
    const val SOUND_CARD_APPEAR = "card_appear" // card_appear.mp3
    const val MUSIC_SETUP_BACKGROUND = "setup_background" // setup_background.mp3
    const val MUSIC_GAME_BACKGROUND = "game_background" // game_background.mp3
    const val MUSIC_SCORE_BACKGROUND = "score_background" // score_background.mp3
    
    // Configurações de cartas
    const val TOTAL_CARDS = 45
    const val CARD_PREFIX = "card"
    const val CARD_EXTENSION = ".jpg"
    
    // Configurações de tempo
    const val MIN_PRESENTATION_TIME = 1 // segundos
    const val MAX_PRESENTATION_TIME = 10 // segundos
    const val MIN_BLINK_TIME = 1 // segundos
    const val MAX_BLINK_TIME = 5 // segundos
    const val BLINK_VISIBLE_TIME = 1 // segundos (tempo que a carta fica visível no modo piscante)
}

