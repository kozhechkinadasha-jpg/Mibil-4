package com.example.kozhechkinadariaandreevna

import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.content.edit

class CounterService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        prefs.edit {
            putInt(KEY_RUNS, prefs.getInt(KEY_RUNS, 0) + 1)
        }
        stopSelf(startId)
        return START_NOT_STICKY
    }

    companion object {
        const val PREFS = "counter_svc"
        const val KEY_RUNS = "runs"
    }
}
