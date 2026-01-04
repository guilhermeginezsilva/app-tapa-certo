package com.tapacerto.app

import android.content.Context
import android.content.SharedPreferences

/**
 * Gerenciador de preferências do aplicativo
 */
class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    companion object {
        private const val PREFS_NAME = "TapaCertoPrefs"
        private const val KEY_MUSIC_ENABLED = "music_enabled"
        private const val KEY_PRESENTATION_TIME = "presentation_time"
        private const val KEY_GAME_MODE = "game_mode"
        private const val KEY_NUMBER_OF_CARDS = "number_of_cards"
        private const val KEY_BLINK_MODE = "blink_mode"
        private const val KEY_BLINK_TIME = "blink_time"
        private const val KEY_PLAYERS_COUNT = "players_count"
        private const val KEY_PLAYER_NAME_PREFIX = "player_name_"
    }
    
    // Música
    fun isMusicEnabled(): Boolean = prefs.getBoolean(KEY_MUSIC_ENABLED, true)
    
    fun setMusicEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MUSIC_ENABLED, enabled).apply()
    }
    
    // Configurações do jogo
    fun saveGameSettings(settings: GameSettings) {
        prefs.edit().apply {
            putInt(KEY_PRESENTATION_TIME, settings.presentationTime)
            putString(KEY_GAME_MODE, settings.gameMode.name)
            putInt(KEY_NUMBER_OF_CARDS, settings.numberOfCards)
            putBoolean(KEY_BLINK_MODE, settings.blinkMode)
            putInt(KEY_BLINK_TIME, settings.blinkTime)
            apply()
        }
    }
    
    fun loadGameSettings(): GameSettings {
        return GameSettings(
            presentationTime = prefs.getInt(KEY_PRESENTATION_TIME, 1), // Padrão 1s
            gameMode = try {
                GameSettings.GameMode.valueOf(prefs.getString(KEY_GAME_MODE, GameSettings.GameMode.UNITARIO.name) ?: GameSettings.GameMode.UNITARIO.name)
            } catch (e: Exception) {
                GameSettings.GameMode.UNITARIO
            },
            numberOfCards = prefs.getInt(KEY_NUMBER_OF_CARDS, 2),
            blinkMode = prefs.getBoolean(KEY_BLINK_MODE, false),
            blinkTime = prefs.getInt(KEY_BLINK_TIME, 2)
        )
    }
    
    // Jogadores (apenas nomes, sem pontuação)
    fun savePlayers(players: List<Player>) {
        prefs.edit().apply {
            putInt(KEY_PLAYERS_COUNT, players.size)
            players.forEachIndexed { index, player ->
                putString("$KEY_PLAYER_NAME_PREFIX$index", player.name)
            }
            apply()
        }
    }
    
    fun loadPlayers(): List<Player> {
        val count = prefs.getInt(KEY_PLAYERS_COUNT, 0)
        if (count == 0) return emptyList()
        
        return (0 until count).mapNotNull { index ->
            val name = prefs.getString("$KEY_PLAYER_NAME_PREFIX$index", null)
            name?.let { Player(it) }
        }
    }
}

