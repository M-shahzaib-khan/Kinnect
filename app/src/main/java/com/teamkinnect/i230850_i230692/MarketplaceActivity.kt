package com.teamkinnect.i230850_i230692

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity

/**
 * 23 · Marketplace – the Marketplace tab.
 *  - Categories filters today's picks; Sell opens Create post
 *  - The area link changes the search radius
 */
class MarketplaceActivity : AppCompatActivity() {

    private class Listing(
        @param:DrawableRes val photo: Int,
        @param:StringRes val price: Int,
        @param:StringRes val title: Int,
        @param:StringRes val area: Int,
        @param:StringRes val category: Int,
        val justListed: Boolean = false
    )

    private val listings = listOf(
        Listing(R.drawable.img_tile_green, R.string.listing_bike_price, R.string.listing_bike_title,
            R.string.listing_bike_area, R.string.category_vehicles, justListed = true),
        Listing(R.drawable.img_tile_pink, R.string.listing_chair_price, R.string.listing_chair_title,
            R.string.listing_chair_area, R.string.category_furniture),
        Listing(R.drawable.img_tile_blue, R.string.listing_desk_price, R.string.listing_desk_title,
            R.string.listing_desk_area, R.string.category_furniture),
        Listing(R.drawable.img_tile_beige, R.string.listing_pots_price, R.string.listing_pots_title,
            R.string.listing_pots_area, R.string.category_home_garden, justListed = true)
    )

    private val categories = listOf(
        R.string.category_all, R.string.category_vehicles, R.string.category_furniture, R.string.category_home_garden
    )
    private val radiiKm = listOf(10, 20, 40)

    private lateinit var grid: GridLayout
    private lateinit var tvCategory: TextView
    private lateinit var btnLocation: TextView
    @StringRes private var category = R.string.category_all
    private var radiusKm = 40

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_marketplace)
        setUpTabs(Tab.MARKETPLACE)

        grid = findViewById(R.id.listings)
        tvCategory = findViewById(R.id.tvCategory)
        btnLocation = findViewById(R.id.btnLocation)

        savedInstanceState?.let {
            category = categories.getOrElse(it.getInt(STATE_CATEGORY)) { R.string.category_all }
            radiusKm = it.getInt(STATE_RADIUS, radiusKm)
        }

        findViewById<View>(R.id.btnSell).setOnClickListener {
            startActivity(Intent(this, CreatePostActivity::class.java))
        }
        findViewById<View>(R.id.btnCategories).setOnClickListener { pickCategory(it) }
        btnLocation.setOnClickListener { pickRadius() }

        showRadius()
        showListings()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_CATEGORY, categories.indexOf(category))
        outState.putInt(STATE_RADIUS, radiusKm)
    }

    private fun pickCategory(anchor: View) {
        val menu = PopupMenu(this, anchor)
        categories.forEachIndexed { i, label -> menu.menu.add(0, i, i, label) }
        menu.setOnMenuItemClickListener { item ->
            category = categories[item.itemId]
            showListings()
            true
        }
        menu.show()
    }

    private fun pickRadius() {
        val menu = PopupMenu(this, btnLocation)
        radiiKm.forEachIndexed { i, km -> menu.menu.add(0, i, i, getString(R.string.market_location, km)) }
        menu.setOnMenuItemClickListener { item ->
            radiusKm = radiiKm[item.itemId]
            showRadius()
            true
        }
        menu.show()
    }

    private fun showRadius() {
        btnLocation.text = getString(R.string.market_location, radiusKm)
    }

    /** Rebuilds the grid with the listings in the chosen category. */
    private fun showListings() {
        tvCategory.setText(if (category == R.string.category_all) R.string.categories else category)
        grid.removeAllViews()
        val shown = listings.filter { category == R.string.category_all || it.category == category }
        for (listing in shown) {
            val tile = layoutInflater.inflate(R.layout.item_listing, grid, false)
            tile.findViewById<ImageView>(R.id.ivPhoto).setImageResource(listing.photo)
            tile.findViewById<View>(R.id.tvJustListed).visibility = if (listing.justListed) View.VISIBLE else View.GONE
            tile.findViewById<TextView>(R.id.tvPrice).setText(listing.price)
            tile.findViewById<TextView>(R.id.tvTitle).setText(listing.title)
            tile.findViewById<TextView>(R.id.tvArea).setText(listing.area)
            grid.addView(tile)
        }
        findViewById<View>(R.id.tvNoListings).visibility = if (shown.isEmpty()) View.VISIBLE else View.GONE
    }

    private companion object {
        const val STATE_CATEGORY = "category"
        const val STATE_RADIUS = "radius_km"
    }
}
