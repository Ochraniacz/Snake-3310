package com.damian.snake3310

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.View

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TestView(this))
    }

    private class TestView(context: Context) : View(context) {
        private val bgPaint = Paint().apply { color = Color.parseColor("#9BBC0F") }
        private val textPaint = Paint().apply {
            color = Color.parseColor("#0F380F")
            textSize = 48f
            isAntiAlias = true
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
            canvas.drawText("SNAKE 3310 OK", 60f, 160f, textPaint)
        }
    }
}
