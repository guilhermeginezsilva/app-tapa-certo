package com.tapacerto.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class ScoreActivity : AppCompatActivity() {
    private var players: MutableList<Player> = mutableListOf()
    private lateinit var scoresLayout: LinearLayout
    private lateinit var backToSetupButton: Button
    
    private lateinit var soundManager: SoundManager
    private val playerCheckboxes = mutableListOf<CheckBox>()
    private var selectedPlayerIndex: Int? = null
    
    private lateinit var musicToggleButton: ImageButton
    private lateinit var preferencesManager: PreferencesManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Esconder ActionBar
        supportActionBar?.hide()
        
        // Manter tela ligada
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        setContentView(R.layout.activity_score)
        
        preferencesManager = PreferencesManager(this)
        soundManager = SoundManager.getInstance(this)
        
        // Verificar se música está habilitada
        if (preferencesManager.isMusicEnabled()) {
            soundManager.playBackgroundMusic(AppConfig.MUSIC_SCORE_BACKGROUND, true)
        }
        
        players = (intent.getSerializableExtra("players") as? ArrayList<Player>)?.toMutableList() ?: mutableListOf()
        
        initializeViews()
        setupListeners()
        displayScores()
    }
    
    private fun initializeViews() {
        scoresLayout = findViewById(R.id.scoresLayout)
        backToSetupButton = findViewById(R.id.backToSetupButton)
        musicToggleButton = findViewById(R.id.musicToggleButton)
    }
    
    private fun setupListeners() {
        backToSetupButton.setOnClickListener {
            if (players.isNotEmpty() && selectedPlayerIndex == null) {
                // Mostrar alerta se não selecionou jogador
                AlertDialog.Builder(this)
                    .setTitle("Atenção")
                    .setMessage("Por favor, selecione o jogador vencedor antes de continuar.")
                    .setPositiveButton("OK", null)
                    .show()
                return@setOnClickListener
            }
            
            // Adicionar ponto ao jogador selecionado
            selectedPlayerIndex?.let { index ->
                if (index < players.size) {
                    players[index].addPoint()
                }
            }
            
            soundManager.stopBackgroundMusic()
            
            // Voltar para o SetupActivity existente sem criar uma nova activity
            val intent = Intent(this, SetupActivity::class.java).apply {
                putExtra("players", ArrayList(players))
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }
        
        musicToggleButton.setOnClickListener {
            val isEnabled = preferencesManager.isMusicEnabled()
            preferencesManager.setMusicEnabled(!isEnabled)
            soundManager.setMusicEnabled(!isEnabled)
            updateMusicButtonIcon()
        }
        
        updateMusicButtonIcon()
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
        playerCheckboxes.clear()
        selectedPlayerIndex = null
        
        if (players.isEmpty()) {
            TextView(this).apply {
                text = getString(R.string.sem_jogadores)
                textSize = 18f
                setTextColor(resources.getColor(android.R.color.white, theme))
                setPadding(16, 16, 16, 16)
            }.also { scoresLayout.addView(it) }
            backToSetupButton.isEnabled = true
        } else {
            // Título
            TextView(this).apply {
                text = "Selecione o jogador vencedor:"
                textSize = 18f
                setTextColor(resources.getColor(android.R.color.white, theme))
                setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(16, 8, 16, 16)
            }.also { scoresLayout.addView(it) }
            
            // Criar checkboxes para cada jogador
            players.forEachIndexed { index, player ->
                val container = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    setPadding(16, 12, 16, 12)
                    setBackgroundColor(resources.getColor(R.color.setup_card_background, theme))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        setMargins(0, 0, 0, 8)
                    }
                }
                
                val checkbox = CheckBox(this).apply {
                    text = "${player.name}: ${player.score} ${getString(R.string.pontos)}"
                    textSize = 18f
                    setTextColor(resources.getColor(android.R.color.white, theme))
                    setOnCheckedChangeListener { _, isChecked ->
                        if (isChecked) {
                            // Desmarcar outros checkboxes
                            playerCheckboxes.forEachIndexed { i, cb ->
                                if (i != index) {
                                    cb.isChecked = false
                                }
                            }
                            selectedPlayerIndex = index
                            backToSetupButton.isEnabled = true
                            backToSetupButton.alpha = 1.0f
                        } else {
                            if (selectedPlayerIndex == index) {
                                selectedPlayerIndex = null
                                backToSetupButton.isEnabled = false
                                backToSetupButton.alpha = 0.5f
                            }
                        }
                    }
                }
                
                playerCheckboxes.add(checkbox)
                container.addView(checkbox)
                scoresLayout.addView(container)
            }
            
            backToSetupButton.isEnabled = false
            backToSetupButton.alpha = 0.5f
        }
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
        if (preferencesManager.isMusicEnabled() && !soundManager.isMusicPlaying()) {
            soundManager.resumeBackgroundMusic()
        }
        updateMusicButtonIcon()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // Não parar música aqui, pois pode voltar para setup
    }
}


