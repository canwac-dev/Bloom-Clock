package com.saat.app

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import org.json.JSONArray
import org.json.JSONObject

class Bridge(private val c: Context) {
    private var pv: MediaPlayer? = null
    private val h = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun sync(json: String) {
        val o = JSONObject(json)
        Alarms.prefs(c).edit()
            .putString("alarms", (o.optJSONArray("a") ?: JSONArray()).toString())
            .putFloat("vol", o.optDouble("v", 0.8).toFloat())
            .putString("style", o.optString("c", "clover"))
            .putString("th", o.optString("t", "blue"))
            .putString("lang", o.optString("l", "tr"))
            .apply()
        Alarms.schedule(c)
        ClockWidget.refresh(c)
    }

    @JavascriptInterface
    fun sounds(): String {
        val arr = JSONArray()
        try {
            val rm = RingtoneManager(c)
            rm.setType(RingtoneManager.TYPE_ALARM)
            val cur = rm.cursor
            while (cur.moveToNext()) {
                val title = cur.getString(RingtoneManager.TITLE_COLUMN_INDEX)
                val uri = rm.getRingtoneUri(cur.position)
                arr.put(JSONObject().put("n", title).put("u", uri.toString()))
            }
        } catch (e: Exception) { }
        return arr.toString()
    }

    @JavascriptInterface
    fun preview(u: String) {
        h.post {
            try {
                pv?.release()
                val m = MediaPlayer()
                m.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build())
                m.setDataSource(c, Uri.parse(u))
                m.prepare()
                m.start()
                pv = m
            } catch (e: Exception) { }
        }
    }

    @JavascriptInterface
    fun stopPreview() {
        h.post {
            try { pv?.release() } catch (e: Exception) { }
            pv = null
        }
    }

    @JavascriptInterface
    fun pickSound(cur: String) {
        val act = c as? android.app.Activity ?: return
        act.runOnUiThread {
            try {
                val i = android.content.Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                i.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                i.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                i.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                i.putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Alarm sesi")
                if (cur.isNotEmpty()) i.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(cur))
                act.startActivityForResult(i, 77)
            } catch (e: Exception) { }
        }
    }

    @JavascriptInterface
    fun fired(): String = Alarms.prefs(c).getString("fired", "[]") ?: "[]"

    @JavascriptInterface
    fun clearFired() {
        Alarms.prefs(c).edit().putString("fired", "[]").apply()
    }
}
