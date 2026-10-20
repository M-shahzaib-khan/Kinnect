package com.teamkinnect.i230850_i230692

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources

/**
 * 11 · Story viewer – opened from Omar's story card on Home.
 *  - Each frame plays for a few seconds, filling its progress segment; the last one closes the viewer
 *  - Tap the right half for the next frame, the left half for the previous one; hold to pause
 *  - Typing a message pauses the story; Send clears it and confirms
 *  - Like / Love / Haha float up from their buttons
 *  - Omar's avatar or name opens his profile
 */
class StoryViewerActivity : AppCompatActivity() {

    /** Omar's four frames; the design opens on the third. */
    private val frames = listOf(
        R.string.story_of_frame_1, R.string.story_of_frame_2,
        R.string.story_of_frame_3, R.string.story_of_frame_4
    )
    private var current = 2

    private lateinit var tvSticker: TextView
    private lateinit var etMessage: EditText
    private lateinit var segments: List<ProgressBar>
    private var timer: ObjectAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_story_viewer)

        tvSticker = findViewById(R.id.tvSticker)
        etMessage = findViewById(R.id.etMessage)

        val bars = findViewById<LinearLayout>(R.id.progressBars)
        val gap = resources.getDimensionPixelSize(R.dimen.story_segment_gap)
        segments = frames.indices.map { i ->
            ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
                progressDrawable = AppCompatResources.getDrawable(context, R.drawable.bg_story_progress)
                max = PROGRESS_MAX
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                    if (i > 0) marginStart = gap
                }
                bars.addView(this)
            }
        }

        findViewById<View>(R.id.btnClose).setOnClickListener { finish() }
        val openAuthor = View.OnClickListener {
            startActivity(Intent(this, OtherProfileActivity::class.java))
        }
        findViewById<View>(R.id.tvAuthorAvatar).setOnClickListener(openAuthor)
        findViewById<View>(R.id.tvAuthorName).setOnClickListener(openAuthor)
        setUpTapZone(findViewById(R.id.tapPrevious)) { showFrame(current - 1) }
        setUpTapZone(findViewById(R.id.tapNext)) { showFrame(current + 1) }

        // Hold the story while a message is being written
        etMessage.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) pause() else resume() }
        etMessage.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage()
                true
            } else {
                false
            }
        }

        val reactions = mapOf(
            R.id.btnReactLike to R.drawable.ic_react_like,
            R.id.btnReactLove to R.drawable.ic_react_love,
            R.id.btnReactHaha to R.drawable.ic_react_haha
        )
        for ((id, icon) in reactions) {
            findViewById<View>(id).setOnClickListener { floatReaction(it, icon) }
        }

        current = savedInstanceState?.getInt(STATE_FRAME, current) ?: current
        showFrame(current)
    }

    override fun onPause() {
        super.onPause()
        pause()
    }

    override fun onResume() {
        super.onResume()
        if (!etMessage.hasFocus()) resume()
    }

    override fun onDestroy() {
        timer?.removeAllListeners()
        timer?.cancel()
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_FRAME, current)
    }

    /** Shows frame [index] and starts its timer; past the last frame the viewer closes. */
    private fun showFrame(index: Int) {
        if (index >= frames.size) {
            finish()
            return
        }
        current = index.coerceAtLeast(0)
        tvSticker.setText(frames[current])
        segments.forEachIndexed { i, bar -> bar.progress = if (i < current) PROGRESS_MAX else 0 }
        findViewById<View>(R.id.progressBars).contentDescription =
            getString(R.string.cd_story_progress, current + 1, frames.size)

        timer?.removeAllListeners()
        timer?.cancel()
        timer = ObjectAnimator.ofInt(segments[current], "progress", 0, PROGRESS_MAX).apply {
            duration = FRAME_MILLIS
            interpolator = LinearInterpolator()
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    showFrame(current + 1)
                }
            })
            start()
        }
        if (etMessage.hasFocus()) pause()
    }

    private fun pause() {
        timer?.pause()
    }

    private fun resume() {
        timer?.resume()
    }

    /** A quick tap runs [onTap]; holding the finger down pauses the story until it is lifted. */
    @SuppressLint("ClickableViewAccessibility")
    private fun setUpTapZone(zone: View, onTap: () -> Unit) {
        val longPress = ViewConfiguration.getLongPressTimeout()
        zone.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> pause()
                MotionEvent.ACTION_UP -> {
                    if (event.eventTime - event.downTime < longPress) onTap() else resume()
                }
                MotionEvent.ACTION_CANCEL -> resume()
            }
            true
        }
    }

    private fun sendMessage() {
        if (etMessage.text.isNullOrBlank()) return
        etMessage.text = null
        etMessage.clearFocus()
        getSystemService(InputMethodManager::class.java)?.hideSoftInputFromWindow(etMessage.windowToken, 0)
        Toast.makeText(this, getString(R.string.message_sent, getString(R.string.story_of_name)), Toast.LENGTH_SHORT)
            .show()
    }

    /** Sends a copy of the reaction drifting up from [from] while it fades out. */
    private fun floatReaction(from: View, @DrawableRes icon: Int) {
        val content = findViewById<FrameLayout>(android.R.id.content)
        val fromPos = IntArray(2).also { from.getLocationInWindow(it) }
        val contentPos = IntArray(2).also { content.getLocationInWindow(it) }

        val bubble = ImageView(this).apply {
            setImageResource(icon)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            layoutParams = FrameLayout.LayoutParams(from.width, from.height)
            translationX = (fromPos[0] - contentPos[0]).toFloat()
            translationY = (fromPos[1] - contentPos[1]).toFloat()
        }
        content.addView(bubble)

        val rise = resources.getDimension(R.dimen.reaction_float_distance)
        bubble.animate()
            .translationYBy(-rise)
            .scaleX(1.6f).scaleY(1.6f)
            .alpha(0f)
            .setDuration(900)
            .withEndAction { content.removeView(bubble) }
            .start()
    }

    private companion object {
        const val PROGRESS_MAX = 1000
        const val FRAME_MILLIS = 5000L
        const val STATE_FRAME = "frame"
    }
}
