package com.saat.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews

class ClockWidget : AppWidgetProvider() {
    override fun onUpdate(c: Context, m: AppWidgetManager, ids: IntArray) {
        for (id in ids) draw(c, m, id)
        tick(c)
    }

    override fun onAppWidgetOptionsChanged(c: Context, m: AppWidgetManager, id: Int, o: Bundle) {
        draw(c, m, id)
    }

    override fun onEnabled(c: Context) {
        tick(c)
    }

    override fun onReceive(c: Context, i: Intent) {
        super.onReceive(c, i)
        if (i.action == TICK) {
            refresh(c)
            tick(c)
        }
    }

    companion object {
        const val TICK = "com.saat.app.TICK"

        fun draw(c: Context, m: AppWidgetManager, id: Int) {
            val o = m.getAppWidgetOptions(id)
            val w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 110)
            val hh = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110)
            val px = (minOf(w, hh) * c.resources.displayMetrics.density).toInt().coerceIn(200, 560)
            val rv = RemoteViews(c.packageName, R.layout.widget_clock)
            rv.setImageViewBitmap(R.id.img, ClockDraw.bitmap(c, px))
            rv.setOnClickPendingIntent(
                R.id.img,
                PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
            )
            m.updateAppWidget(id, rv)
        }

        fun refresh(c: Context) {
            val m = AppWidgetManager.getInstance(c)
            for (id in m.getAppWidgetIds(ComponentName(c, ClockWidget::class.java))) draw(c, m, id)
        }

        fun tick(c: Context) {
            val ids = AppWidgetManager.getInstance(c).getAppWidgetIds(ComponentName(c, ClockWidget::class.java))
            if (ids.isEmpty()) return
            val next = (System.currentTimeMillis() / 60000 + 1) * 60000
            val pi = PendingIntent.getBroadcast(
                c, 9, Intent(c, ClockWidget::class.java).setAction(TICK),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            (c.getSystemService(Context.ALARM_SERVICE) as AlarmManager).set(AlarmManager.RTC, next, pi)
        }
    }
}
