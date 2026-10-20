package com.teamkinnect.i230850_i230692

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

/**
 * 12 · Your story – shown after sharing from the Story editor.
 *  - The story plays once (hold the photo to pause) while viewers' hearts drift up the left side
 *  - Seen by lists who watched; Create opens the Camera; Highlight toggles; Send opens the share sheet
 *  - More offers Save photo and Delete story
 */
class YourStoryActivity : AppCompatActivity() {

    private lateinit var heartLane: FrameLayout
    private lateinit var ivHighlight: ImageView
    private lateinit var tvHighlight: TextView
    private var timer: ObjectAnimator? = null
    private var highlighted = false

    private val handler = Handler(Looper.getMainLooper())
    private val spawnHeart = object : Runnable {
        override fun run() {
            floatHeart()
            handler.postDelayed(this, HEART_INTERVAL_MILLIS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_your_story)

        heartLane = findViewById(R.id.heartLane)
        ivHighlight = findViewById(R.id.ivHighlight)
        tvHighlight = findViewById(R.id.tvHighlight)

        // Freshly shared stories say "Just now" and the audience picked in the editor
        val audience = intent.getStringExtra(EXTRA_AUDIENCE) ?: getString(R.string.audience_close_friends)
        val age = getString(if (intent.hasExtra(EXTRA_AUDIENCE)) R.string.just_now else R.string.story_age_mine)
        findViewById<TextView>(R.id.tvStoryMeta).text = getString(R.string.story_meta, age, audience)

        findViewById<View>(R.id.btnClose).setOnClickListener { finish() }
        holdToPause(findViewById(R.id.storyCanvas))

        findViewById<View>(R.id.btnSeenBy).setOnClickListener { showViewers(it) }
        findViewById<View>(R.id.btnCreate).setOnClickListener {
            startActivity(Intent(this, CameraActivity::class.java))
        }
        findViewById<View>(R.id.btnHighlight).setOnClickListener {
            highlighted = !highlighted
            showHighlight()
        }
        findViewById<View>(R.id.btnSend).setOnClickListener {
            val share = Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, getString(R.string.story_share_text))
            startActivity(Intent.createChooser(share, getString(R.string.story_send)))
        }
        findViewById<View>(R.id.btnMore).setOnClickListener { showMoreMenu(it) }

        highlighted = savedInstanceState?.getBoolean(STATE_HIGHLIGHTED) ?: false
        showHighlight()

        val progress = findViewById<ProgressBar>(R.id.storyProgress)
        timer = ObjectAnimator.ofInt(progress, "progress", 0, progress.max).apply {
            duration = STORY_MILLIS
            interpolator = LinearInterpolator()
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    finish()
                }
            })
            start()
        }
    }

    override fun onResume() {
        super.onResume()
        timer?.resume()
        handler.post(spawnHeart)
    }

    override fun onPause() {
        super.onPause()
        timer?.pause()
        handler.removeCallbacks(spawnHeart)
    }

    override fun onDestroy() {
        timer?.removeAllListeners()
        timer?.cancel()
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_HIGHLIGHTED, highlighted)
    }

    private fun showHighlight() {
        ivHighlight.setImageResource(if (highlighted) R.drawable.ic_heart else R.drawable.ic_heart_outline)
        tvHighlight.setText(if (highlighted) R.string.story_highlighted else R.string.story_highlight)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun holdToPause(canvas: View) {
        canvas.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> timer?.pause()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> timer?.resume()
            }
            true
        }
    }

    private fun showViewers(anchor: View) {
        val menu = PopupMenu(this, anchor)
        listOf(R.string.comment_ak_name, R.string.comment_lm_name, R.string.story_of_name)
            .forEachIndexed { i, name -> menu.menu.add(0, i, i, name) }
        timer?.pause()
        menu.setOnDismissListener { timer?.resume() }
        menu.show()
    }

    private fun showMoreMenu(anchor: View) {
        val menu = PopupMenu(this, anchor)
        menu.menu.add(0, MENU_SAVE, 0, R.string.story_save)
        menu.menu.add(0, MENU_DELETE, 1, R.string.story_delete)
        timer?.pause()
        menu.setOnDismissListener { timer?.resume() }
        menu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                MENU_SAVE -> Toast.makeText(this, R.string.saved_to_gallery, Toast.LENGTH_SHORT).show()
                MENU_DELETE -> finish()
            }
            true
        }
        menu.show()
    }

    /** One Love bubble rising from the bottom of the heart lane, wobbling sideways as it fades. */
    private fun floatHeart() {
        val size = resources.getDimensionPixelSize(R.dimen.heart_bubble_size)
        if (heartLane.width < size) return
        val heart = ImageView(this).apply {
            setImageResource(R.drawable.ic_react_love)
            layoutParams = FrameLayout.LayoutParams(size, size).apply {
                gravity = Gravity.BOTTOM or Gravity.START
            }
            translationX = Random.nextInt(0, heartLane.width - size + 1).toFloat()
        }
        heartLane.addView(heart)

        val rise = resources.getDimension(R.dimen.heart_float_distance)
        heart.animate()
            .translationY(-rise)
            .translationXBy((Random.nextFloat() - 0.5f) * size)
            .scaleX(0.8f).scaleY(0.8f)
            .alpha(0f)
            .setDuration(2200)
            .withEndAction { heartLane.removeView(heart) }
            .start()
    }

    companion object {
        /** Audience label chosen in the Story editor (Your story / Close friends). */
        const val EXTRA_AUDIENCE = "audience"

        private const val STORY_MILLIS = 8000L
        private const val HEART_INTERVAL_MILLIS = 450L
        private const val STATE_HIGHLIGHTED = "highlighted"
        private const val MENU_SAVE = 1
        private const val MENU_DELETE = 2
    }
}
