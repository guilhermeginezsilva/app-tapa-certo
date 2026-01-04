package com.tapacerto.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SetupActivity : AppCompatActivity() {
    private lateinit var timePicker: Spinner
    private lateinit var gameModeSpinner: Spinner
    private lateinit var cardsPicker: Spinner
    private lateinit var blinkModeSwitch: Switch
    private lateinit var blinkTimePicker: Spinner
    private lateinit var blinkTimeLabel: TextView
    private lateinit var configPlayersButton: Button
    private lateinit var viewScoreButton: Button
    private lateinit var startButton: Button
    private lateinit var musicToggleButton: ImageButton
    
    private lateinit var gameSettings: GameSettings
    private var players: MutableList<Player> = mutableListOf()
    private lateinit var soundManager: SoundManager
    private lateinit var preferencesManager: PreferencesManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Esconder ActionBar
        supportActionBar?.hide()
        
        // Manter tela ligada
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        setContentView(R.layout.activity_setup)
        
        preferencesManager = PreferencesManager(this)
        soundManager = SoundManager.getInstance(this)
        
        // Carregar configurações salvas
        gameSettings = preferencesManager.loadGameSettings()
        
        // Carregar jogadores
        loadPlayers()
        
        // Verificar se música está habilitada
        if (preferencesManager.isMusicEnabled()) {
            soundManager.playBackgroundMusic(AppConfig.MUSIC_SETUP_BACKGROUND, true)
        }
        
        initializeViews()
        setupListeners()
        loadSettings()
        updateMusicButtonIcon()
    }
    
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // Recarregar jogadores quando receber um novo intent
        loadPlayers()
    }
    
    private fun loadPlayers() {
        // Carregar jogadores do intent ou das preferências salvas
        // Se houver jogadores no intent (vindo da ScoreActivity), usar eles
        val intentPlayers = (intent.getSerializableExtra("players") as? ArrayList<Player>)?.toMutableList()
        val savedPlayers = preferencesManager.loadPlayers()
        players = if (intentPlayers != null && intentPlayers.isNotEmpty()) {
            intentPlayers
        } else if (savedPlayers.isNotEmpty()) {
            savedPlayers.toMutableList()
        } else {
            mutableListOf()
        }
    }
    
    private fun initializeViews() {
        timePicker = findViewById(R.id.timePicker)
        gameModeSpinner = findViewById(R.id.gameModeSpinner)
        cardsPicker = findViewById(R.id.cardsPicker)
        blinkModeSwitch = findViewById(R.id.blinkModeSwitch)
        blinkTimePicker = findViewById(R.id.blinkTimePicker)
        blinkTimeLabel = findViewById(R.id.blinkTimeLabel)
        configPlayersButton = findViewById(R.id.configPlayersButton)
        viewScoreButton = findViewById(R.id.viewScoreButton)
        startButton = findViewById(R.id.startButton)
        musicToggleButton = findViewById(R.id.musicToggleButton)
        
        // Configurar Spinners numéricos
        val navyBlue = android.graphics.Color.parseColor("#000080")
        
        // Spinner de tempo de apresentação (1-10)
        val timeValues = (AppConfig.MIN_PRESENTATION_TIME..AppConfig.MAX_PRESENTATION_TIME).map { it.toString() }
        setupNumericSpinner(timePicker, timeValues, gameSettings.presentationTime.toString(), navyBlue)
        
        // Spinner de quantidade de cartas (2-3)
        val cardsValues = (2..3).map { it.toString() }
        setupNumericSpinner(cardsPicker, cardsValues, gameSettings.numberOfCards.toString(), navyBlue)
        
        // Spinner de tempo piscante (1-5)
        val blinkTimeValues = (AppConfig.MIN_BLINK_TIME..AppConfig.MAX_BLINK_TIME).map { it.toString() }
        setupNumericSpinner(blinkTimePicker, blinkTimeValues, gameSettings.blinkTime.toString(), navyBlue)
        
        // Configurar Spinner de modo de jogo
        setSpinnerTextColor(gameModeSpinner, navyBlue)
        
        // Configurar visibilidade inicial do modo piscante
        updateBlinkModeVisibility()
    }
    
    private fun setupListeners() {
        gameModeSpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                val isMultiplo = position == 1
                cardsPicker.visibility = if (isMultiplo) View.VISIBLE else View.GONE
                findViewById<TextView>(R.id.cardsLabel).visibility = if (isMultiplo) View.VISIBLE else View.GONE
            }
            
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
        
        blinkModeSwitch.setOnCheckedChangeListener { _, _ ->
            updateBlinkModeVisibility()
        }
        
        configPlayersButton.setOnClickListener {
            val intent = Intent(this, PlayersConfigActivity::class.java)
            intent.putExtra("players", ArrayList(players))
            startActivityForResult(intent, 1)
        }
        
        viewScoreButton.setOnClickListener {
            val intent = Intent(this, ViewScoreActivity::class.java)
            intent.putExtra("players", ArrayList(players))
            startActivity(intent)
        }
        
        startButton.setOnClickListener {
            soundManager.playSound(AppConfig.SOUND_BUTTON_CLICK)
            saveSettings()
            // Salvar configurações
            preferencesManager.saveGameSettings(gameSettings)
            val intent = Intent(this, GameActivity::class.java)
            intent.putExtra("gameSettings", gameSettings)
            intent.putExtra("players", ArrayList(players))
            startActivity(intent)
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
    
    private fun updateBlinkModeVisibility() {
        val isBlinkEnabled = blinkModeSwitch.isChecked
        blinkTimePicker.visibility = if (isBlinkEnabled) View.VISIBLE else View.GONE
        blinkTimeLabel.visibility = if (isBlinkEnabled) View.VISIBLE else View.GONE
    }
    
    private fun loadSettings() {
        // Selecionar valor no spinner de tempo
        val timeIndex = (gameSettings.presentationTime - AppConfig.MIN_PRESENTATION_TIME)
        timePicker.setSelection(timeIndex)
        
        gameModeSpinner.setSelection(if (gameSettings.gameMode == GameSettings.GameMode.UNITARIO) 0 else 1)
        
        // Selecionar valor no spinner de cartas
        val cardsIndex = (gameSettings.numberOfCards - 2)
        cardsPicker.setSelection(cardsIndex)
        
        blinkModeSwitch.isChecked = gameSettings.blinkMode
        
        // Selecionar valor no spinner de tempo piscante
        val blinkTimeIndex = (gameSettings.blinkTime - AppConfig.MIN_BLINK_TIME)
        blinkTimePicker.setSelection(blinkTimeIndex)
    }
    
    private fun saveSettings() {
        // Obter valor do spinner de tempo
        val selectedTime = timePicker.selectedItem.toString().toInt()
        gameSettings.presentationTime = selectedTime
        
        gameSettings.gameMode = if (gameModeSpinner.selectedItemPosition == 0) 
            GameSettings.GameMode.UNITARIO 
        else 
            GameSettings.GameMode.MULTIPLO
        
        // Obter valor do spinner de cartas
        val selectedCards = cardsPicker.selectedItem.toString().toInt()
        gameSettings.numberOfCards = selectedCards
        
        gameSettings.blinkMode = blinkModeSwitch.isChecked
        
        // Obter valor do spinner de tempo piscante
        val selectedBlinkTime = blinkTimePicker.selectedItem.toString().toInt()
        gameSettings.blinkTime = selectedBlinkTime
    }
    
    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            players = (data.getSerializableExtra("players") as? ArrayList<Player>)?.toMutableList() ?: mutableListOf()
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
    
    override fun onDestroy() {
        super.onDestroy()
        // Não parar a música aqui, pois pode voltar para esta tela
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
    
    private fun setSpinnerTextColor(spinner: Spinner, color: Int) {
        val adapter = spinner.adapter as? android.widget.ArrayAdapter<*>
        adapter?.let {
            val view = spinner.selectedView
            if (view is TextView) {
                view.setTextColor(color)
            }
        }
        // Criar um adapter customizado com texto branco
        val gameModes = arrayOf(getString(R.string.modo_unitario), getString(R.string.modo_multiplo))
        val customAdapter = object : android.widget.ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            gameModes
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
        customAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = customAdapter
    }
}

