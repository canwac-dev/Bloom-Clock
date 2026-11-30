package com.saat.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.json.JSONObject

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val json = i.getStringExtra("alarm") ?: return
        val a = JSONObject(json)
        if (!a.optBoolean("sz", false)) Alarms.onFired(c, a)
        Alarms.schedule(c)
        c.startForegroundService(Intent(c, AlarmService::class.java).putExtra("alarm", json))
    }
}
