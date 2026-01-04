package com.tapacerto.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.util.TypedValue

class PlayersConfigActivity : AppCompatActivity() {
    private lateinit var playersCountPicker: Spinner
    private lateinit var playersLayout: LinearLayout
    private lateinit var removeAllButton: Button
    private lateinit var resetScoreButton: Button
    private lateinit var okButton: Button
    private lateinit var musicToggleButton: ImageButton
    
    private var players: MutableList<Player> = mutableListOf()
    private val playerNameFields = mutableListOf<EditText>()
    private lateinit var soundManager: SoundManager
    private lateinit var preferencesManager: PreferencesManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Esconder ActionBar
        supportActionBar?.hide()
        
        // Manter tela ligada
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        setContentView(R.layout.activity_players_config)
        
        preferencesManager = PreferencesManager(this)
        soundManager = SoundManager.getInstance(this)
        
        // Continuar música de fundo se estiver habilitada (não reiniciar)
        if (preferencesManager.isMusicEnabled() && !soundManager.isMusicPlaying()) {
            soundManager.playBackgroundMusic(AppConfig.MUSIC_SETUP_BACKGROUND, true)
        }
        
        // Carregar jogadores salvos ou do intent
        val savedPlayers = preferencesManager.loadPlayers()
        players = (intent.getSerializableExtra("players") as? ArrayList<Player>)?.toMutableList() 
            ?: if (savedPlayers.isNotEmpty()) savedPlayers.toMutableList() else mutableListOf()
        
        initializeViews()
        setupListeners()
        loadPlayers()
        updateMusicButtonIcon()
    }
    
    private fun initializeViews() {
        playersCountPicker = findViewById(R.id.playersCountPicker)
        playersLayout = findViewById(R.id.playersLayout)
        removeAllButton = findViewById(R.id.removeAllButton)
        resetScoreButton = findViewById(R.id.resetScoreButton)
        okButton = findViewById(R.id.okButton)
        musicToggleButton = findViewById(R.id.musicToggleButton)
        
        // Configurar Spinner de quantidade de jogadores
        val navyBlue = android.graphics.Color.parseColor("#000080")
        val countValues = listOf("2", "3")
        val initialCount = if (players.isEmpty()) 2 else players.size
        setupNumericSpinner(playersCountPicker, countValues, initialCount.toString(), navyBlue)
    }
    
    private fun setupListeners() {
        playersCountPicker.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                val count = (2..3).elementAt(position)
                updatePlayersFields(count)
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
        
        removeAllButton.setOnClickListener {
            players.clear()
            playersLayout.removeAllViews()
            playerNameFields.clear()
            playersCountPicker.setSelection(0) // Selecionar 2 jogadores
            updatePlayersFields(2)
        }
        
        resetScoreButton.setOnClickListener {
            // Zerar pontuação de todos os jogadores
            players.forEach { it.score = 0 }
            // Atualizar campos se necessário
            updatePlayersFields(playersCountPicker.selectedItem.toString().toInt())
        }
        
        okButton.setOnClickListener {
            savePlayers()
            // Salvar jogadores (sem pontuação) nas preferências
            preferencesManager.savePlayers(players.map { Player(it.name) }) // Salvar apenas nomes
            val intent = Intent()
            intent.putExtra("players", ArrayList(players))
            setResult(RESULT_OK, intent)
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
    
    private fun updatePlayersFields(count: Int) {
        playersLayout.removeAllViews()
        playerNameFields.clear()
        
        for (i in 0 until count) {
            val label = TextView(this).apply {
                text = "${getString(R.string.jogador)} ${i + 1}:"
                textSize = 18f
                setTextColor(android.graphics.Color.parseColor("#000080"))
                setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(12, if (i == 0) 16 else 0, 12, 4)
                setBackgroundResource(R.drawable.glass_background)
                
                // Adicionar margem superior para separar grupos de jogadores (exceto o primeiro)
                if (i > 0) {
                    val layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        topMargin = 32.dpToPx()
                    }
                    this.layoutParams = layoutParams
                }
            }
            
            val nameField = EditText(this).apply {
                hint = getString(R.string.nome_jogador)
                textSize = 16f
                setTextColor(android.graphics.Color.parseColor("#000080"))
                setPadding(12, 8, 12, 8)
                setBackgroundResource(R.drawable.glass_background)
                setHintTextColor(android.graphics.Color.parseColor("#80000080"))
                
                // Preencher com nome existente se houver
                if (i < players.size && players[i] != null) {
                    setText(players[i].name)
                }
            }
            
            playersLayout.addView(label)
            playersLayout.addView(nameField)
            playerNameFields.add(nameField)
        }
    }
    
    private fun loadPlayers() {
        if (players.isNotEmpty()) {
            updatePlayersFields(players.size)
        } else {
            updatePlayersFields(2)
        }
    }
    
    private fun savePlayers() {
        val savedPlayers = players.toList() // Backup para manter pontuações
        players.clear()
        val count = playersCountPicker.selectedItem.toString().toInt()
        
        for (i in 0 until count.coerceAtMost(playerNameFields.size)) {
            var name = playerNameFields[i].text.toString().trim()
            if (name.isEmpty()) {
                name = "${getString(R.string.jogador)} ${i + 1}"
            }
            
            // Manter pontuação se o jogador já existir (mesmo nome)
            val existingPlayer = savedPlayers.find { it.name == name }
            if (existingPlayer != null) {
                players.add(existingPlayer)
            } else {
                players.add(Player(name))
            }
        }
    }
    
    private fun setupNumericSpinner(spinner: Spinner, values: List<String>, selectedValue: String, color: Int) {
        val adapter = object : android.widget.ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            values
        ) {
            override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                if (view is TextView) {
                    view.setTextColor(color)
                }
                return view
            }
            
            override fun getDropDownView(position: Int, convertView: View?, parent: android.view.ViewGroup): View {
                val view = super.getDropDownView(position, convertView, parent)
                if (view is TextView) {
                    view.setTextColor(color)
                    view.setBackgroundColor(android.graphics.Color.parseColor("#CCFFFFFF")) // Fundo glass para dropdown
                }
                return view
            }
        }
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        
        // Selecionar o valor inicial
        val index = values.indexOf(selectedValue)
        if (index >= 0) {
            spinner.setSelection(index)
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
    
    private fun Int.dpToPx(): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            this.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}

