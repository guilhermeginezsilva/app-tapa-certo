package com.tapacerto.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ViewScoreActivity : AppCompatActivity() {
    private var players: MutableList<Player> = mutableListOf()
    private lateinit var scoresLayout: LinearLayout
    private lateinit var backButton: Button
    private lateinit var musicToggleButton: ImageButton
    private lateinit var soundManager: SoundManager
    private lateinit var preferencesManager: PreferencesManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Esconder ActionBar
        supportActionBar?.hide()
        
        // Manter tela ligada
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        setContentView(R.layout.activity_view_score)
        
        preferencesManager = PreferencesManager(this)
        soundManager = SoundManager.getInstance(this)
        
        // Verificar se música está habilitada
        if (preferencesManager.isMusicEnabled()) {
            soundManager.playBackgroundMusic(AppConfig.MUSIC_SETUP_BACKGROUND, true)
        }
        
        players = (intent.getSerializableExtra("players") as? ArrayList<Player>)?.toMutableList() ?: mutableListOf()
        
        initializeViews()
        setupListeners()
        displayScores()
        updateMusicButtonIcon()
    }
    
    private fun initializeViews() {
        scoresLayout = findViewById(R.id.scoresLayout)
        backButton = findViewById(R.id.backButton)
        musicToggleButton = findViewById(R.id.musicToggleButton)
    }
    
    private fun setupListeners() {
        backButton.setOnClickListener {
            finish()
        }
        
        musicToggleButton.setOnClickListener {
            val isEnabled = preferencesManager.isMusicEnabled()
            preferencesManager.setMusicEnabled(!isEnabled)
            soundManager.setMusicEnabled(!isEnabled)
            updateMusicButtonIcon()
        }
    }
    
    private fun updateMusicButtonIcon() {
        val iconRes = if (preferencesManager.isMusicEnabled() && soundManager.isMusicPlaying()) {
            android.R.drawable.ic_media_pause
        } else {
            android.R.drawable.ic_media_play
        }
        musicToggleButton.setImageResource(iconRes)
    }
    
    private fun displayScores() {
        scoresLayout.removeAllViews()
        
        if (players.isEmpty()) {
            TextView(this).apply {
                text = getString(R.string.sem_jogadores)
                textSize = 18f
                setTextColor(android.graphics.Color.parseColor("#000080"))
                setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(12, 16, 12, 4)
                setBackgroundResource(R.drawable.glass_background)
            }.also { scoresLayout.addView(it) }
        } else {
            players.forEachIndexed { index, player ->
                val container = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(12, if (index == 0) 0 else 32.dpToPx(), 12, 0)
                    setBackgroundResource(R.drawable.glass_background)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        if (index > 0) {
                            topMargin = 16.dpToPx()
                        }
                    }
                }
                
                val label = TextView(this).apply {
                    text = "${player.name}:"
                    textSize = 18f
                    setTextColor(android.graphics.Color.parseColor("#000080"))
                    setTypeface(null, android.graphics.Typeface.BOLD)
                    setPadding(12, 12, 12, 4)
                }
                
                val scoreText = TextView(this).apply {
                    text = "${player.score} ${getString(R.string.pontos)}"
                    textSize = 20f
                    setTextColor(android.graphics.Color.parseColor("#000080"))
                    setTypeface(null, android.graphics.Typeface.BOLD)
                    setPadding(12, 4, 12, 12)
                }
                
                container.addView(label)
                container.addView(scoreText)
                scoresLayout.addView(container)
            }
        }
    }
    
    private fun Int.dpToPx(): Int {
        return android.util.TypedValue.applyDimension(
            android.util.TypedValue.COMPLEX_UNIT_DIP,
            this.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
    
    override fun onPause() {
        super.onPause()
        // Pausar música quando a activity vai para background (app vai para background)
        if (preferencesManager.isMusicEnabled() && soundManager.isMusicPlaying()) {
            soundManager.pauseBackgroundMusic()
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Retomar música quando a activity volta para foreground
        if (preferencesManager.isMusicEnabled()) {
            if (!soundManager.isMusicPlaying()) {
                // Se não está tocando, tentar retomar ou iniciar
                soundManager.resumeBackgroundMusic()
                // Se ainda não está tocando após retomar, iniciar nova música
                if (!soundManager.isMusicPlaying()) {
                    soundManager.playBackgroundMusic(AppConfig.MUSIC_SETUP_BACKGROUND, true)
                }
            }
        }
        updateMusicButtonIcon()
    }
}

