package com.teamkinnect.i230850_i230692

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat

/**
 * 19 · Menu – the Menu tab.
 *  - Your profile card opens the Profile; the Friends and Marketplace shortcuts open those tabs
 *  - See more / See less shows two extra shortcuts
 *  - Help & support, Settings & privacy and Also from SMD expand to show their options
 *  - Log out asks first, then returns to Log in with nothing left behind
 */
class MenuActivity : AppCompatActivity() {

    private class Shortcut(@param:DrawableRes val icon: Int, @param:ColorRes val color: Int, @param:StringRes val label: Int)

    private class Section(@param:DrawableRes val icon: Int, @param:StringRes val title: Int, val options: List<Int>)

    private val shortcuts = listOf(
        Shortcut(R.drawable.ic_clock, R.color.primary_teal, R.string.shortcut_memories),
        Shortcut(R.drawable.ic_bookmark, R.color.avatar_lm, R.string.shortcut_saved),
        Shortcut(R.drawable.ic_friends, R.color.avatar_si, R.string.shortcut_groups),
        Shortcut(R.drawable.ic_marketplace, R.color.avatar_of, R.string.shortcut_marketplace),
        Shortcut(R.drawable.ic_person_outline, R.color.primary_teal, R.string.shortcut_friends),
        Shortcut(R.drawable.ic_calendar, R.color.accent_rust, R.string.shortcut_events)
    )

    /** Shown under the first six after See more. */
    private val moreShortcuts = listOf(
        Shortcut(R.drawable.ic_video, R.color.icon_maroon, R.string.shortcut_videos),
        Shortcut(R.drawable.ic_image, R.color.icon_steel, R.string.shortcut_photos)
    )

    private val sections = listOf(
        Section(R.drawable.ic_help, R.string.help_support,
            listOf(R.string.help_center, R.string.report_problem, R.string.terms_policies)),
        Section(R.drawable.ic_brightness, R.string.settings_privacy,
            listOf(R.string.settings, R.string.privacy_checkup, R.string.language)),
        Section(R.drawable.ic_grid, R.string.also_from_smd,
            listOf(R.string.kinnect_chats, R.string.kinnect_lite))
    )

    private lateinit var extraTiles: List<View>
    private lateinit var btnSeeMore: TextView
    private var showingMore = false
    private val expanded = mutableSetOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)
        setUpTabs(Tab.MENU)

        savedInstanceState?.let { state ->
            showingMore = state.getBoolean(STATE_MORE)
            state.getIntArray(STATE_EXPANDED)?.let { expanded.addAll(it.toList()) }
        }

        findViewById<View>(R.id.cardProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        val grid = findViewById<GridLayout>(R.id.shortcuts)
        shortcuts.forEach { addShortcut(grid, it) }
        extraTiles = moreShortcuts.map { addShortcut(grid, it) }

        btnSeeMore = findViewById(R.id.btnSeeMore)
        btnSeeMore.setOnClickListener {
            showingMore = !showingMore
            showMore()
        }
        showMore()

        val sectionList = findViewById<LinearLayout>(R.id.sections)
        sections.forEachIndexed { index, section -> addSection(sectionList, index, section) }

        findViewById<View>(R.id.btnLogOut).setOnClickListener { confirmLogOut() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_MORE, showingMore)
        outState.putIntArray(STATE_EXPANDED, expanded.toIntArray())
    }

    private fun addShortcut(grid: GridLayout, shortcut: Shortcut): View {
        val tile = layoutInflater.inflate(R.layout.item_menu_shortcut, grid, false)
        tile.findViewById<ImageView>(R.id.ivIcon).apply {
            setImageResource(shortcut.icon)
            ImageViewCompat.setImageTintList(this, ColorStateList.valueOf(ContextCompat.getColor(context, shortcut.color)))
        }
        tile.findViewById<TextView>(R.id.tvLabel).setText(shortcut.label)
        // Friends and Marketplace open on top of the Menu, so Back returns here
        val tab = when (shortcut.label) {
            R.string.shortcut_friends -> FriendsActivity::class.java
            R.string.shortcut_marketplace -> MarketplaceActivity::class.java
            else -> null
        }
        if (tab != null) {
            tile.setOnClickListener {
                startActivity(Intent(this, tab))
            }
        }
        grid.addView(tile)
        return tile
    }

    private fun showMore() {
        extraTiles.forEach { it.visibility = if (showingMore) View.VISIBLE else View.GONE }
        btnSeeMore.setText(if (showingMore) R.string.see_less else R.string.see_more)
    }

    private fun addSection(parent: LinearLayout, index: Int, section: Section) {
        val view = layoutInflater.inflate(R.layout.item_menu_section, parent, false)
        view.findViewById<ImageView>(R.id.ivIcon).setImageResource(section.icon)
        view.findViewById<TextView>(R.id.tvTitle).setText(section.title)

        val options = view.findViewById<LinearLayout>(R.id.options)
        for (option in section.options) {
            val row = TextView(this).apply {
                setText(option)
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                textSize = 16f
                gravity = Gravity.CENTER_VERTICAL
                minHeight = resources.getDimensionPixelSize(R.dimen.menu_option_height)
            }
            options.addView(row, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        val chevron = view.findViewById<View>(R.id.ivChevron)
        val show = { open: Boolean ->
            options.visibility = if (open) View.VISIBLE else View.GONE
            chevron.rotation = if (open) 180f else 0f
        }
        view.findViewById<View>(R.id.header).setOnClickListener {
            val open = !expanded.remove(index)
            if (open) expanded.add(index)
            show(open)
        }
        show(index in expanded)
        parent.addView(view)
    }

    private fun confirmLogOut() {
        AlertDialog.Builder(this)
            .setTitle(R.string.log_out_confirm)
            .setPositiveButton(R.string.log_out) { _, _ ->
                Presence.signOut {
                    startActivity(
                        Intent(this, LoginActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    )
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private companion object {
        const val STATE_MORE = "show_more"
        const val STATE_EXPANDED = "expanded"
    }
}
