package com.teamkinnect.i230850_i230692

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat

/**
 * 04 · Home feed
 *  - Like: tap to like / unlike, long-press to open the reaction picker
 *  - The chosen reaction is shown on the Like button
 *  - Comment / "86 comments" -> Comments, composer / photo icon -> Create post
 *  - Create story -> Camera, Omar's story -> Story viewer
 *  - Search button and the tab bar are wired by setUpTabs(); my avatar -> Profile
 */
class HomeActivity : AppCompatActivity() {

    private lateinit var ivLike: ImageView
    private lateinit var tvLike: TextView

    /** Reaction the user has put on Lina's post, or null if none. */
    private var myReaction: Reaction? = null

    private val pickReaction = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val name = result.data?.getStringExtra(ReactionPickerActivity.EXTRA_REACTION)
        if (result.resultCode == Activity.RESULT_OK && name != null) {
            showReaction(Reaction.valueOf(name))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        ivLike = findViewById(R.id.ivLike)
        tvLike = findViewById(R.id.tvLike)

        val btnLike = findViewById<LinearLayout>(R.id.btnLike)
        btnLike.setOnClickListener {
            showReaction(if (myReaction == null) Reaction.LIKE else null)
        }
        btnLike.setOnLongClickListener {
            openReactionPicker()
            true
        }

        // Comment button and the "86 comments" summary both open the thread
        val openComments = View.OnClickListener {
            startActivity(Intent(this, CommentsActivity::class.java))
        }
        findViewById<View>(R.id.btnComment).setOnClickListener(openComments)
        findViewById<View>(R.id.postStats).setOnClickListener(openComments)

        // "What's on your mind" and the photo icon open Create post
        val openCreatePost = View.OnClickListener {
            startActivity(Intent(this, CreatePostActivity::class.java))
        }
        findViewById<View>(R.id.tvComposer).setOnClickListener(openCreatePost)
        findViewById<View>(R.id.btnAddPhoto).setOnClickListener(openCreatePost)

        findViewById<View>(R.id.cardCreateStory).setOnClickListener {
            startActivity(Intent(this, CameraActivity::class.java))
        }
        findViewById<View>(R.id.cardStoryOmar).setOnClickListener {
            startActivity(Intent(this, StoryViewerActivity::class.java))
        }
        setUpTabs(Tab.HOME)
        findViewById<View>(R.id.tvMyAvatar).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        // Keep the reaction when the screen is rotated
        savedInstanceState?.getString(STATE_REACTION)?.let { showReaction(Reaction.valueOf(it)) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        myReaction?.let { outState.putString(STATE_REACTION, it.name) }
    }

    private fun openReactionPicker() {
        val options = ActivityOptionsCompat.makeCustomAnimation(this, R.anim.fade_in, R.anim.fade_out)
        pickReaction.launch(Intent(this, ReactionPickerActivity::class.java), options)
    }

    /** Updates the Like button: grey thumb when empty, teal thumb for Like, emoji + colour otherwise. */
    private fun showReaction(reaction: Reaction?) {
        myReaction = reaction
        when (reaction) {
            null -> {
                val grey = ContextCompat.getColor(this, R.color.text_icon)
                ivLike.setImageResource(R.drawable.ic_thumb_up)
                ImageViewCompat.setImageTintList(ivLike, ColorStateList.valueOf(grey))
                tvLike.setText(R.string.like)
                tvLike.setTextColor(grey)
            }
            Reaction.LIKE -> {
                val teal = ContextCompat.getColor(this, R.color.primary_teal)
                ivLike.setImageResource(R.drawable.ic_thumb_up)
                ImageViewCompat.setImageTintList(ivLike, ColorStateList.valueOf(teal))
                tvLike.setText(R.string.like)
                tvLike.setTextColor(teal)
            }
            else -> {
                ivLike.setImageResource(reaction.icon)
                ImageViewCompat.setImageTintList(ivLike, null)
                tvLike.setText(reaction.label)
                tvLike.setTextColor(ContextCompat.getColor(this, reaction.color))
            }
        }
    }

    private companion object {
        const val STATE_REACTION = "my_reaction"
    }
}
