package com.teamkinnect.i230850_i230692

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.ContextCompat
import androidx.core.view.updateLayoutParams
import androidx.core.widget.ImageViewCompat

/** The tabs of include_tab_bar; Home is the root the other tabs sit on. */
enum class Tab(@param:IdRes val id: Int, @param:StringRes val title: Int, val screen: Class<out Activity>) {
    HOME(R.id.tabHome, R.string.tab_home, HomeActivity::class.java),
    FRIENDS(R.id.tabFriends, R.string.friends_title, FriendsActivity::class.java),
    MARKETPLACE(R.id.tabMarketplace, R.string.tab_marketplace, MarketplaceActivity::class.java),
    NOTIFICATIONS(R.id.tabNotifications, R.string.tab_notifications, NotificationsActivity::class.java),
    MENU(R.id.tabMenu, R.string.tab_menu, MenuActivity::class.java)
}

/**
 * Wires the shared top bar and tab bar for [current]:
 *  - tints the active tab teal and moves the underline under it
 *  - sets the big title (Friends / Notifications / Menu) when the screen uses include_tab_top_bar
 *  - search opens Search, chats opens Chats
 *  - other tabs open on top, so Back always returns to the screen you came from;
 *    the Home tab jumps back to the existing Home and closes everything above it
 */
fun AppCompatActivity.setUpTabs(current: Tab) {
    val teal = ContextCompat.getColor(this, R.color.primary_teal)
    findViewById<ImageView>(current.id)?.let { ImageViewCompat.setImageTintList(it, ColorStateList.valueOf(teal)) }
    findViewById<View>(R.id.tabIndicator)?.updateLayoutParams<ConstraintLayout.LayoutParams> {
        startToStart = current.id
        endToEnd = current.id
    }
    findViewById<TextView>(R.id.tvTabTitle)?.setText(current.title)

    findViewById<View>(R.id.btnSearch)?.setOnClickListener {
        startActivity(Intent(this, SearchActivity::class.java))
    }
    findViewById<View>(R.id.btnChats)?.setOnClickListener {
        startActivity(Intent(this, ChatsActivity::class.java))
    }

    for (tab in Tab.entries) {
        if (tab == current) continue
        findViewById<View>(tab.id)?.setOnClickListener {
            val intent = Intent(this, tab.screen)
            if (tab == Tab.HOME) intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            val fade = ActivityOptionsCompat.makeCustomAnimation(this, R.anim.fade_in, R.anim.fade_out)
            startActivity(intent, fade.toBundle())
        }
    }
}
