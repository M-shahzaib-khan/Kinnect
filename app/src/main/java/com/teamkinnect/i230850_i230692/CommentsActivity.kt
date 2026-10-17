package com.teamkinnect.i230850_i230692

import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.text.HtmlCompat

/**
 * 06 · Comments – opened from Comment / "86 comments" on a Home post.
 *  - Like on a comment toggles teal, Reply starts a reply to that person
 *  - Cancel drops the reply target; Send adds the comment to the bottom of the thread
 *  - The sort pill switches between Most relevant / Newest / All comments
 */
class CommentsActivity : AppCompatActivity() {

    private lateinit var replyingBar: View
    private lateinit var tvReplyingTo: TextView
    private lateinit var etReply: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_comments)

        replyingBar = findViewById(R.id.replyingBar)
        tvReplyingTo = findViewById(R.id.tvReplyingTo)
        etReply = findViewById(R.id.etReply)

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        setUpSortMenu()

        // Like toggles on every comment; Aisha's starts liked, as in the design
        for (id in listOf(R.id.likeAk, R.id.likeLm, R.id.likeZr, R.id.likeHa, R.id.likeMc)) {
            val like = findViewById<TextView>(id)
            like.isSelected = id == R.id.likeAk
            like.setOnClickListener { setLiked(like, !like.isSelected) }
        }

        // Reply targets the comment's author
        val replyTargets = mapOf(
            R.id.replyAk to R.string.comment_ak_name,
            R.id.replyLm to R.string.comment_lm_name,
            R.id.replyZr to R.string.comment_zr_name,
            R.id.replyHa to R.string.comment_ha_name,
            R.id.replyMc to R.string.comment_mc_name
        )
        for ((id, name) in replyTargets) {
            findViewById<View>(id).setOnClickListener { startReply(getString(name), showKeyboard = true) }
        }

        findViewById<View>(R.id.btnCancelReply).setOnClickListener { cancelReply() }
        findViewById<View>(R.id.btnSend).setOnClickListener { send() }

        // The design opens mid-reply to Aisha
        startReply(getString(R.string.comment_ak_name), showKeyboard = false)
    }

    private fun setUpSortMenu() {
        val tvSort = findViewById<TextView>(R.id.tvSort)
        val options = listOf(R.string.sort_most_relevant, R.string.sort_newest, R.string.sort_all_comments)
        findViewById<View>(R.id.btnSort).setOnClickListener { anchor ->
            val menu = PopupMenu(this, anchor)
            options.forEachIndexed { i, label -> menu.menu.add(0, i, i, label) }
            menu.setOnMenuItemClickListener { item ->
                tvSort.setText(options[item.itemId])
                true
            }
            menu.show()
        }
    }

    private fun setLiked(like: TextView, liked: Boolean) {
        like.isSelected = liked
        like.setTextColor(ContextCompat.getColor(this, if (liked) R.color.primary_teal else R.color.text_icon))
    }

    private fun startReply(name: String, showKeyboard: Boolean) {
        tvReplyingTo.text = HtmlCompat.fromHtml(
            getString(R.string.replying_to, name), HtmlCompat.FROM_HTML_MODE_LEGACY
        )
        replyingBar.visibility = View.VISIBLE
        etReply.setHint(R.string.write_a_reply)
        if (showKeyboard) {
            etReply.requestFocus()
            getSystemService(InputMethodManager::class.java)
                .showSoftInput(etReply, InputMethodManager.SHOW_IMPLICIT)
        }
    }

    private fun cancelReply() {
        replyingBar.visibility = View.GONE
        etReply.setHint(R.string.write_a_comment)
    }

    /** Adds the typed text as a new comment at the end of the thread and scrolls to it. */
    private fun send() {
        val text = etReply.text.toString().trim()
        if (text.isEmpty()) return

        val list = findViewById<LinearLayout>(R.id.commentList)
        val item = layoutInflater.inflate(R.layout.item_my_comment, list, false)
        item.findViewById<TextView>(R.id.tvCommentText).text = text
        list.addView(item)

        etReply.text.clear()
        cancelReply()
        getSystemService(InputMethodManager::class.java)
            .hideSoftInputFromWindow(etReply.windowToken, 0)

        val scroll = findViewById<ScrollView>(R.id.commentsScroll)
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
    }
}
