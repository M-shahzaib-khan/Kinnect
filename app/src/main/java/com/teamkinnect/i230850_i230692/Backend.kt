package com.teamkinnect.i230850_i230692

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.Exclude
import com.google.firebase.database.FirebaseDatabase

object Db {
    val auth: FirebaseAuth get() = FirebaseAuth.getInstance()
    val root: DatabaseReference get() = FirebaseDatabase.getInstance().reference

    val uid: String? get() = auth.currentUser?.uid

    fun user(uid: String): DatabaseReference = root.child("users").child(uid)
    fun username(name: String): DatabaseReference = root.child("usernames").child(name.replace('.', ','))
}

data class User(
    val uid: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val name: String = "",
    val email: String = "",
    val username: String = "",
    val bio: String = "",
    val website: String = "",
    val phone: String = "",
    val gender: String = "",
    val birthday: String = "",
    val profileComplete: Boolean = false,
    val online: Boolean = false,
    val lastSeen: Long = 0L,
    val createdAt: Long = 0L
) {
    @get:Exclude
    val initials: String
        get() = name.split(' ').filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }
}

object RecentLogin {
    private const val PREFS = "recent_login"
    private const val KEY_EMAIL = "email"
    private const val KEY_NAME = "name"

    class Account(val email: String, val name: String)

    fun get(context: Context): Account? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val email = prefs.getString(KEY_EMAIL, null) ?: return null
        return Account(email, prefs.getString(KEY_NAME, null) ?: email)
    }

    fun save(context: Context, email: String, name: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_EMAIL, email)
            .putString(KEY_NAME, name.ifBlank { email })
            .apply()
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }
}

fun Activity.openSignedIn(user: User?) {
    val intent = if (user != null && !user.profileComplete) {
        Intent(this, EditProfileActivity::class.java).putExtra(EditProfileActivity.EXTRA_SETUP, true)
    } else {
        Intent(this, HomeActivity::class.java)
    }
    startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
}

fun loadCurrentUser(onLoaded: (User?) -> Unit) {
    val uid = Db.uid ?: return onLoaded(null)
    Db.user(uid).get()
        .addOnSuccessListener { onLoaded(it.getValue(User::class.java)) }
        .addOnFailureListener { onLoaded(null) }
}
