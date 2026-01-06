package com.example.bmicalculator

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Use a Handler associated with the main thread to safely update the UI
        Handler(Looper.getMainLooper()).postDelayed({
                // Create an intent to start MainActivity
                val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        // Finish the splash activity so the user can't go back to it
        finish()
        }, SPLASH_DURATION)
    }

    companion object {
        // Define the duration in milliseconds (L for Long)
        private const val SPLASH_DURATION = 2500L
    }
}
