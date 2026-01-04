package com.tapacerto.app

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    companion object {
        private const val SPLASH_DURATION = 5000L // 5 segundos
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Esconder ActionBar
        supportActionBar?.hide()
        
        // Manter tela ligada
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        setContentView(R.layout.activity_splash)
        
        // Aguardar 5 segundos e ir para SetupActivity
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, SetupActivity::class.java)
            startActivity(intent)
            finish()
        }, SPLASH_DURATION)
    }
}

