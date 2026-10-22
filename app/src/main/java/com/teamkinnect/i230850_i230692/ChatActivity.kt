package com.teamkinnect.i230850_i230692

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.ImageViewCompat
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.card.MaterialCardView

/**
 * 21 · Chat – a conversation, opened from a row on Chats (Aisha's thread is the one in the design).
 *  - Type a message and send it with the Send button or the keyboard; an empty field sends a like
 *  - The "seen" dot follows your latest message; Aisha's typing bubble pulses
 *  - Camera / gallery open the Camera and Photo picker; emoji adds a smiley
 *  - The phone button starts a Voice call
 */
class ChatActivity : AppCompatActivity() {

    private lateinit var messages: LinearLayout
    private lateinit var scroll: ScrollView
    private lateinit var etMessage: EditText
    private lateinit var btnLikeOrSend: ImageView
    private lateinit var seenDot: View
    private lateinit var name: String
    private lateinit var initials: String
    @ColorRes private var avatarColor = R.color.avatar_ak
    private val typingAnimators = mutableListOf<ObjectAnimator>()

    /** Messages you sent in this visit: text, or null for a like. Kept across rotation. */
    private val sent = ArrayList<String?>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        name = intent.getStringExtra(EXTRA_NAME) ?: getString(R.string.comment_ak_name)
        initials = intent.getStringExtra(EXTRA_INITIALS) ?: getString(R.string.comment_ak_initials)
        avatarColor = intent.getIntExtra(EXTRA_COLOR, R.color.avatar_ak)
        val online = intent.getBooleanExtra(EXTRA_ONLINE, true)
        val isAisha = name == getString(R.string.comment_ak_name)

        messages = findViewById(R.id.messages)
        scroll = findViewById(R.id.scroll)
        etMessage = findViewById(R.id.etMessage)
        btnLikeOrSend = findViewById(R.id.btnLikeOrSend)

