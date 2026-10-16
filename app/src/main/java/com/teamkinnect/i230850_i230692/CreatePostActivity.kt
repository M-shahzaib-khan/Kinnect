package com.teamkinnect.i230850_i230692

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged

/**
 * 07 · Create post – opened from the Home composer.
 *  - Close returns to Home; Post is enabled only when there is text
 *  - A colour swatch puts the text on a coloured card, "Aa" goes back to plain text
 *  - Photo/video opens the Photo picker, Camera opens the Camera
 */
class CreatePostActivity : AppCompatActivity() {

    private lateinit var etPostText: EditText
    private lateinit var postCanvas: View
    private lateinit var regularFace: Typeface
    private lateinit var boldFace: Typeface

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_post)

        etPostText = findViewById(R.id.etPostText)
        postCanvas = findViewById(R.id.postCanvas)
        regularFace = etPostText.typeface
        boldFace = Typeface.create(regularFace, Typeface.BOLD)

        findViewById<View>(R.id.btnClose).setOnClickListener { finish() }

        val btnPost = findViewById<Button>(R.id.btnPost)
        btnPost.setOnClickListener { finish() }
        etPostText.doAfterTextChanged { text ->
            val hasText = !text.isNullOrBlank()
            btnPost.isEnabled = hasText
            btnPost.alpha = if (hasText) 1f else 0.5f
        }

        // First child is the plain "Aa" swatch, the rest carry their colour as backgroundTint
        val swatches = findViewById<LinearLayout>(R.id.swatches)
        for (i in 0 until swatches.childCount) {
            val swatch = swatches.getChildAt(i)
            swatch.setOnClickListener {
                val colour = swatch.backgroundTintList?.defaultColor
                if (i == 0 || colour == null) showPlainText() else showOnColour(colour)
            }
        }

        findViewById<View>(R.id.optPhotoVideo).setOnClickListener {
            startActivity(Intent(this, PhotoPickerActivity::class.java))
        }
        findViewById<View>(R.id.optCamera).setOnClickListener {
            startActivity(Intent(this, CameraActivity::class.java))
        }
    }

    private fun showPlainText() {
        postCanvas.setBackgroundColor(ContextCompat.getColor(this, R.color.surface))
        etPostText.minHeight = 0
        etPostText.gravity = Gravity.TOP or Gravity.START
        etPostText.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
        etPostText.typeface = regularFace
    }

    private fun showOnColour(colour: Int) {
        postCanvas.setBackgroundColor(colour)
        etPostText.minHeight = resources.getDimensionPixelSize(R.dimen.coloured_post_min_height)
        etPostText.gravity = Gravity.CENTER
        etPostText.setTextColor(ContextCompat.getColor(this, R.color.white))
        etPostText.typeface = boldFace
    }
}
