package com.teamkinnect.i230850_i230692

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat

/**
 * 05 · Reaction picker – opened by long-pressing Like on a Home post.
 *  - Tapping an emoji returns it to Home (shown on the Like button)
 *  - Back arrow, system Back or tapping the dimmed area closes without choosing
 */
class ReactionPickerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reaction_picker)

        // The design shows the post's Like button highlighted while the picker is open
        val teal = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.primary_teal))
        ImageViewCompat.setImageTintList(findViewById<ImageView>(R.id.ivLike), teal)
        findViewById<TextView>(R.id.tvLike).setTextColor(teal)

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.scrim).setOnClickListener { finish() }

        val emojis = mapOf(
            R.id.reactLike to Reaction.LIKE,
            R.id.reactLove to Reaction.LOVE,
            R.id.reactHaha to Reaction.HAHA,
            R.id.reactWow to Reaction.WOW,
            R.id.reactSad to Reaction.SAD,
            R.id.reactAngry to Reaction.ANGRY
        )
        for ((id, reaction) in emojis) {
            findViewById<View>(id).setOnClickListener {
                setResult(Activity.RESULT_OK, Intent().putExtra(EXTRA_REACTION, reaction.name))
                finish()
            }
        }
    }

    override fun finish() {
        super.finish()
        // Fade out to match the fade-in used when Home opens the picker
        if (Build.VERSION.SDK_INT >= 34) {
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, R.anim.fade_in, R.anim.fade_out)
        } else {
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }

    companion object {
        const val EXTRA_REACTION = "reaction"
    }
}
