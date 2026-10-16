package com.teamkinnect.i230850_i230692

import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

/**
 * 08 · Photo picker – opened from Photo/video on Create post.
 *  - Tapping a photo selects it (numbered in tap order) and shows it in the preview;
 *    tapping again deselects it
 *  - "Next (n)" returns to Create post, Cancel goes back without choosing
 *  - Gallery / Photo / Video tabs move the teal indicator
 */
class PhotoPickerActivity : AppCompatActivity() {

    private class GalleryItem(@param:DrawableRes val tile: Int, val isVideo: Boolean = false)

    /** The 16 tiles of the design, row by row. */
    private val items = listOf(
        GalleryItem(R.drawable.img_tile_beige), GalleryItem(R.drawable.img_tile_sea),
        GalleryItem(R.drawable.img_tile_lavender), GalleryItem(R.drawable.img_tile_blue),
        GalleryItem(R.drawable.img_tile_green), GalleryItem(R.drawable.img_tile_pink),
        GalleryItem(R.drawable.img_tile_night, isVideo = true), GalleryItem(R.drawable.img_tile_sea),
        GalleryItem(R.drawable.img_tile_lavender), GalleryItem(R.drawable.img_tile_beige),
        GalleryItem(R.drawable.img_tile_green), GalleryItem(R.drawable.img_tile_blue),
        GalleryItem(R.drawable.img_tile_pink), GalleryItem(R.drawable.img_tile_night),
        GalleryItem(R.drawable.img_tile_blue), GalleryItem(R.drawable.img_tile_beige)
    )

    /** Indexes of selected tiles, in the order they were picked. */
    private val selected = mutableListOf(0, 5)

    private lateinit var tiles: List<View>
    private lateinit var ivPreview: ImageView
    private lateinit var btnNext: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_photo_picker)

        ivPreview = findViewById(R.id.ivPreview)
        btnNext = findViewById(R.id.btnNext)

        savedInstanceState?.getIntArray(STATE_SELECTED)?.let {
            selected.clear()
            selected.addAll(it.toList())
        }

        val grid = findViewById<GridLayout>(R.id.galleryGrid)
        tiles = items.mapIndexed { index, item ->
            val tile = layoutInflater.inflate(R.layout.item_gallery_tile, grid, false)
            tile.findViewById<ImageView>(R.id.ivTile).setImageResource(item.tile)
            tile.contentDescription = getString(R.string.cd_gallery_photo, index + 1)
            if (item.isVideo) {
                tile.findViewById<View>(R.id.tvDuration).visibility = View.VISIBLE
                tile.findViewById<View>(R.id.tvBadge).visibility = View.GONE
            }
            tile.setOnClickListener { toggle(index) }
            grid.addView(tile)
            tile
        }

        findViewById<View>(R.id.btnCancel).setOnClickListener { finish() }
        btnNext.setOnClickListener { finish() }

        setUpSourceTabs()
        refresh()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putIntArray(STATE_SELECTED, selected.toIntArray())
    }

    private fun toggle(index: Int) {
        if (!selected.remove(index)) selected.add(index)
        // Preview follows the photo that was just tapped
        ivPreview.setImageResource(
            if (index == 0) R.drawable.img_beach_wide else items[index].tile
        )
        refresh()
    }

    /** Redraws frames, number badges and the Next button from [selected]. */
    private fun refresh() {
        tiles.forEachIndexed { index, tile ->
            val order = selected.indexOf(index)
            val isSelected = order >= 0
            tile.findViewById<View>(R.id.tileFrame).visibility = if (isSelected) View.VISIBLE else View.GONE
            tile.findViewById<TextView>(R.id.tvBadge).apply {
                text = if (isSelected) (order + 1).toString() else ""
                setBackgroundResource(if (isSelected) R.drawable.bg_select_number else R.drawable.bg_select_ring)
            }
        }

        val count = selected.size
        btnNext.text = if (count > 0) getString(R.string.next_count, count) else getString(R.string.next)
        btnNext.isEnabled = count > 0
        btnNext.setTextColor(
            ContextCompat.getColor(this, if (count > 0) R.color.primary_teal else R.color.text_secondary)
        )
    }

    private fun setUpSourceTabs() {
        val tabs = listOf<FrameLayout>(
            findViewById(R.id.tabGallery), findViewById(R.id.tabPhoto), findViewById(R.id.tabVideo)
        )
        for (tab in tabs) {
            tab.setOnClickListener {
                for (other in tabs) {
                    val active = other == tab
                    // child 0 = indicator bar, child 1 = label
                    other.getChildAt(0).visibility = if (active) View.VISIBLE else View.INVISIBLE
                    (other.getChildAt(1) as TextView).setTextColor(
                        ContextCompat.getColor(this, if (active) R.color.primary_teal else R.color.text_icon)
                    )
                }
            }
        }
    }

    private companion object {
        const val STATE_SELECTED = "selected"
    }
}
