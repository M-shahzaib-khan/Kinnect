package com.teamkinnect.i230850_i230692

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.MutableData
import com.google.firebase.database.Transaction

/**
 * 16 · Edit profile – opened from Edit profile on your Profile.
 *  - Save sends the new name and bio back to the Profile (the name can't be empty)
 *  - Cancel / back ask before throwing away changes
 *  - Edit on the picture or cover, and the cover camera, open the Photo picker
 *  - Gender opens Female / Male / Custom; the professional-mode link toggles
 */
class EditProfileActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etUsername: EditText
    private lateinit var etWebsite: EditText
    private lateinit var etBio: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var tvAvatar: TextView
    private lateinit var tvGender: TextView
    private lateinit var btnSave: TextView
    private lateinit var btnProfessional: TextView
    private var professional = false
    private var setup = false

    private var saved = User()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        etName = findViewById(R.id.etName)
        etUsername = findViewById(R.id.etUsername)
        etWebsite = findViewById(R.id.etWebsite)
        etBio = findViewById(R.id.etBio)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        tvAvatar = findViewById(R.id.tvAvatar)
        tvGender = findViewById(R.id.tvGender)
        btnSave = findViewById(R.id.btnSave)
        btnProfessional = findViewById(R.id.btnProfessional)
        setup = intent.getBooleanExtra(EXTRA_SETUP, false)

        if (savedInstanceState != null) {
            professional = savedInstanceState.getBoolean(STATE_PROFESSIONAL)
            savedInstanceState.getString(STATE_GENDER)?.let { tvGender.text = it }
        }
        showProfessional()
        loadProfile(fillFields = savedInstanceState == null)

        val btnCancel = findViewById<View>(R.id.btnCancel)
        if (setup) {
            btnCancel.visibility = View.INVISIBLE
            onBackPressedDispatcher.addCallback(this) { finish() }
        } else {
            btnCancel.setOnClickListener { leave() }
            onBackPressedDispatcher.addCallback(this) { leave() }
        }
        btnSave.setOnClickListener { save() }

        val pickPhoto = View.OnClickListener {
            startActivity(Intent(this, PhotoPickerActivity::class.java))
        }
        findViewById<View>(R.id.btnEditPicture).setOnClickListener(pickPhoto)
        findViewById<View>(R.id.btnEditCover).setOnClickListener(pickPhoto)
        findViewById<View>(R.id.btnCoverCamera).setOnClickListener(pickPhoto)

        btnProfessional.setOnClickListener {
            professional = !professional
            showProfessional()
        }
        tvGender.setOnClickListener { pickGender() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_PROFESSIONAL, professional)
        outState.putString(STATE_GENDER, tvGender.text.toString())
    }

    private fun loadProfile(fillFields: Boolean) {
        loadCurrentUser { user ->
            if (user == null) return@loadCurrentUser
            saved = user
            tvAvatar.text = user.initials
            etEmail.setText(user.email.ifEmpty { Db.auth.currentUser?.email.orEmpty() })
            if (!fillFields) return@loadCurrentUser
            etName.setText(user.name)
            etUsername.setText(user.username.ifEmpty { suggestedUsername(user) })
            etWebsite.setText(user.website)
            etBio.setText(user.bio)
            etPhone.setText(user.phone)
            tvGender.text = user.gender
        }
    }

    private fun suggestedUsername(user: User): String =
        user.name.lowercase().split(' ').filter { it.isNotBlank() }.joinToString(".")
            .filter { it.isLetterOrDigit() || it == '.' || it == '_' }

    private fun showProfessional() {
        btnProfessional.setText(if (professional) R.string.switch_personal else R.string.switch_professional)
    }

    private fun pickGender() {
        val menu = PopupMenu(this, tvGender)
        listOf(R.string.female, R.string.male, R.string.custom).forEach { menu.menu.add(it) }
        menu.setOnMenuItemClickListener { item ->
            tvGender.text = item.title
            true
        }
        menu.show()
    }

    private fun save() {
        val uid = Db.uid ?: return
        val name = etName.text.toString().trim()
        val username = etUsername.text.toString().trim().lowercase()
        if (name.isEmpty()) {
            etName.error = getString(R.string.name_required)
            etName.requestFocus()
            return
        }
        if (!USERNAME_PATTERN.matches(username)) {
            etUsername.error = getString(R.string.error_username_format)
            etUsername.requestFocus()
            return
        }

        setBusy(true)
        claimUsername(uid, username) { claimed ->
            if (!claimed) {
                setBusy(false)
                etUsername.error = getString(R.string.error_username_taken)
                etUsername.requestFocus()
                return@claimUsername
            }
            val bio = etBio.text.toString().trim()
            val changes = mapOf(
                "uid" to uid,
                "name" to name,
                "username" to username,
                "website" to etWebsite.text.toString().trim(),
                "bio" to bio,
                "phone" to etPhone.text.toString().trim(),
                "gender" to tvGender.text.toString(),
                "profileComplete" to true
            )
            Db.user(uid).updateChildren(changes)
                .addOnSuccessListener {
                    if (saved.username.isNotEmpty() && saved.username != username) {
                        Db.username(saved.username).removeValue()
                    }
                    RecentLogin.save(this, saved.email.ifEmpty { Db.auth.currentUser?.email.orEmpty() }, name)
                    finishSaved(name, bio)
                }
                .addOnFailureListener {
                    setBusy(false)
                    Toast.makeText(this, R.string.error_profile_not_saved, Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun claimUsername(uid: String, username: String, onResult: (Boolean) -> Unit) {
        Db.username(username).runTransaction(object : Transaction.Handler {
            override fun doTransaction(current: MutableData): Transaction.Result {
                val owner = current.getValue(String::class.java)
                if (owner != null && owner != uid) return Transaction.abort()
                current.value = uid
                return Transaction.success(current)
            }

            override fun onComplete(error: DatabaseError?, committed: Boolean, snapshot: DataSnapshot?) {
                onResult(error == null && committed)
            }
        })
    }

    private fun finishSaved(name: String, bio: String) {
        if (setup) {
            openSignedIn(User(profileComplete = true))
            return
        }
        val result = Intent()
            .putExtra(EXTRA_NAME, name)
            .putExtra(EXTRA_BIO, bio)
        setResult(Activity.RESULT_OK, result)
        finish()
    }

    private fun setBusy(busy: Boolean) {
        btnSave.isEnabled = !busy
        btnSave.alpha = if (busy) 0.5f else 1f
    }

    /** Closes straight away when nothing changed, otherwise asks first. */
    private fun leave() {
        val changed = etName.text.toString().trim() != saved.name ||
            etUsername.text.toString().trim() != saved.username ||
            etBio.text.toString().trim() != saved.bio
        if (!changed) {
            finish()
            return
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.discard_changes)
            .setPositiveButton(R.string.discard) { _, _ -> finish() }
            .setNegativeButton(R.string.keep_editing, null)
            .show()
    }

    companion object {
        const val EXTRA_NAME = "name"
        const val EXTRA_BIO = "bio"
        const val EXTRA_SETUP = "setup"

        private const val STATE_PROFESSIONAL = "professional"
        private const val STATE_GENDER = "gender"

        private val USERNAME_PATTERN = Regex("^[a-z0-9._]{3,30}$")
    }
}
