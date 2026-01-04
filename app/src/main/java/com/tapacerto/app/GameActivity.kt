package com.tapacerto.app

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class GameActivity : AppCompatActivity() {
    private lateinit var gameSettings: GameSettings
    private var players: MutableList<Player> = mutableListOf()
    private lateinit var cardDeck: MutableList<Int>
    private var currentCardIndex = 0
    
    private lateinit var gameContainer: FrameLayout
    private lateinit var countdownText: TextView
    private lateinit var countdownProgressBar: android.widget.ProgressBar
    private lateinit var cardViews: Array<ImageView>
    private val separatorViews = mutableListOf<View>()
    private lateinit var exitButton: Button
    
    private var countdownTimer: CountDownTimer? = null
    private var blinkHandler: Handler? = null
    private var blinkRunnable: Runnable? = null
    private var isBlinking = false
    private var isCardVisible = false
    
    private lateinit var soundManager: SoundManager
    
    private lateinit var musicToggleButton: ImageButton
    private lateinit var preferencesManager: PreferencesManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Esconder ActionBar
        supportActionBar?.hide()
        
        // Manter tela ligada
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        setContentView(R.layout.activity_game)
        
        preferencesManager = PreferencesManager(this)
        soundManager = SoundManager.getInstance(this)
        
        // Verificar se música está habilitada
        if (preferencesManager.isMusicEnabled()) {
            soundManager.playBackgroundMusic(AppConfig.MUSIC_GAME_BACKGROUND, true)
        }
        
        gameSettings = intent.getSerializableExtra("gameSettings") as? GameSettings ?: GameSettings()
        players = (intent.getSerializableExtra("players") as? ArrayList<Player>)?.toMutableList() ?: mutableListOf()
        
        initializeViews()
        setupDeck()
        startNextCard()
    }
    
    private fun initializeViews() {
        gameContainer = findViewById(R.id.gameContainer)
        countdownText = findViewById(R.id.countdownText)
        countdownProgressBar = findViewById(R.id.countdownProgressBar)
        exitButton = findViewById(R.id.exitButton)
        musicToggleButton = findViewById<ImageButton>(R.id.musicToggleButton)
        
        // Obter dimensões da tela
        val displayMetrics = resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels
        val screenHeight = displayMetrics.heightPixels
        
        // Criar ImageViews para as cartas baseado no modo
        cardViews = if (gameSettings.gameMode == GameSettings.GameMode.MULTIPLO) {
            val numCards = gameSettings.numberOfCards
            Array(numCards) { ImageView(this) }.apply {
                if (numCards == 2) {
                    // 2 cartas: uma no quadrante superior, outra no inferior
                    val cardSize = screenWidth.coerceAtMost(screenHeight / 2)
                    val quadrantHeight = screenHeight / 2
                    
                    for (i in 0 until 2) {
                        this[i].apply {
                            scaleType = ImageView.ScaleType.CENTER_INSIDE
                            layoutParams = FrameLayout.LayoutParams(
                                cardSize,
                                cardSize
                            ).apply {
                                leftMargin = (screenWidth - cardSize) / 2
                                topMargin = (quadrantHeight - cardSize) / 2 + (i * quadrantHeight)
                            }
                            visibility = View.GONE
                        }
                        gameContainer.addView(this[i])
                        
                        // Adicionar linha separadora entre as cartas (exceto após a última)
                        if (i < 1) {
                            val separator = View(this@GameActivity).apply {
                                setBackgroundColor(resources.getColor(android.R.color.white, theme))
                                layoutParams = FrameLayout.LayoutParams(
                                    screenWidth,
                                    4
                                ).apply {
                                    leftMargin = 0
                                    topMargin = (i + 1) * quadrantHeight - 2
                                }
                                visibility = View.GONE
                            }
                            separatorViews.add(separator)
                            gameContainer.addView(separator)
                        }
                    }
                } else {
                    // 3 cartas: dividir a tela em 3 quadrantes iguais na vertical
                    val cardSize = screenWidth.coerceAtMost(screenHeight / 3)
                    val quadrantHeight = screenHeight / 3
                    
                    for (i in 0 until 3) {
                        this[i].apply {
                            scaleType = ImageView.ScaleType.CENTER_INSIDE
                            layoutParams = FrameLayout.LayoutParams(
                                cardSize,
                                cardSize
                            ).apply {
                                leftMargin = (screenWidth - cardSize) / 2
                                topMargin = (quadrantHeight - cardSize) / 2 + (i * quadrantHeight)
                            }
                            visibility = View.GONE
                        }
                        gameContainer.addView(this[i])
                        
                        // Adicionar linha separadora entre as cartas (exceto após a última)
                        if (i < 2) {
                            val separator = View(this@GameActivity).apply {
                                setBackgroundColor(resources.getColor(android.R.color.white, theme))
                                layoutParams = FrameLayout.LayoutParams(
                                    screenWidth,
                                    4
                                ).apply {
                                    leftMargin = 0
                                    topMargin = (i + 1) * quadrantHeight - 2
                                }
                                visibility = View.GONE
                            }
                            separatorViews.add(separator)
                            gameContainer.addView(separator)
                        }
                    }
                }
            }
        } else {
            // Modo unitário: 1 carta quadrada centralizada
            val cardSize = screenWidth.coerceAtMost(screenHeight)
            arrayOf(ImageView(this).apply {
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                layoutParams = FrameLayout.LayoutParams(
                    cardSize,
                    cardSize
                ).apply {
                    leftMargin = (screenWidth - cardSize) / 2
                    topMargin = (screenHeight - cardSize) / 2
                }
                visibility = View.GONE
                gameContainer.addView(this)
            })
        }
        
        // Configurar clique no container (para capturar cliques em qualquer lugar)
        gameContainer.setOnClickListener {
            // Não processar clique se estiver no contador
            if (countdownText.visibility == View.VISIBLE) {
                return@setOnClickListener
            }
            onCardClick()
        }
        
        exitButton.setOnClickListener { showExitDialog() }
        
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
    
    private fun setupDeck() {
        cardDeck = (1..AppConfig.TOTAL_CARDS).shuffled().toMutableList()
    }
    
    private fun startNextCard() {
        if (currentCardIndex >= cardDeck.size) {
            // Fim do jogo
            goToScoreScreen()
            return
        }
        
        // Mostrar contador e barra de progresso
        countdownText.visibility = View.VISIBLE
        countdownProgressBar.visibility = View.VISIBLE
        countdownProgressBar.progress = 100  // Começar cheia
        countdownText.text = String.format(Locale.US, "%.2f", gameSettings.presentationTime.toDouble())
        
        // Esconder cartas e separadores
        cardViews.forEach { it.visibility = View.GONE }
        separatorViews.forEach { it.visibility = View.GONE }
        
        val totalTimeMillis = gameSettings.presentationTime * 1000L
        
        // Iniciar contagem regressiva com atualização a cada 10ms para mostrar milésimos
        countdownTimer = object : CountDownTimer(
            totalTimeMillis,
            10L  // Atualizar a cada 10ms para mostrar milésimos
        ) {
            override fun onTick(millisUntilFinished: Long) {
                val totalSeconds = millisUntilFinished / 1000.0
                countdownText.text = String.format(Locale.US, "%.2f", totalSeconds)
                
                // Atualizar barra de progresso (100% no início, 0% no final - esvaziar)
                val progress = ((millisUntilFinished.toFloat() / totalTimeMillis.toFloat()) * 100).toInt()
                countdownProgressBar.progress = progress
            }
            
            override fun onFinish() {
                countdownProgressBar.progress = 0  // Terminar vazia
                showCards()
            }
        }.apply { start() }
    }
    
    private fun showCards() {
        countdownText.visibility = View.GONE
        countdownProgressBar.visibility = View.GONE
        
        // Carregar e mostrar cartas
        val numCards = if (gameSettings.gameMode == GameSettings.GameMode.MULTIPLO) {
            gameSettings.numberOfCards
        } else {
            1
        }
        
        // Esconder todas as cartas e separadores primeiro
        cardViews.forEach { it.visibility = View.GONE }
        separatorViews.forEach { it.visibility = View.GONE }
        
        // Mostrar apenas as cartas necessárias
        for (i in 0 until numCards.coerceAtMost(cardDeck.size - currentCardIndex)) {
            val cardNumber = cardDeck[currentCardIndex + i]
            val resourceName = "${AppConfig.CARD_PREFIX}_${String.format("%03d", cardNumber)}"
            val resourceId = resources.getIdentifier(resourceName, "drawable", packageName)
            
            if (resourceId != 0) {
                cardViews[i].apply {
                    setImageResource(resourceId)
                    visibility = View.VISIBLE
                    alpha = 1.0f
                }
            }
        }
        
        // Mostrar separadores no modo múltiplo
        if (gameSettings.gameMode == GameSettings.GameMode.MULTIPLO) {
            separatorViews.forEach { it.visibility = View.VISIBLE }
        }
        
        // Tocar som de carta aparecendo
        soundManager.playSound(AppConfig.SOUND_CARD_APPEAR)
        
        // Iniciar modo piscante se estiver ativado
        if (gameSettings.blinkMode) {
            isCardVisible = true
            startBlinkMode()
        } else {
            isCardVisible = true
        }
    }
    
    private fun startBlinkMode() {
        if (isBlinking) {
            stopBlinkMode()
        }
        
        isBlinking = true
        blinkHandler = Handler(Looper.getMainLooper())
        
        blinkRunnable = object : Runnable {
            override fun run() {
                if (!isBlinking) return // Parar se o modo piscante foi desativado
                
                if (!isCardVisible) {
                    // Mostrar cartas - manter background preto
                    cardViews.forEach { cardView ->
                        if (cardView.visibility == View.VISIBLE) {
                            cardView.alpha = 1.0f
                        }
                    }
                    // Mostrar separadores no modo múltiplo
                    if (gameSettings.gameMode == GameSettings.GameMode.MULTIPLO) {
                        separatorViews.forEach { it.alpha = 1.0f }
                    }
                    // Manter background preto sempre
                    gameContainer.setBackgroundColor(resources.getColor(android.R.color.black, theme))
                    isCardVisible = true
                    soundManager.playSound(AppConfig.SOUND_CARD_APPEAR)
                    
                    // Agendar para esconder novamente após 1 segundo
                    blinkHandler?.postDelayed(this, AppConfig.BLINK_VISIBLE_TIME * 1000L)
                } else {
                    // Esconder cartas (tela preta)
                    cardViews.forEach { it.alpha = 0.0f }
                    separatorViews.forEach { it.alpha = 0.0f }
                    gameContainer.setBackgroundColor(resources.getColor(android.R.color.black, theme))
                    isCardVisible = false
                    
                    // Agendar para mostrar novamente após o tempo configurado
                    blinkHandler?.postDelayed(this, gameSettings.blinkTime * 1000L)
                }
            }
        }
        
        // Iniciar após 1 segundo (tempo que a carta fica visível)
        blinkHandler?.postDelayed(blinkRunnable!!, AppConfig.BLINK_VISIBLE_TIME * 1000L)
    }
    
    private fun stopBlinkMode() {
        blinkHandler?.removeCallbacks(blinkRunnable ?: return)
        isBlinking = false
        isCardVisible = false
        
        // Restaurar visibilidade normal - manter background preto
        cardViews.forEach { it.alpha = 1.0f }
        if (gameSettings.gameMode == GameSettings.GameMode.MULTIPLO) {
            separatorViews.forEach { it.alpha = 1.0f }
        }
        gameContainer.setBackgroundColor(resources.getColor(android.R.color.black, theme))
    }
    
    private fun onCardClick() {
        countdownTimer?.cancel()
        
        if (gameSettings.blinkMode) {
            stopBlinkMode()
        }
        
        // Avançar para próxima(s) carta(s)
        val numCards = if (gameSettings.gameMode == GameSettings.GameMode.MULTIPLO) {
            gameSettings.numberOfCards
        } else {
            1
        }
        currentCardIndex += numCards
        
        startNextCard()
    }
    
    private fun showExitDialog() {
        val dialog = AlertDialog.Builder(this, R.style.AlertDialogTheme)
            .setTitle(R.string.sair)
            .setMessage(R.string.confirmar_saida)
            .setPositiveButton(R.string.ok) { _, _ ->
                soundManager.stopBackgroundMusic()
                finish()
            }
            .setNegativeButton(R.string.cancelar, null)
            .create()
        
        dialog.setOnShowListener {
            // Garantir que os textos dos botões também fiquem brancos
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(resources.getColor(android.R.color.white, theme))
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(resources.getColor(android.R.color.white, theme))
        }
        
        dialog.show()
    }
    
    private fun goToScoreScreen() {
        countdownTimer?.cancel()
        if (gameSettings.blinkMode) {
            stopBlinkMode()
        }
        
        soundManager.stopBackgroundMusic()
        
        val intent = Intent(this, ScoreActivity::class.java)
        intent.putExtra("players", ArrayList(players))
        startActivity(intent)
        finish()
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
        countdownTimer?.cancel()
        if (gameSettings.blinkMode) {
            stopBlinkMode()
        }
    }
}

