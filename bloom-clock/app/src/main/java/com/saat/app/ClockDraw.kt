package com.saat.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import java.util.Calendar

object ClockDraw {
    private fun shape(n: Int, a: Float, b: Float, rot: Float): Path {
        val p = Path()
        for (i in 0..120) {
            val th = i / 120.0 * 6.2832
            val r = a + b * Math.cos(n * (th - rot))
            val x = (100.0 + r * Math.sin(th)).toFloat()
            val y = (100.0 - r * Math.cos(th)).toFloat()
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close()
        return p
    }

    fun bitmap(c: Context, size: Int): Bitmap {
        val sp = Alarms.prefs(c)
        val style = sp.getString("style", "clover") ?: "clover"
        // face, hour, minute, second/pin, ink
        val col = when (sp.getString("th", "blue")) {
            "black" -> intArrayOf(0xFF27272E.toInt(), 0xFFE4E4EC.toInt(), 0xFFF2F2F5.toInt(), 0xFFF2F2F7.toInt(), 0xFF0B0B0F.toInt())
            "red" -> intArrayOf(0xFF4A1817.toInt(), 0xFFE2514F.toInt(), 0xFFFFE9E6.toInt(), 0xFFF4A3A0.toInt(), 0xFF2A0505.toInt())
            else -> intArrayOf(0xFF1B2A85.toInt(), 0xFF6F9DFF.toInt(), 0xFFEAEDFF.toInt(), 0xFFFF9BEF.toInt(), 0xFF06104A.toInt())
        }
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val cv = Canvas(bmp)
        cv.scale(size / 200f, size / 200f)
        val pt = Paint(Paint.ANTI_ALIAS_FLAG)
        pt.color = col[0]
        when (style) {
            "clover" -> cv.drawPath(shape(4, 81f, 11f, 0.7854f), pt)
            "scallop" -> cv.drawPath(shape(10, 86f, 6f, 0f), pt)
            else -> cv.drawCircle(100f, 100f, 92f, pt)
        }
        pt.textAlign = Paint.Align.CENTER
        pt.typeface = Typeface.DEFAULT_BOLD
        if (style == "numeral") {
            pt.color = col[1]
            pt.textSize = 38f
            cv.drawText("12", 100f, 50f, pt)
            cv.drawText("3", 164f, 113f, pt)
            cv.drawText("6", 100f, 175f, pt)
            cv.drawText("9", 36f, 113f, pt)
        }
        if (style == "day") {
            pt.color = col[1]
            cv.drawRoundRect(124f, 64f, 166f, 90f, 13f, 13f, pt)
            pt.color = col[4]
            pt.textSize = 16f
            cv.drawText(Calendar.getInstance().get(Calendar.DAY_OF_MONTH).toString(), 145f, 83f, pt)
        }
        val now = Calendar.getInstance()
        val m = now.get(Calendar.MINUTE)
        val h = now.get(Calendar.HOUR) + m / 60f
        pt.style = Paint.Style.STROKE
        pt.strokeCap = Paint.Cap.ROUND
        pt.color = col[1]
        pt.strokeWidth = 13f
        cv.save(); cv.rotate(h * 30f, 100f, 100f); cv.drawLine(100f, 100f, 100f, 60f, pt); cv.restore()
        pt.color = col[2]
        pt.strokeWidth = 7f
        cv.save(); cv.rotate(m * 6f, 100f, 100f); cv.drawLine(100f, 100f, 100f, 28f, pt); cv.restore()
        pt.style = Paint.Style.FILL
        pt.color = col[3]
        cv.drawCircle(100f, 100f, 6f, pt)
        return bmp
    }
}
