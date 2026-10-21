package com.teamkinnect.i230850_i230692

import android.os.Handler
import android.os.Looper
import com.google.android.gms.tasks.Task
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener

object Presence {

    private var appVisible = false
    private var onlineUid: String? = null
    private var connectedRef: DatabaseReference? = null

    private val connectedListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            val uid = onlineUid ?: return
            if (snapshot.getValue(Boolean::class.java) != true) return
            Db.user(uid).onDisconnect().updateChildren(offlineValues())
            Db.user(uid).updateChildren(mapOf("online" to true, "lastSeen" to ServerValue.TIMESTAMP))
        }

        override fun onCancelled(error: DatabaseError) = Unit
    }

    fun setAppVisible(visible: Boolean) {
        appVisible = visible
        refresh()
    }

    fun refresh() {
        val uid = Db.uid
        if (appVisible && uid != null) goOnline(uid) else goOffline()
    }

    fun signOut(onDone: () -> Unit) {
        var finished = false
        val finish = {
            if (!finished) {
                finished = true
                Db.auth.signOut()
                onDone()
            }
        }
        val write = goOffline()
        if (write == null) {
            finish()
            return
        }
        write.addOnCompleteListener { finish() }
        Handler(Looper.getMainLooper()).postDelayed({ finish() }, SIGN_OUT_TIMEOUT_MS)
    }

    private fun goOnline(uid: String) {
        if (onlineUid == uid) return
        goOffline()
        onlineUid = uid
        connectedRef = FirebaseDatabase.getInstance().getReference(".info/connected").also {
            it.addValueEventListener(connectedListener)
        }
    }

    private fun goOffline(): Task<Void>? {
        val uid = onlineUid ?: return null
        connectedRef?.removeEventListener(connectedListener)
        connectedRef = null
        onlineUid = null
        Db.user(uid).onDisconnect().cancel()
        return Db.user(uid).updateChildren(offlineValues())
    }

    private fun offlineValues(): Map<String, Any> = mapOf("online" to false, "lastSeen" to ServerValue.TIMESTAMP)

    private const val SIGN_OUT_TIMEOUT_MS = 2000L
}
