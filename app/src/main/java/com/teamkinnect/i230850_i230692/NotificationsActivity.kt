package com.teamkinnect.i230850_i230692

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat

/**
 * 18 · Notifications – the Notifications tab.
 *  - New notifications sit on a mint background with a bold teal age; tapping one marks it read
 *  - Zain's reply opens Comments, Lina's like opens Your story
 *  - Sara's request can be confirmed or deleted in place
 *  - More marks a notification read or removes it
 */
class NotificationsActivity : AppCompatActivity() {

    private class Notification(
        @param:StringRes val initials: Int,
        @param:ColorRes val avatar: Int,
        @param:DrawableRes val badge: Int,
        @param:ColorRes val badgeColor: Int,
        @param:StringRes val text: Int,
        @param:StringRes val time: Int,
        val isNew: Boolean = false,
        val isFriendRequest: Boolean = false,
        val opens: Class<*>? = null
    )

    private val notifications = listOf(
        Notification(R.string.comment_ak_initials, R.color.avatar_ak, R.drawable.ic_heart, R.color.react_love,
            R.string.notif_ak, R.string.notif_ak_time, isNew = true),
        Notification(R.string.request_si_initials, R.color.avatar_si, R.drawable.ic_person_outline, R.color.primary_teal,
            R.string.notif_si, R.string.notif_si_time, isNew = true, isFriendRequest = true),
        Notification(R.string.comment_zr_initials, R.color.avatar_zr, R.drawable.ic_comment, R.color.avatar_of,
            R.string.notif_zr, R.string.notif_zr_time, opens = CommentsActivity::class.java),
        Notification(R.string.notif_dc_initials, R.color.avatar_mc, R.drawable.ic_friends, R.color.avatar_si,
            R.string.notif_dc, R.string.notif_dc_time),
        Notification(R.string.story_ha_initials, R.color.avatar_ha, R.drawable.ic_tag, R.color.react_amber,
            R.string.notif_ha, R.string.notif_ha_time),
        Notification(R.string.post_lm_initials, R.color.avatar_lm, R.drawable.ic_thumb_up, R.color.primary_teal,
            R.string.notif_lm, R.string.notif_lm_time, opens = YourStoryActivity::class.java)
    )

    /** Indexes of notifications that have been read or removed; [requestAnswer] is Sara's Confirm (true) / Delete (false). */
    private val read = mutableSetOf<Int>()
    private val removed = mutableSetOf<Int>()
    private var requestAnswer: Boolean? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)
        setUpTabs(Tab.NOTIFICATIONS)

        savedInstanceState?.let { state ->
            state.getIntArray(STATE_READ)?.let { read.addAll(it.toList()) }
            state.getIntArray(STATE_REMOVED)?.let { removed.addAll(it.toList()) }
            if (state.containsKey(STATE_REQUEST)) requestAnswer = state.getBoolean(STATE_REQUEST)
        }

        val newList = findViewById<LinearLayout>(R.id.newList)
        val earlierList = findViewById<LinearLayout>(R.id.earlierList)
        notifications.forEachIndexed { index, notification ->
            if (index in removed) return@forEachIndexed
            addRow(if (notification.isNew) newList else earlierList, index, notification)
        }

        findViewById<View>(R.id.btnSeePrevious).setOnClickListener {
            Toast.makeText(this, R.string.all_caught_up, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putIntArray(STATE_READ, read.toIntArray())
        outState.putIntArray(STATE_REMOVED, removed.toIntArray())
        requestAnswer?.let { outState.putBoolean(STATE_REQUEST, it) }
    }

    private fun addRow(parent: LinearLayout, index: Int, notification: Notification) {
        val row = layoutInflater.inflate(R.layout.item_notification, parent, false)
        row.findViewById<TextView>(R.id.tvAvatar).apply {
            setText(notification.initials)
            backgroundTintList = colour(notification.avatar)
        }
        row.findViewById<ImageView>(R.id.ivBadge).apply {
            setImageResource(notification.badge)
            backgroundTintList = colour(notification.badgeColor)
        }
        row.findViewById<TextView>(R.id.tvText).setText(notification.text)
        row.findViewById<TextView>(R.id.tvTime).setText(notification.time)

        if (notification.isFriendRequest) {
            val actions = row.findViewById<View>(R.id.actions)
            actions.visibility = View.VISIBLE
            row.findViewById<View>(R.id.btnConfirm).setOnClickListener { answerRequest(row, index, true) }
            row.findViewById<View>(R.id.btnDelete).setOnClickListener { answerRequest(row, index, false) }
            requestAnswer?.let { showRequestAnswer(row, it) }
        }

        row.setOnClickListener {
            markRead(row, index)
            notification.opens?.let { startActivity(Intent(this, it)) }
        }
        row.findViewById<View>(R.id.btnMore).setOnClickListener { showOptions(it, row, index, parent) }

        showReadState(row, notification.isNew && index !in read)
        parent.addView(row)
    }

    private fun answerRequest(row: View, index: Int, confirmed: Boolean) {
        requestAnswer = confirmed
        showRequestAnswer(row, confirmed)
        markRead(row, index)
    }

    private fun showRequestAnswer(row: View, confirmed: Boolean) {
        row.findViewById<View>(R.id.actions).visibility = View.GONE
        row.findViewById<TextView>(R.id.tvStatus).apply {
            visibility = View.VISIBLE
            setText(if (confirmed) R.string.request_accepted else R.string.request_removed)
        }
    }

    private fun markRead(row: View, index: Int) {
        read.add(index)
        showReadState(row, false)
    }

    /** Unread: mint row and bold teal age. Read: plain row and grey age. */
    private fun showReadState(row: View, unread: Boolean) {
        row.setBackgroundColor(ContextCompat.getColor(this, if (unread) R.color.chip_selected_bg else R.color.surface))
        row.findViewById<TextView>(R.id.tvTime).apply {
            setTextColor(ContextCompat.getColor(context, if (unread) R.color.primary_teal else R.color.text_secondary))
            typeface = ResourcesCompat.getFont(context, if (unread) R.font.figtree_bold else R.font.figtree_regular)
        }
    }

    private fun showOptions(anchor: View, row: View, index: Int, parent: LinearLayout) {
        val menu = PopupMenu(this, anchor)
        menu.menu.add(0, MENU_READ, 0, R.string.mark_as_read)
        menu.menu.add(0, MENU_REMOVE, 1, R.string.remove_notification)
        menu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                MENU_READ -> markRead(row, index)
                MENU_REMOVE -> {
                    removed.add(index)
                    parent.removeView(row)
                }
            }
            true
        }
        menu.show()
    }

    private fun colour(@ColorRes id: Int) = ColorStateList.valueOf(ContextCompat.getColor(this, id))

    private companion object {
        const val STATE_READ = "read"
        const val STATE_REMOVED = "removed"
        const val STATE_REQUEST = "request_answer"
        const val MENU_READ = 1
        const val MENU_REMOVE = 2
    }
}
