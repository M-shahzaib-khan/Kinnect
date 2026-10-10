package com.teamkinnect.i230850_i230692

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

/**
 * 01 · Splash
 */
@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())

    private var user: User? = null

    private val openNext = Runnable {
        if (Db.uid != null) {
            openSignedIn(user)
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
        }
        // Splash is finished so Back from Log in never returns here
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        loadCurrentUser { user = it }
        handler.postDelayed(openNext, SPLASH_DELAY_MS)
    }

    override fun onDestroy() {
        // If the user leaves during the splash, Log in should not pop open afterwards
        handler.removeCallbacks(openNext)
        super.onDestroy()
    }

    private companion object {
        const val SPLASH_DELAY_MS = 5000L
    }
}
