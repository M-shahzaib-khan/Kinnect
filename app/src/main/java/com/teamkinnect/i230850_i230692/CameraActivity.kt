package com.teamkinnect.i230850_i230692

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

/**
 * 09 · Camera – opened from Create story on Home and Camera on Create post.
 *  - Shutter flashes the viewfinder and opens the Story editor
 *  - Flash toggles on / off, flip spins the viewfinder over, effects clears its new-effects dot
 *  - Gallery thumbnail opens the Photo picker, close returns
 *  - TEXT / LIVE / STORY / POST / BOOMERANG move the white bar; STORY is active at first
 */
class CameraActivity : AppCompatActivity() {

    private lateinit var modes: ViewGroup
    private var activeMode = MODE_STORY
    // The design shows the plain bolt, so flash starts on
    private var flashOn = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camera)

        findViewById<View>(R.id.btnClose).setOnClickListener { finish() }
        findViewById<View>(R.id.btnGallery).setOnClickListener {
            startActivity(Intent(this, PhotoPickerActivity::class.java))
        }

        val shutterFlash = findViewById<View>(R.id.shutterFlash)
        findViewById<View>(R.id.btnShutter).setOnClickListener {
            shutterFlash.animate().cancel()
            shutterFlash.alpha = 0.9f
            shutterFlash.animate().alpha(0f).setDuration(250).withEndAction {
                startActivity(Intent(this, StoryEditorActivity::class.java))
            }.start()
        }

        val btnFlash = findViewById<ImageView>(R.id.btnFlash)
        btnFlash.setOnClickListener {
            flashOn = !flashOn
            showFlash(btnFlash)
        }

        val viewfinder = findViewById<View>(R.id.ivViewfinder)
        findViewById<View>(R.id.btnFlip).setOnClickListener { button ->
            button.animate().rotationBy(180f).setDuration(300).start()
            viewfinder.animate().cancel()
            viewfinder.rotationY = 0f
            viewfinder.animate().rotationY(180f).setDuration(350).withEndAction {
                viewfinder.rotationY = 0f
            }.start()
        }

        val effectsDot = findViewById<View>(R.id.effectsDot)
        findViewById<View>(R.id.btnEffects).setOnClickListener { effectsDot.visibility = View.GONE }

        modes = findViewById(R.id.modes)
        for (i in 0 until modes.childCount) {
            modes.getChildAt(i).setOnClickListener { selectMode(i) }
        }

        savedInstanceState?.let {
            activeMode = it.getInt(STATE_MODE, MODE_STORY)
            flashOn = it.getBoolean(STATE_FLASH, true)
        }
        selectMode(activeMode)
        showFlash(btnFlash)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_MODE, activeMode)
        outState.putBoolean(STATE_FLASH, flashOn)
    }

    private fun selectMode(index: Int) {
        activeMode = index
        for (i in 0 until modes.childCount) {
            val mode = modes.getChildAt(i) as ViewGroup
            val active = i == index
            // child 0 = label, child 1 = indicator bar
            (mode.getChildAt(0) as TextView).setTextColor(
                ContextCompat.getColor(this, if (active) R.color.white else R.color.camera_mode_idle)
            )
            mode.getChildAt(1).visibility = if (active) View.VISIBLE else View.INVISIBLE
        }
    }

    private fun showFlash(button: ImageView) {
        button.setImageResource(if (flashOn) R.drawable.ic_flash else R.drawable.ic_flash_off)
        button.contentDescription = getString(if (flashOn) R.string.cd_flash_on else R.string.cd_flash_off)
    }

    private companion object {
        const val MODE_STORY = 2
        const val STATE_MODE = "mode"
        const val STATE_FLASH = "flash"
    }
}
