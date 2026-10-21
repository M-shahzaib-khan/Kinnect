package com.teamkinnect.i230850_i230692

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.ImageViewCompat
import androidx.core.widget.doAfterTextChanged

/**
 * 20 · Chats – opened from the chats button on the top bar and Message on a profile.
 *  - Search filters conversations by name
 *  - Tapping a conversation marks it read and opens the Chat
 *  - Your note sets a short note shown under your bubble
 *  - People shows only the people who are active now; Stories opens Omar's story
 */
class ChatsActivity : AppCompatActivity() {

    private class Person(@param:StringRes val initials: Int, @param:ColorRes val color: Int)

    private class Chat(
        val person: Person,
        @param:StringRes val name: Int,
        @param:StringRes val message: Int,
        @param:StringRes val time: Int,
        val online: Boolean = false,
        val unread: Boolean = false,
        /** Second avatar for group chats, drawn in front of [person]. */
        val groupFront: Person? = null,
        /** Dot at the end of the row; teal for unread chats unless set. */
        @param:ColorRes val dotColor: Int? = null
    )

    private val aisha = Person(R.string.comment_ak_initials, R.color.avatar_ak)
    private val omar = Person(R.string.story_of_initials, R.color.avatar_of)
    private val sara = Person(R.string.request_si_initials, R.color.avatar_si)
    private val hamza = Person(R.string.story_ha_initials, R.color.avatar_ha)

    private val active = listOf(
        aisha to R.string.active_aisha, omar to R.string.active_omar,
        sara to R.string.active_sara, hamza to R.string.active_hamza
    )

    private val chats = listOf(
        Chat(aisha, R.string.comment_ak_name, R.string.chat_ak_message, R.string.chat_ak_time, online = true, unread = true),
        Chat(Person(R.string.comment_mc_initials, R.color.avatar_mc), R.string.chat_group_name,
            R.string.chat_group_message, R.string.chat_group_time, unread = true,
            groupFront = Person(R.string.comment_zr_initials, R.color.avatar_zr)),
        Chat(Person(R.string.post_lm_initials, R.color.avatar_lm), R.string.comment_lm_name,
            R.string.chat_lm_message, R.string.chat_lm_time, dotColor = R.color.react_love),
        Chat(omar, R.string.story_of_name, R.string.chat_of_message, R.string.chat_of_time, online = true),
        Chat(Person(R.string.request_ba_initials, R.color.avatar_lm), R.string.request_ba_name,
            R.string.chat_ba_message, R.string.chat_ba_time),
        Chat(Person(R.string.request_nf_initials, R.color.avatar_of), R.string.request_nf_name,
            R.string.chat_nf_message, R.string.chat_nf_time)
    )