        for (id in listOf(R.id.tvHeaderAvatar, R.id.tvIntroAvatar, R.id.tvTypingAvatar)) {
            bindAvatar(findViewById(id))
        }
        findViewById<TextView>(R.id.tvHeaderName).text = name
        findViewById<TextView>(R.id.tvIntroName).text = name
        findViewById<TextView>(R.id.tvIntroContext).setText(
            if (isAisha) R.string.chat_ak_context else R.string.chat_friends_context
        )
        if (!online) {
            findViewById<View>(R.id.headerOnlineDot).visibility = View.GONE
            findViewById<View>(R.id.tvHeaderStatus).visibility = View.GONE
        }

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.btnVoiceCall).setOnClickListener {
            startActivity(
                Intent(this, VoiceCallActivity::class.java)
                    .putExtra(VoiceCallActivity.EXTRA_NAME, name)
                    .putExtra(VoiceCallActivity.EXTRA_INITIALS, initials)
                    .putExtra(VoiceCallActivity.EXTRA_COLOR, avatarColor)
            )
        }
        findViewById<View>(R.id.btnCamera).setOnClickListener {
            startActivity(Intent(this, CameraActivity::class.java))
        }
        findViewById<View>(R.id.btnGallery).setOnClickListener {
            startActivity(Intent(this, PhotoPickerActivity::class.java))
        }
        findViewById<View>(R.id.btnEmoji).setOnClickListener {
            etMessage.text.insert(etMessage.selectionStart.coerceAtLeast(0), SMILEY)
        }

        etMessage.doAfterTextChanged { showLikeOrSend() }
        etMessage.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                send()
                true
            } else {
                false
            }
        }
        btnLikeOrSend.setOnClickListener { send() }
        showLikeOrSend()

        seenDot = View(this).apply {
            background = ContextCompat.getDrawable(context, R.drawable.bg_circle_avatar)
            backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, avatarColor))
            contentDescription = getString(R.string.cd_seen_by_name, name)
        }

        if (isAisha) {
            addAishaThread()
            startTyping()
        } else {
            findViewById<View>(R.id.typingRow).visibility = View.GONE
        }

        savedInstanceState?.getStringArrayList(STATE_SENT)?.forEach {
            sent.add(it)
            addSent(it)
        }
        if (isAisha || sent.isNotEmpty()) moveSeenDot()
        scrollToBottom()
    }

    override fun onDestroy() {
        typingAnimators.forEach { it.cancel() }
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList(STATE_SENT, sent)
    }

    private fun bindAvatar(view: TextView) {
        view.text = initials
        view.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, avatarColor))
    }

    /** The conversation as drawn in the design. */
    private fun addAishaThread() {
        addIncoming(listOf(R.string.msg_ak_1, R.string.msg_ak_2, R.string.msg_ak_3).map(::getString))
        addOutgoing(getString(R.string.msg_me_1), topGap = GROUP_GAP)
        addOutgoing(getString(R.string.msg_me_2), topGap = BUBBLE_GAP, reacted = true)

        messages.addView(TextView(this).apply {
            text = getString(R.string.you_replied_to, getString(R.string.active_aisha))
            setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
        }, row(GROUP_GAP, Gravity.END))
        messages.addView(bubble(getString(R.string.msg_ak_2), BubbleStyle.QUOTE), row(4, Gravity.END))
        addOutgoing(getString(R.string.msg_me_3), topGap = 0)
        messages.addView(photoBubble(), row(BUBBLE_GAP, Gravity.END))
    }

    private fun addIncoming(texts: List<String>) {
        texts.forEachIndexed { i, text ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.BOTTOM
            }
            val avatar = TextView(this).apply {
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
                setTextColor(ContextCompat.getColor(context, R.color.white))
                gravity = Gravity.CENTER
                background = ContextCompat.getDrawable(context, R.drawable.bg_circle_avatar)
                typeface = ResourcesCompat.getFont(context, R.font.figtree_bold)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                bindAvatar(this)
                // Only the last bubble of a run shows who sent it
                visibility = if (i == texts.lastIndex) View.VISIBLE else View.INVISIBLE
            }
            line.addView(avatar, LinearLayout.LayoutParams(dp(28), dp(28)))
            line.addView(bubble(text, BubbleStyle.IN), LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { marginStart = dp(8) })
            messages.addView(line, row(if (i == 0) 0 else BUBBLE_GAP, Gravity.START))
        }
    }

    /** One of your bubbles; [reacted] puts Aisha's Love reaction on its lower-left corner. */
    private fun addOutgoing(text: String, topGap: Int, reacted: Boolean = false) {
        val bubble = bubble(text, BubbleStyle.OUT)
        if (!reacted) {
            messages.addView(bubble, row(topGap, Gravity.END))
            return
        }
        val frame = FrameLayout(this)
        frame.addView(bubble, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            marginStart = dp(10)
            bottomMargin = dp(12)
        })
        val heart = ImageView(this).apply {
            setImageResource(R.drawable.ic_react_love)
            background = ContextCompat.getDrawable(context, R.drawable.bg_white_circle)
            setPadding(dp(2), dp(2), dp(2), dp(2))
            contentDescription = getString(R.string.cd_reacted_love)
        }
        frame.addView(heart, FrameLayout.LayoutParams(dp(26), dp(26), Gravity.BOTTOM or Gravity.START))
        messages.addView(frame, row(topGap, Gravity.END))
    }

    private enum class BubbleStyle { IN, OUT, QUOTE }

    private fun bubble(text: String, style: BubbleStyle) = TextView(this).apply {
        this.text = text
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
        maxWidth = dp(BUBBLE_MAX_WIDTH)
        setPadding(dp(14), dp(9), dp(14), dp(9))
        val (background, textColor) = when (style) {
            BubbleStyle.IN -> R.drawable.bg_bubble_in to R.color.text_primary
            BubbleStyle.OUT -> R.drawable.bg_bubble_out to R.color.white
            BubbleStyle.QUOTE -> R.drawable.bg_bubble_quote to R.color.text_secondary
        }
        this.background = ContextCompat.getDrawable(context, background)
        setTextColor(ContextCompat.getColor(context, textColor))
    }

    private fun photoBubble() = MaterialCardView(this).apply {
        radius = dp(18).toFloat()
        cardElevation = 0f
        strokeWidth = 0
        addView(ImageView(context).apply {
            setImageResource(R.drawable.img_tile_lavender)
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = getString(R.string.cd_sent_photo)
        }, FrameLayout.LayoutParams(dp(200), dp(140)))
    }

    /** Layout params for one line of the thread, pushed to [gravity] with [topGap] dp above it. */
    private fun row(topGap: Int, gravity: Int) = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply {
        topMargin = dp(topGap)
        this.gravity = gravity
    }

    private fun showLikeOrSend() {
        val hasText = !etMessage.text.isNullOrBlank()
        btnLikeOrSend.setImageResource(if (hasText) R.drawable.ic_send else R.drawable.ic_thumb_up)
        btnLikeOrSend.contentDescription = getString(if (hasText) R.string.cd_send else R.string.cd_send_like)
        // Hide the extra tools while typing so the field has room
        findViewById<View>(R.id.composerTools).visibility = if (hasText) View.GONE else View.VISIBLE
    }

    private fun send() {
        val text = etMessage.text.toString().trim().ifEmpty { null }
        sent.add(text)
        addSent(text)
        etMessage.text = null
        moveSeenDot()
        scrollToBottom()
    }

    /** Adds a sent message ([text]) or a big like (null) to the end of the thread. */
    private fun addSent(text: String?) {
        if (text != null) {
            addOutgoing(text, topGap = GROUP_GAP)
            return
        }
        val like = ImageView(this).apply {
            setImageResource(R.drawable.ic_thumb_up)
            ImageViewCompat.setImageTintList(this, ColorStateList.valueOf(ContextCompat.getColor(context, R.color.primary_teal)))
            contentDescription = getString(R.string.cd_send_like)
        }
        messages.addView(like, LinearLayout.LayoutParams(dp(44), dp(44)).apply {
            topMargin = dp(GROUP_GAP)
            gravity = Gravity.END
        })
    }

    private fun moveSeenDot() {
        messages.removeView(seenDot)
        messages.addView(seenDot, LinearLayout.LayoutParams(dp(14), dp(14)).apply {
            topMargin = dp(6)
            gravity = Gravity.END
        })
    }

    private fun startTyping() {
        val dots = findViewById<LinearLayout>(R.id.typingDots)
        findViewById<View>(R.id.typingRow).contentDescription = getString(R.string.cd_typing, name)
        for (i in 0 until dots.childCount) {
            typingAnimators += ObjectAnimator.ofFloat(dots.getChildAt(i), View.ALPHA, 0.3f, 1f).apply {
                duration = 450
                startDelay = i * 150L
                repeatCount = ValueAnimator.INFINITE
                repeatMode = ValueAnimator.REVERSE
                start()
            }
        }
    }

    private fun scrollToBottom() {
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    companion object {
        const val EXTRA_NAME = "name"
        const val EXTRA_INITIALS = "initials"
        const val EXTRA_COLOR = "color"
        const val EXTRA_ONLINE = "online"

        /** Widest a bubble may grow; leaves room for the avatar column on a 360dp phone. */
        private const val BUBBLE_MAX_WIDTH = 292
        private const val BUBBLE_GAP = 4
        private const val GROUP_GAP = 14
        private const val SMILEY = "😊"
        private const val STATE_SENT = "sent"
    }
}
