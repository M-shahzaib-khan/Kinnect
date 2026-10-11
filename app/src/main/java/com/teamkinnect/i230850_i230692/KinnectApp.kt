package com.teamkinnect.i230850_i230692

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.firebase.auth.FirebaseAuth

class KinnectApp : Application() {

    override fun onCreate() {
        super.onCreate()

        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) = Presence.setAppVisible(true)
            override fun onStop(owner: LifecycleOwner) = Presence.setAppVisible(false)
        })

        FirebaseAuth.getInstance().addAuthStateListener { Presence.refresh() }
    }
}
