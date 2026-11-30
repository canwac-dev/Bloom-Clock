package com.saat.app

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.res.ColorStateList
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import org.json.JSONObject

class AlarmActivity : Activity() {
    private val closer = object : BroadcastReceiver() {
        override fun onReceive(c: Context?, i: Intent?) { finish() }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)

        val t = Alarms.theme(this)
        val a = JSONObject(intent.getStringExtra("alarm") ?: "{}")
        val lb = Alarms.labels(this)
        window.statusBarColor = t[0]
        window.navigationBarColor = t[0]

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.gravity = Gravity.CENTER
        root.setBackgroundColor(t[0])
        root.setPadding(dp(28), dp(28), dp(28), dp(28))

        fun label(txt: String, sp: Float, col: Int): TextView {
            val v = TextView(this)
            v.text = txt
            v.textSize = sp
            v.setTextColor(col)
            v.gravity = Gravity.CENTER
            v.setTypeface(v.typeface, Typeface.BOLD)
            return v
        }
        root.addView(label(Alarms.name(this, a), 22f, t[2]))
        root.addView(label(a.optString("t", "--:--"), 88f, t[3]))

        val seek = SeekBar(this)
        seek.max = 100
        seek.progress = (Alarms.prefs(this).getFloat("vol", 0.8f) * 100).toInt().coerceAtLeast(5)
        seek.progressTintList = ColorStateList.valueOf(t[2])
        seek.thumbTintList = ColorStateList.valueOf(t[2])
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) {
                if (user) startService(
                    Intent(this@AlarmActivity, AlarmService::class.java)
                        .setAction("VOL").putExtra("v", maxOf(p, 5) / 100f)
                )
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        val sp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        sp.topMargin = dp(40)
        root.addView(seek, sp)

        fun button(txt: String, bg: Int, fg: Int, action: String): Button {
            val bt = Button(this)
            bt.text = txt
            bt.textSize = 20f
            bt.isAllCaps = false
            bt.setTextColor(fg)
            val d = GradientDrawable()
            d.setColor(bg)
            d.cornerRadius = dp(32).toFloat()
            bt.background = d
            bt.setOnClickListener {
                startService(Intent(this, AlarmService::class.java).setAction(action))
                finish()
            }
            return bt
        }
        val lp1 = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(64))
        lp1.topMargin = dp(36)
        val lp2 = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(64))
        lp2.topMargin = dp(14)
        root.addView(button(lb[0], t[1], t[3], "SNOOZE"), lp1)
        root.addView(button(lb[1], t[2], t[4], "STOP"), lp2)
        setContentView(root)

        val f = IntentFilter("com.saat.app.CLOSE")
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(closer, f, Context.RECEIVER_NOT_EXPORTED)
        else registerReceiver(closer, f)
    }

    override fun onDestroy() {
        try { unregisterReceiver(closer) } catch (e: Exception) { }
        super.onDestroy()
    }
}
