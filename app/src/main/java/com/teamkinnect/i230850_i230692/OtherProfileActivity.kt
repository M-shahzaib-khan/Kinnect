package com.teamkinnect.i230850_i230692

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.updateLayoutParams
import androidx.core.widget.ImageViewCompat

/**
 * 17 · Other profile – another user's profile, opened from Search, friend requests, Omar's story
 *   or your friends grid. Omar Farooq is the profile in the design; others show their name and mutual friends.
 *  - Add friend sends a request; tap again to cancel it
 *  - More copies Omar's profile link; search opens Search; Message opens Chats
 */
class OtherProfileActivity : AppCompatActivity() {

    private val photos = listOf(R.drawable.img_tile_night, R.drawable.img_tile_lavender, R.drawable.img_tile_blue)

    private lateinit var btnAddFriend: View
    private lateinit var ivAddFriend: ImageView
    private lateinit var tvAddFriend: TextView
    private var requested = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_other_profile)

        btnAddFriend = findViewById(R.id.btnAddFriend)
        ivAddFriend = findViewById(R.id.ivAddFriend)
        tvAddFriend = findViewById(R.id.tvAddFriend)

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.btnSearch).setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }
        btnAddFriend.setOnClickListener {
            requested = !requested
            showRequest()
        }
        findViewById<View>(R.id.btnMessage).setOnClickListener {
            startActivity(Intent(this, ChatsActivity::class.java))
        }
        findViewById<View>(R.id.btnMore).setOnClickListener { showMoreMenu(it) }

        requested = savedInstanceState?.getBoolean(STATE_REQUESTED) ?: false
        val name = intent.getStringExtra(EXTRA_NAME)
        if (name != null && name != getString(R.string.story_of_name)) {
            showOtherPerson(name)
            return
        }

        val photoRow = findViewById<LinearLayout>(R.id.photoRow)
        val gap = resources.getDimensionPixelSize(R.dimen.photo_tile_gap)
        photos.forEachIndexed { i, photo ->
            val tile = layoutInflater.inflate(R.layout.item_photo_tile, photoRow, false)
            tile.findViewById<ImageView>(R.id.ivPhoto).apply {
                setImageResource(photo)
                contentDescription = getString(R.string.cd_of_photo, i + 1)
            }
            if (i > 0) tile.updateLayoutParams<LinearLayout.LayoutParams> { marginStart = gap }
            photoRow.addView(tile)
        }

        showRequest()
    }

    /**
     * Someone other than Omar (a friend request or another search result): their name, initials,
     * colour and mutual friends; the design only has Omar's bio, details and photos, so those are hidden.
     */
    private fun showOtherPerson(name: String) {
        findViewById<TextView>(R.id.tvTitleName).text = name
        findViewById<TextView>(R.id.tvName).text = name
        val colour = ContextCompat.getColor(this, intent.getIntExtra(EXTRA_COLOR, R.color.primary_teal))
        findViewById<TextView>(R.id.tvAvatar).apply {
            text = intent.getStringExtra(EXTRA_INITIALS)
            // The ring drawable's third layer is the coloured disc
            ((background.mutate() as LayerDrawable).getDrawable(2) as GradientDrawable).setColor(colour)
        }
        val mutual = intent.getIntExtra(EXTRA_MUTUAL, 0)
        findViewById<TextView>(R.id.tvCounts).text =
            resources.getQuantityString(R.plurals.mutual_friends, mutual, mutual)
        for (id in listOf(R.id.tvBio, R.id.mutualRow, R.id.rowWork, R.id.rowLives, R.id.rowJoined,
            R.id.photosHeader, R.id.photoRow)) {
            findViewById<View>(id).visibility = View.GONE
        }
        showRequest()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_REQUESTED, requested)
    }

    /** Teal "Add friend" until a request is sent, then a grey "Requested". */
    private fun showRequest() {
        btnAddFriend.setBackgroundResource(if (requested) R.drawable.bg_muted_button else R.drawable.bg_teal_button)
        val colour = ContextCompat.getColor(this, if (requested) R.color.text_primary else R.color.white)
        ivAddFriend.setImageResource(if (requested) R.drawable.ic_person_check else R.drawable.ic_person_add)
        ImageViewCompat.setImageTintList(ivAddFriend, ColorStateList.valueOf(colour))
        tvAddFriend.setText(if (requested) R.string.requested else R.string.add_friend)
        tvAddFriend.setTextColor(colour)
    }

    private fun showMoreMenu(anchor: View) {
        val menu = PopupMenu(this, anchor)
        menu.menu.add(R.string.copy_profile_link)
        menu.setOnMenuItemClickListener {
            val clipboard = getSystemService(ClipboardManager::class.java)
            clipboard?.setPrimaryClip(
                ClipData.newPlainText(getString(R.string.story_of_name), getString(R.string.of_profile_link))
            )
            Toast.makeText(this, R.string.link_copied, Toast.LENGTH_SHORT).show()
            true
        }
        menu.show()
    }

    companion object {
        /** Person to show; without it (or for Omar) the screen shows Omar Farooq as in the design. */
        const val EXTRA_NAME = "name"
        const val EXTRA_INITIALS = "initials"
        const val EXTRA_COLOR = "color"
        const val EXTRA_MUTUAL = "mutual"

        private const val STATE_REQUESTED = "requested"
    }
}
