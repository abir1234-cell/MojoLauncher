package com.abir.launcher.fps

import android.content.Context
import android.graphics.Color
import android.view.Choreographer
import android.widget.TextView

class FpsCounter(context: Context) : TextView(context),
    Choreographer.FrameCallback {

    private var frames = 0
    private var lastTime = 0L
    private var running = false

    init {
        textSize = 14f
        setPadding(16, 8, 16, 8)
        setBackgroundColor(Color.argb(120, 0, 0, 0))
        text = "FPS: --"
        setTextColor(Color.WHITE)
    }

    fun start() {
        if (running) return
        running = true
        frames = 0
        lastTime = System.nanoTime()
        Choreographer.getInstance().postFrameCallback(this)
    }

    fun stop() {
        running = false
        Choreographer.getInstance().removeFrameCallback(this)
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!running) return
        frames++

        val elapsed = frameTimeNanos - lastTime
        if (elapsed >= 500_000_000L) {
            val fps = (frames * 1_000_000_000L / elapsed).toInt()
            text = "FPS: $fps"
            setTextColor(
                when {
                    fps >= 50 -> Color.GREEN
                    fps >= 30 -> Color.YELLOW
                    else -> Color.RED
                }
            )
            frames = 0
            lastTime = frameTimeNanos
        }

        Choreographer.getInstance().postFrameCallback(this)
    }
    }