    private lateinit var etSearch: EditText
    private lateinit var rows: List<View>
    private lateinit var tvYourNote: TextView
    private val read = mutableSetOf<Int>()
    private var note: String? = null
    private var peopleOnly = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chats)

        etSearch = findViewById(R.id.etSearch)
        tvYourNote = findViewById(R.id.tvYourNote)

        savedInstanceState?.let { state ->
            state.getIntArray(STATE_READ)?.let { read.addAll(it.toList()) }
            note = state.getString(STATE_NOTE)
            peopleOnly = state.getBoolean(STATE_PEOPLE)
        }

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        val activeList = findViewById<LinearLayout>(R.id.activeList)
        for ((person, firstName) in active) {
            val item = layoutInflater.inflate(R.layout.item_active_contact, activeList, false)
            bindAvatar(item.findViewById(R.id.tvAvatar), person)
            item.findViewById<TextView>(R.id.tvName).setText(firstName)
            activeList.addView(item)
        }
        findViewById<View>(R.id.btnYourNote).setOnClickListener { editNote() }
        showNote()

        val chatList = findViewById<LinearLayout>(R.id.chatList)
        rows = chats.mapIndexed { index, chat -> addChatRow(chatList, index, chat) }

        etSearch.doAfterTextChanged { filter() }
        findViewById<View>(R.id.navChats).setOnClickListener {
            peopleOnly = false
            filter()
        }
        findViewById<View>(R.id.navPeople).setOnClickListener {
            peopleOnly = true
            filter()
        }
        findViewById<View>(R.id.navStories).setOnClickListener {
            startActivity(Intent(this, StoryViewerActivity::class.java))
        }
        filter()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putIntArray(STATE_READ, read.toIntArray())
        outState.putString(STATE_NOTE, note)
        outState.putBoolean(STATE_PEOPLE, peopleOnly)
    }

    private fun bindAvatar(view: TextView, person: Person) {
        view.setText(person.initials)
        view.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, person.color))
    }

    private fun addChatRow(parent: LinearLayout, index: Int, chat: Chat): View {
        val row = layoutInflater.inflate(R.layout.item_chat, parent, false)
        val front = chat.groupFront
        if (front == null) {
            bindAvatar(row.findViewById(R.id.tvAvatar), chat.person)
        } else {
            row.findViewById<View>(R.id.tvAvatar).visibility = View.GONE
            row.findViewById<TextView>(R.id.tvGroupBack).apply {
                visibility = View.VISIBLE
                bindAvatar(this, chat.person)
            }
            row.findViewById<FrameLayout>(R.id.groupFront).visibility = View.VISIBLE
            bindAvatar(row.findViewById(R.id.tvGroupFront), front)
        }
        if (chat.online) row.findViewById<View>(R.id.onlineDot).visibility = View.VISIBLE

        row.findViewById<TextView>(R.id.tvName).setText(chat.name)
        row.findViewById<TextView>(R.id.tvPreview).text =
            getString(R.string.chat_preview, getString(chat.message), getString(chat.time))

        row.setOnClickListener {
            read.add(index)
            showUnread(row, chat, false)
            startActivity(
                Intent(this, ChatActivity::class.java)
                    .putExtra(ChatActivity.EXTRA_NAME, getString(chat.name))
                    .putExtra(ChatActivity.EXTRA_INITIALS, getString(chat.person.initials))
                    .putExtra(ChatActivity.EXTRA_COLOR, chat.person.color)
                    .putExtra(ChatActivity.EXTRA_ONLINE, chat.online)
            )
        }
        showUnread(row, chat, chat.unread && index !in read)
        parent.addView(row)
        return row
    }

    /** Unread chats: bold name and message plus a teal dot. Lina's row keeps its own red dot. */
    private fun showUnread(row: View, chat: Chat, unread: Boolean) {
        val font = ResourcesCompat.getFont(this, if (unread) R.font.figtree_bold else R.font.figtree_regular)
        row.findViewById<TextView>(R.id.tvName).typeface =
            if (unread) font else ResourcesCompat.getFont(this, R.font.figtree_medium)
        row.findViewById<TextView>(R.id.tvPreview).apply {
            typeface = font
            setTextColor(ContextCompat.getColor(context, if (unread) R.color.text_primary else R.color.text_secondary))
        }

        val dot = row.findViewById<View>(R.id.unreadDot)
        val dotColor = chat.dotColor ?: if (unread) R.color.primary_teal else null
        dot.visibility = if (dotColor == null) View.GONE else View.VISIBLE
        dotColor?.let { dot.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, it)) }
        dot.contentDescription = if (unread) getString(R.string.cd_unread) else null
    }

    /** Applies the search text and the Chats / People tab to the list. */
    private fun filter() {
        val query = etSearch.text.toString().trim()
        chats.forEachIndexed { i, chat ->
            val matches = getString(chat.name).contains(query, ignoreCase = true)
            val visible = matches && (!peopleOnly || chat.online)
            rows[i].visibility = if (visible) View.VISIBLE else View.GONE
        }
        findViewById<View>(R.id.activeRow).visibility = if (query.isEmpty()) View.VISIBLE else View.GONE

        val tabs = mapOf(R.id.navChats to !peopleOnly, R.id.navPeople to peopleOnly, R.id.navStories to false)
        for ((id, selected) in tabs) {
            val tab = findViewById<LinearLayout>(id)
            val colour = ContextCompat.getColor(this, if (selected) R.color.primary_teal else R.color.text_icon)
            ImageViewCompat.setImageTintList(tab.getChildAt(0) as ImageView, ColorStateList.valueOf(colour))
            (tab.getChildAt(1) as TextView).setTextColor(colour)
            tab.isSelected = selected
        }
    }

    private fun editNote() {
        val padding = resources.getDimensionPixelSize(R.dimen.screen_padding_h)
        val input = EditText(this).apply {
            hint = getString(R.string.note_hint)
            setText(note)
            maxLines = 1
        }
        val frame = FrameLayout(this).apply {
            setPadding(padding, 0, padding, 0)
            addView(input)
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.your_note)
            .setView(frame)
            .setPositiveButton(R.string.save) { _, _ ->
                note = input.text.toString().trim().ifEmpty { null }
                showNote()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showNote() {
        tvYourNote.text = note ?: getString(R.string.your_note)
    }

    private companion object {
        const val STATE_READ = "read"
        const val STATE_NOTE = "note"
        const val STATE_PEOPLE = "people_only"
    }
}
