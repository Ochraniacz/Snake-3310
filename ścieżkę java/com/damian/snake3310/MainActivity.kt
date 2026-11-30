package com.damian.snake3310

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(SnakeCanvasView(this))
    }

    private class SnakeCanvasView(context: Context) : View(context) {
        private val bgPaint = Paint().apply {
            color = Color.parseColor("#9BBC0F")
        }
        private val gridPaint = Paint().apply {
            color = Color.parseColor("#8BAC0F")
            strokeWidth = 2f
        }
        private val snakePaint = Paint().apply {
            color = Color.parseColor("#0F380F")
        }
        private val foodPaint = Paint().apply {
            color = Color.parseColor("#306230")
        }

        private val cols = 20
        private val rows = 20
        private val snake = listOf(Pair(10, 10), Pair(9, 10), Pair(8, 10))
        private val food = Pair(14, 10)

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

            val cellSize = minOf(width / cols.toFloat(), height / rows.toFloat())
            val offsetX = (width - cellSize * cols) / 2f
            val offsetY = (height - cellSize * rows) / 2f

            for (c in 0..cols) {
                val x = offsetX + c * cellSize
                canvas.drawLine(x, offsetY, x, offsetY + rows * cellSize, gridPaint)
            }
            for (r in 0..rows) {
                val y = offsetY + r * cellSize
                canvas.drawLine(offsetX, y, offsetX + cols * cellSize, y, gridPaint)
            }

            canvas.drawRect(
                offsetX + food.first * cellSize + 2f,
                offsetY + food.second * cellSize + 2f,
                offsetX + (food.first + 1) * cellSize - 2f,
                offsetY + (food.second + 1) * cellSize - 2f,
                foodPaint
            )

            for ((cx, cy) in snake) {
                canvas.drawRect(
                    offsetX + cx * cellSize + 2f,
                    offsetY + cy * cellSize + 2f,
                    offsetX + (cx + 1) * cellSize - 2f,
                    offsetY + (cy + 1) * cellSize - 2f,
                    snakePaint
                )
            }
        }
    }
}
