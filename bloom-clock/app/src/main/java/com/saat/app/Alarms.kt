package com.saat.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

object Alarms {
    fun prefs(c: Context) = c.getSharedPreferences("saat", Context.MODE_PRIVATE)

    fun list(c: Context): JSONArray =
        try { JSONArray(prefs(c).getString("alarms", "[]")) } catch (e: Exception) { JSONArray() }

    private fun hasDay(days: JSONArray, d: Int): Boolean {
        for (i in 0 until days.length()) if (days.optInt(i, -1) == d) return true
        return false
    }

    fun nextTrigger(a: JSONObject, now: Long): Long {
        if (!a.optBoolean("on", false)) return Long.MAX_VALUE
        val p = a.optString("t", "07:00").split(":")
        val h = p[0].toInt()
        val m = p[1].toInt()
        val days = a.optJSONArray("days") ?: JSONArray()
        for (k in 0..7) {
            val cal = Calendar.getInstance()
            cal.timeInMillis = now
            cal.add(Calendar.DAY_OF_YEAR, k)
            cal.set(Calendar.HOUR_OF_DAY, h)
            cal.set(Calendar.MINUTE, m)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            if (cal.timeInMillis <= now) continue
            val dow = cal.get(Calendar.DAY_OF_WEEK) - 1
            if (days.length() == 0 || hasDay(days, dow)) return cal.timeInMillis
        }
        return Long.MAX_VALUE
    }

    private fun am(c: Context) = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    private fun setAt(c: Context, code: Int, at: Long, json: String) {
        val i = Intent(c, AlarmReceiver::class.java).putExtra("alarm", json)
        val pi = PendingIntent.getBroadcast(c, code, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val show = PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        try {
            am(c).setAlarmClock(AlarmManager.AlarmClockInfo(at, show), pi)
        } catch (e: SecurityException) {
        }
    }

    private fun cancel(c: Context, code: Int) {
        val pi = PendingIntent.getBroadcast(
            c, code, Intent(c, AlarmReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            am(c).cancel(pi)
            pi.cancel()
        }
    }

    fun schedule(c: Context) {
        val now = System.currentTimeMillis()
        val arr = list(c)
        var best: JSONObject? = null
        var bt = Long.MAX_VALUE
        for (i in 0 until arr.length()) {
            val a = arr.getJSONObject(i)
            val t = nextTrigger(a, now)
            if (t < bt) { bt = t; best = a }
        }
        val b = best
        if (b == null) cancel(c, 1) else setAt(c, 1, bt, b.toString())
    }

    fun snooze(c: Context, json: String) {
        val a = JSONObject(json)
        a.put("sz", true)
        setAt(c, 2, System.currentTimeMillis() + 5 * 60 * 1000L, a.toString())
    }

    fun onFired(c: Context, a: JSONObject) {
        val days = a.optJSONArray("days")
        if (days != null && days.length() > 0) return
        val id = a.optInt("id", -1)
        val arr = list(c)
        for (i in 0 until arr.length()) {
            val x = arr.getJSONObject(i)
            if (x.optInt("id") == id) x.put("on", false)
        }
        val fired = try { JSONArray(prefs(c).getString("fired", "[]")) } catch (e: Exception) { JSONArray() }
        fired.put(id)
        prefs(c).edit().putString("alarms", arr.toString()).putString("fired", fired.toString()).apply()
    }

    fun name(c: Context, a: JSONObject): String {
        val n = a.optString("name", "")
        if (n.isNotEmpty()) return n
        return when (prefs(c).getString("lang", "tr")) { "de" -> "Wecker"; else -> "Alarm" }
    }

    fun labels(c: Context): Array<String> = when (prefs(c).getString("lang", "tr")) {
        "en" -> arrayOf("Snooze", "Dismiss")
        "de" -> arrayOf("Schlummern", "Beenden")
        else -> arrayOf("Ertele", "Kapat")
    }

    // bg, card, accent, text, ink
    fun theme(c: Context): IntArray = when (prefs(c).getString("th", "blue")) {
        "black" -> intArrayOf(0xFF000000.toInt(), 0xFF27272E.toInt(), 0xFFE4E4EC.toInt(), 0xFFF2F2F5.toInt(), 0xFF0B0B0F.toInt())
        "red" -> intArrayOf(0xFF1A0508.toInt(), 0xFF4A1817.toInt(), 0xFFE2514F.toInt(), 0xFFFFE9E6.toInt(), 0xFF2A0505.toInt())
        else -> intArrayOf(0xFF050A3B.toInt(), 0xFF1B2A85.toInt(), 0xFF6F9DFF.toInt(), 0xFFEAEDFF.toInt(), 0xFF06104A.toInt())
    }
}
