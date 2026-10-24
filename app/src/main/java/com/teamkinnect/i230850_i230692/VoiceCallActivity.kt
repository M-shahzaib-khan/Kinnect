package com.teamkinnect.i230850_i230692

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import java.util.Locale

/**
 * 22 · Voice call – opened from the call button in a Chat (the design shows a call with Ammi,
 * which is what opens when no contact is passed in).
 *  - The timer counts up every second; the halo behind the avatar pulses
 *  - Mute and speaker toggle (white when on); the notes button goes back to the chat; red hangs up
 */
class VoiceCallActivity : AppCompatActivity() {

    private lateinit var tvTimer: TextView
    private lateinit var btnMute: ImageView
    private lateinit var btnSpeaker: ImageView
    private var pulse: ObjectAnimator? = null

    /** When the call started, on the elapsedRealtime clock. */
    private var startedAt = 0L
    private var muted = false
    private var speakerOn = false

    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            val seconds = (SystemClock.elapsedRealtime() - startedAt) / 1000
            tvTimer.text = String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60)
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_voice_call)

        val fromChat = intent.hasExtra(EXTRA_NAME)
        val name = intent.getStringExtra(EXTRA_NAME) ?: getString(R.string.ammi_name)
        val initials = intent.getStringExtra(EXTRA_INITIALS) ?: getString(R.string.ammi_initials)
        val color = intent.getIntExtra(EXTRA_COLOR, R.color.avatar_lm)

        findViewById<TextView>(R.id.tvName).text = name
        findViewById<TextView>(R.id.tvAvatar).apply {
            text = initials
            backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, color))
        }
        // Ammi is a favourite in the design
        findViewById<View>(R.id.ivFavourite).visibility = if (fromChat) View.GONE else View.VISIBLE

        tvTimer = findViewById(R.id.tvTimer)
        btnMute = findViewById(R.id.btnMute)
        btnSpeaker = findViewById(R.id.btnSpeaker)

        // The design catches the call 3:12 in
        val alreadyElapsed = if (fromChat) 0L else DESIGN_ELAPSED_MILLIS
        startedAt = savedInstanceState?.getLong(STATE_STARTED_AT)
            ?: (SystemClock.elapsedRealtime() - alreadyElapsed)
        muted = savedInstanceState?.getBoolean(STATE_MUTED) ?: false
        speakerOn = savedInstanceState?.getBoolean(STATE_SPEAKER) ?: false

        btnMute.setOnClickListener {
            muted = !muted
            showToggles()
        }
        btnSpeaker.setOnClickListener {
            speakerOn = !speakerOn
            showToggles()
        }
        findViewById<View>(R.id.btnChat).setOnClickListener {
            if (fromChat) finish() else startActivity(Intent(this, ChatsActivity::class.java))
        }
        findViewById<View>(R.id.btnEndCall).setOnClickListener { finish() }
        showToggles()

        pulse = ObjectAnimator.ofPropertyValuesHolder(
            findViewById(R.id.halo),
            PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.07f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.07f)
        ).apply {
            duration = 1200
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            start()
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(tick)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(tick)
    }

    override fun onDestroy() {
        pulse?.cancel()
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(STATE_STARTED_AT, startedAt)
        outState.putBoolean(STATE_MUTED, muted)
        outState.putBoolean(STATE_SPEAKER, speakerOn)
    }

    /** Switched-on controls turn white with a teal icon. */
    private fun showToggles() {
        btnMute.setImageResource(if (muted) R.drawable.ic_mic_off else R.drawable.ic_mic)
        btnMute.contentDescription = getString(if (muted) R.string.cd_unmute else R.string.cd_mute)
        btnSpeaker.contentDescription = getString(if (speakerOn) R.string.cd_speaker_off else R.string.cd_speaker_on)
        for ((button, on) in listOf(btnMute to muted, btnSpeaker to speakerOn)) {
            button.isSelected = on
            val tint = ContextCompat.getColor(this, if (on) R.color.primary_teal else R.color.white)
            ImageViewCompat.setImageTintList(button, ColorStateList.valueOf(tint))
        }
    }

    companion object {
        const val EXTRA_NAME = "name"
        const val EXTRA_INITIALS = "initials"
        const val EXTRA_COLOR = "color"

        private const val DESIGN_ELAPSED_MILLIS = (3 * 60 + 12) * 1000L
        private const val STATE_STARTED_AT = "started_at"
        private const val STATE_MUTED = "muted"
        private const val STATE_SPEAKER = "speaker"
    }
}
