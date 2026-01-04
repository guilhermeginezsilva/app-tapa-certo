package com.tapacerto.app

import android.content.Context
import android.media.MediaPlayer
import android.media.SoundPool
import android.util.Log

/**
 * Gerenciador centralizado de sons e músicas
 */
class SoundManager private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(10)
        .build()
    private val soundMap = mutableMapOf<String, Int>()
    private var backgroundMusic: MediaPlayer? = null
    private var currentBackgroundMusic: String? = null
    
    init {
        loadSounds()
    }
    
    companion object {
        @Volatile
        private var instance: SoundManager? = null
        
        fun getInstance(context: Context): SoundManager {
            return instance ?: synchronized(this) {
                instance ?: SoundManager(context).also { instance = it }
            }
        }
    }
    
    private fun loadSounds() {
        // Carregar sons de efeito
        try {
            val buttonClickId = soundPool.load(appContext, getResourceId(AppConfig.SOUND_BUTTON_CLICK), 1)
            soundMap[AppConfig.SOUND_BUTTON_CLICK] = buttonClickId
            
            val cardAppearId = soundPool.load(appContext, getResourceId(AppConfig.SOUND_CARD_APPEAR), 1)
            soundMap[AppConfig.SOUND_CARD_APPEAR] = cardAppearId
        } catch (e: Exception) {
            Log.e("SoundManager", "Erro ao carregar sons", e)
        }
    }
    
    private fun getResourceId(name: String): Int {
        return appContext.resources.getIdentifier(name, "raw", appContext.packageName)
    }
    
    fun playSound(soundName: String) {
        soundMap[soundName]?.let { soundId ->
            soundPool.play(soundId, 1.0f, 1.0f, 1, 0, 1.0f)
        }
    }
    
    fun playBackgroundMusic(musicName: String, loop: Boolean) {
        stopBackgroundMusic()
        
        try {
            val resourceId = getResourceId(musicName)
            if (resourceId != 0) {
                MediaPlayer.create(appContext, resourceId)?.let { mediaPlayer ->
                    backgroundMusic = mediaPlayer
                    mediaPlayer.isLooping = loop
                    mediaPlayer.start()
                    currentBackgroundMusic = musicName
                }
            }
        } catch (e: Exception) {
            Log.e("SoundManager", "Erro ao tocar música de fundo: $musicName", e)
        }
    }
    
    fun stopBackgroundMusic() {
        backgroundMusic?.let { music ->
            try {
                music.stop()
                music.release()
            } catch (e: Exception) {
                Log.e("SoundManager", "Erro ao parar música de fundo", e)
            }
        }
        backgroundMusic = null
        currentBackgroundMusic = null
    }
    
    fun pauseBackgroundMusic() {
        backgroundMusic?.takeIf { it.isPlaying }?.pause()
    }
    
    fun resumeBackgroundMusic() {
        backgroundMusic?.takeUnless { it.isPlaying }?.start()
    }
    
    fun isMusicPlaying(): Boolean {
        return backgroundMusic?.isPlaying ?: false
    }
    
    fun setMusicEnabled(enabled: Boolean) {
        if (enabled) {
            resumeBackgroundMusic()
        } else {
            pauseBackgroundMusic()
        }
    }
    
    fun release() {
        stopBackgroundMusic()
        soundPool.release()
        soundMap.clear()
    }
}

