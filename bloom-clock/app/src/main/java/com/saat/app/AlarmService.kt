package com.saat.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import org.json.JSONObject

class AlarmService : Service() {
    private var mp: MediaPlayer? = null
    private var json = "{}"
    private val h = Handler(Looper.getMainLooper())

    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val i = intent ?: return START_NOT_STICKY
        when (i.action) {
            "STOP" -> { finishAlarm(); return START_NOT_STICKY }
            "SNOOZE" -> { Alarms.snooze(this, json); finishAlarm(); return START_NOT_STICKY }
            "VOL" -> {
                val v = i.getFloatExtra("v", 0.8f)
                Alarms.prefs(this).edit().putFloat("vol", v).apply()
                mp?.setVolume(v, v)
                return START_NOT_STICKY
            }
        }
        json = i.getStringExtra("alarm") ?: json
        begin(JSONObject(json))
        return START_NOT_STICKY
    }

    private fun begin(a: JSONObject) {
        val nm = getSystemService(NotificationManager::class.java)
        val ch = NotificationChannel("alarm", "Alarm", NotificationManager.IMPORTANCE_HIGH)
        ch.setSound(null, null)
        ch.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        nm.createNotificationChannel(ch)

        val open = PendingIntent.getActivity(
            this, 0,
            Intent(this, AlarmActivity::class.java).putExtra("alarm", a.toString()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val lb = Alarms.labels(this)
        val sn = PendingIntent.getService(this, 1, Intent(this, AlarmService::class.java).setAction("SNOOZE"), PendingIntent.FLAG_IMMUTABLE)
        val st = PendingIntent.getService(this, 2, Intent(this, AlarmService::class.java).setAction("STOP"), PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(this, "alarm")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(Alarms.name(this, a))
            .setContentText(a.optString("t"))
            .setCategory(Notification.CATEGORY_ALARM)
            .setOngoing(true)
            .setFullScreenIntent(open, true)
            .setContentIntent(open)
            .addAction(android.R.drawable.ic_media_pause, lb[0], sn)
            .addAction(android.R.drawable.ic_delete, lb[1], st)
            .build()
        if (Build.VERSION.SDK_INT >= 29) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        else startForeground(1, n)

        play(a)
        if (a.optBoolean("vib", true)) {
            val v = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            v.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 600, 400), 0))
        }
        h.postDelayed({ finishAlarm() }, 10 * 60 * 1000L)
    }

    private fun play(a: JSONObject) {
        val s = a.optString("sound", "")
        val def: Uri? = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        val uri: Uri? = if (s.startsWith("p:")) Uri.parse(s.substring(2)) else def
        val vol = Alarms.prefs(this).getFloat("vol", 0.8f)
        try {
            start(uri ?: return, vol)
        } catch (e: Exception) {
            try { start(def ?: return, vol) } catch (e2: Exception) { }
        }
    }

    private fun start(u: Uri, vol: Float) {
        mp?.release()
        val m = MediaPlayer()
        m.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        m.setDataSource(this, u)
        m.isLooping = true
        m.setVolume(vol, vol)
        m.prepare()
        m.start()
        mp = m
    }

    private fun finishAlarm() {
        h.removeCallbacksAndMessages(null)
        mp?.release()
        mp = null
        (getSystemService(Context.VIBRATOR_SERVICE) as Vibrator).cancel()
        sendBroadcast(Intent("com.saat.app.CLOSE").setPackage(packageName))
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        mp?.release()
        super.onDestroy()
    }
}
