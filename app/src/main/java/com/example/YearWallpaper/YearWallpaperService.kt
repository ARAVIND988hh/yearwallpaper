package com.example.yearwallpaper

import android.graphics.*
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import java.time.LocalDate

class YearWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = YearEngine()

    inner class YearEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var shown = false
        private val tick = object : Runnable {
            override fun run() {
                draw()
                if (shown) handler.postDelayed(this, 60_000)
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            shown = visible
            handler.removeCallbacks(tick)
            if (visible) handler.post(tick)
        }

        override fun onSurfaceChanged(h: SurfaceHolder, f: Int, w: Int, ht: Int) = draw()

        override fun onSurfaceDestroyed(h: SurfaceHolder) {
            shown = false
            handler.removeCallbacks(tick)
        }

        private fun draw() {
            val c = surfaceHolder.lockCanvas() ?: return
            try {
                val today = LocalDate.now()
                val total = today.lengthOfYear()
                val day = today.dayOfYear
                c.drawColor(Color.BLACK)

                val cols = 15
                val rows = (total + cols - 1) / cols
                val cell = minOf(c.width * 0.85f / cols, c.height * 0.65f / rows)
                val left = (c.width - cell * cols) / 2
                val top = (c.height - cell * rows) / 2

                for (i in 0 until total) {
                    paint.color = when {
                        i < day - 1 -> Color.WHITE
                        i == day - 1 -> Color.rgb(255, 90, 40)
                        else -> Color.rgb(60, 60, 60)
                    }
                    c.drawCircle(
                        left + (i % cols + 0.5f) * cell,
                        top + (i / cols + 0.5f) * cell,
                        cell * 0.3f, paint
                    )
                }

                paint.color = Color.WHITE
                paint.textAlign = Paint.Align.CENTER
                paint.textSize = c.width * 0.045f
                c.drawText("${today.year}  •  Day $day / $total",
                    c.width / 2f, top + cell * rows + paint.textSize * 2, paint)
            } finally {
                surfaceHolder.unlockCanvasAndPost(c)
            }
        }
    }
}
