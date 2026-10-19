package com.teamkinnect.i230850_i230692

import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

/**
 * 10 · Story editor – opened by the Camera shutter.
 *  - The "Saturday plans" sticker can be dragged anywhere on the photo
 *  - "Aa" cycles the sticker through rust, white and teal
 *  - Your story / Close friends / the arrow share the story and show it as Your story; close discards it
 */
class StoryEditorActivity : AppCompatActivity() {

    private class StickerStyle(@param:ColorRes val background: Int, @param:ColorRes val text: Int)

    private val stickerStyles = listOf(
        StickerStyle(R.color.accent_rust, R.color.white),
        StickerStyle(R.color.white, R.color.text_primary),
        StickerStyle(R.color.primary_teal, R.color.white)
    )
    private var styleIndex = 0

    private lateinit var tvSticker: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_story_editor)

        tvSticker = findViewById(R.id.tvSticker)
        makeDraggable(tvSticker, findViewById(R.id.canvas))

        findViewById<View>(R.id.btnClose).setOnClickListener { finish() }
        findViewById<View>(R.id.btnTextStyle).setOnClickListener {
            styleIndex = (styleIndex + 1) % stickerStyles.size
            showStickerStyle()
        }

        findViewById<View>(R.id.btnYourStory).setOnClickListener { share(R.string.audience_public) }
        findViewById<View>(R.id.btnCloseFriends).setOnClickListener { share(R.string.audience_close_friends) }
        findViewById<View>(R.id.btnShare).setOnClickListener { share(R.string.audience_public) }

        savedInstanceState?.let {
            styleIndex = it.getInt(STATE_STYLE)
            tvSticker.translationX = it.getFloat(STATE_STICKER_X)
            tvSticker.translationY = it.getFloat(STATE_STICKER_Y)
        }
        showStickerStyle()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_STYLE, styleIndex)
        outState.putFloat(STATE_STICKER_X, tvSticker.translationX)
        outState.putFloat(STATE_STICKER_Y, tvSticker.translationY)
    }

    private fun showStickerStyle() {
        val style = stickerStyles[styleIndex]
        tvSticker.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, style.background))
        tvSticker.setTextColor(ContextCompat.getColor(this, style.text))
    }

    /** Moves [sticker] with the finger, keeping it inside [bounds]. */
    @SuppressLint("ClickableViewAccessibility")
    private fun makeDraggable(sticker: View, bounds: View) {
        var lastX = 0f
        var lastY = 0f
        sticker.setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    lastX = event.rawX
                    lastY = event.rawY
                    view.animate().scaleX(1.06f).scaleY(1.06f).setDuration(120).start()
                }
                MotionEvent.ACTION_MOVE -> {
                    val newX = view.translationX + event.rawX - lastX
                    val newY = view.translationY + event.rawY - lastY
                    view.translationX = newX.coerceIn(-view.left.toFloat(), (bounds.width - view.right).toFloat())
                    view.translationY = newY.coerceIn(-view.top.toFloat(), (bounds.height - view.bottom).toFloat())
                    lastX = event.rawX
                    lastY = event.rawY
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    view.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                }
            }
            true
        }
    }

    /** Shares the story to [audience] and opens it as Your story on top of Home, closing the Camera. */
    private fun share(@StringRes audience: Int) {
        val home = Intent(this, HomeActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val yourStory = Intent(this, YourStoryActivity::class.java)
            .putExtra(YourStoryActivity.EXTRA_AUDIENCE, getString(audience))
        startActivities(arrayOf(home, yourStory))
        finish()
    }

    private companion object {
        const val STATE_STYLE = "sticker_style"
        const val STATE_STICKER_X = "sticker_x"
        const val STATE_STICKER_Y = "sticker_y"
    }
}
