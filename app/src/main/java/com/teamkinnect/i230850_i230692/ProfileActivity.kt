package com.teamkinnect.i230850_i230692

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

/**
 * 15 · Profile – your own profile, opened from your avatar on Home.
 *  - Add to story opens the Camera; the camera buttons on the cover and avatar open the Photo picker
 *  - Edit profile opens Edit profile and shows the saved name and bio; more copies the profile link
 *  - Posts / Photos / Videos / Groups select a tab; Find friends opens Friends, search opens Search
 *  - Omar's friend tile opens his profile
 */
class ProfileActivity : AppCompatActivity() {

    private lateinit var tvTitleName: TextView
    private lateinit var tvName: TextView
    private lateinit var tvBio: TextView
    private lateinit var tabs: LinearLayout
    private var selectedTab = 0

    private val editProfile = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            data.getStringExtra(EditProfileActivity.EXTRA_NAME)?.let(::showName)
            data.getStringExtra(EditProfileActivity.EXTRA_BIO)?.let { tvBio.text = it }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        tvTitleName = findViewById(R.id.tvTitleName)
        tvName = findViewById(R.id.tvName)
        tvBio = findViewById(R.id.tvBio)
        tabs = findViewById(R.id.profileTabs)

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.btnSearch).setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }

        val pickPhoto = View.OnClickListener {
            startActivity(Intent(this, PhotoPickerActivity::class.java))
        }
        findViewById<View>(R.id.btnCoverCamera).setOnClickListener(pickPhoto)
        findViewById<View>(R.id.btnAvatarCamera).setOnClickListener(pickPhoto)

        findViewById<View>(R.id.btnAddToStory).setOnClickListener {
            startActivity(Intent(this, CameraActivity::class.java))
        }
        findViewById<View>(R.id.btnEditProfile).setOnClickListener {
            editProfile.launch(
                Intent(this, EditProfileActivity::class.java)
                    .putExtra(EditProfileActivity.EXTRA_NAME, tvName.text.toString())
                    .putExtra(EditProfileActivity.EXTRA_BIO, tvBio.text.toString())
            )
        }
        findViewById<View>(R.id.btnProfileMore).setOnClickListener { showMoreMenu(it) }
        findViewById<View>(R.id.btnFindFriends).setOnClickListener {
            startActivity(Intent(this, FriendsActivity::class.java))
        }
        findViewById<View>(R.id.tileOmar).setOnClickListener {
            startActivity(Intent(this, OtherProfileActivity::class.java))
        }

        for (i in 0 until tabs.childCount) {
            tabs.getChildAt(i).setOnClickListener { selectTab(i) }
        }

        savedInstanceState?.let {
            selectedTab = it.getInt(STATE_TAB)
            it.getString(STATE_NAME)?.let(::showName)
            it.getString(STATE_BIO)?.let { bio -> tvBio.text = bio }
        }
        selectTab(selectedTab)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_TAB, selectedTab)
        outState.putString(STATE_NAME, tvName.text.toString())
        outState.putString(STATE_BIO, tvBio.text.toString())
    }

    private fun showName(name: String) {
        tvTitleName.text = name
        tvName.text = name
    }

    private fun selectTab(index: Int) {
        selectedTab = index
        for (i in 0 until tabs.childCount) tabs.getChildAt(i).isSelected = i == index
    }

    private fun showMoreMenu(anchor: View) {
        val menu = PopupMenu(this, anchor)
        menu.menu.add(R.string.copy_profile_link)
        menu.setOnMenuItemClickListener {
            val clipboard = getSystemService(ClipboardManager::class.java)
            clipboard?.setPrimaryClip(ClipData.newPlainText(getString(R.string.my_name), getString(R.string.profile_link)))
            Toast.makeText(this, R.string.link_copied, Toast.LENGTH_SHORT).show()
            true
        }
        menu.show()
    }

    private companion object {
        const val STATE_TAB = "tab"
        const val STATE_NAME = "name"
        const val STATE_BIO = "bio"
    }
}
