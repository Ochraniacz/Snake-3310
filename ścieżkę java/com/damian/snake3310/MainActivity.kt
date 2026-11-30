package com.damian.snake3310

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.abs
import kotlin.random.Random

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(SnakeGameView(this))
    }

    private class SnakeGameView(context: Context) : View(context) {
        private enum class Direction { UP, DOWN, LEFT, RIGHT }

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
        private val hudPaint = Paint().apply {
            color = Color.parseColor("#0F380F")
            textSize = 42f
            isFakeBoldText = true
            isAntiAlias = true
        }
        private val gameOverPaint = Paint().apply {
            color = Color.parseColor("#0F380F")
            textSize = 56f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
            isAntiAlias = true
        }
        private val subPaint = Paint().apply {
            color = Color.parseColor("#306230")
            textSize = 34f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }

        private val cols = 20
        private val rows = 20
        private val handler = Handler(Looper.getMainLooper())
        private var tickDelayMs = 160L

        private var snake = mutableListOf<Pair<Int, Int>>()
        private var dir = Direction.RIGHT
        private var nextDir = Direction.RIGHT
        private var food = Pair(14, 10)
        private var score = 0
        private var isGameOver = false

        private var touchStartX = 0f
        private var touchStartY = 0f

        private val gameLoop = object : Runnable {
            override fun run() {
                if (!isGameOver) {
                    stepGame()
                    invalidate()
                    handler.postDelayed(this, tickDelayMs)
                }
            }
        }

        init {
            resetGame()
        }

        private fun resetGame() {
            handler.removeCallbacks(gameLoop)
            snake = mutableListOf(Pair(10, 10), Pair(9, 10), Pair(8, 10))
            dir = Direction.RIGHT
            nextDir = Direction.RIGHT
            score = 0
            tickDelayMs = 160L
            isGameOver = false
            spawnFood()
            invalidate()
            handler.postDelayed(gameLoop, tickDelayMs)
        }

        private fun spawnFood() {
            val freeCells = mutableListOf<Pair<Int, Int>>()
            for (x in 0 until cols) {
                for (y in 0 until rows) {
                    val cell = Pair(x, y)
                    if (cell !in snake) freeCells.add(cell)
                }
            }
            if (freeCells.isNotEmpty()) {
                food = freeCells[Random.nextInt(freeCells.size)]
            }
        }

        private fun stepGame() {
            dir = nextDir
            val head = snake.first()
            val newHead = when (dir) {
                Direction.UP -> Pair(head.first, head.second - 1)
                Direction.DOWN -> Pair(head.first, head.second + 1)
                Direction.LEFT -> Pair(head.first - 1, head.second)
                Direction.RIGHT -> Pair(head.first + 1, head.second)
            }

            val hitWall = newHead.first !in 0 until cols || newHead.second !in 0 until rows
            val willEat = newHead == food
            val bodyToCheck = if (willEat) snake else snake.dropLast(1)
            val hitSelf = newHead in bodyToCheck

            if (hitWall || hitSelf) {
                isGameOver = true
                invalidate()
                return
            }

            snake.add(0, newHead)
            if (willEat) {
                score += 10
                if (tickDelayMs > 75L) tickDelayMs -= 4L
                spawnFood()
            } else {
                snake.removeAt(snake.lastIndex)
            }
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    touchStartX = event.x
                    touchStartY = event.y
                    if (isGameOver) {
                        resetGame()
                    }
                    return true
                }
                MotionEvent.ACTION_UP -> {
                    if (isGameOver) return true
                    val dx = event.x - touchStartX
                    val dy = event.y - touchStartY
                    if (abs(dx) > 40f || abs(dy) > 40f) {
                        if (abs(dx) > abs(dy)) {
                            if (dx > 0 && dir != Direction.LEFT) nextDir = Direction.RIGHT
                            else if (dx < 0 && dir != Direction.RIGHT) nextDir = Direction.LEFT
                        } else {
                            if (dy > 0 && dir != Direction.UP) nextDir = Direction.DOWN
                            else if (dy < 0 && dir != Direction.DOWN) nextDir = Direction.UP
                        }
                    }
                    return true
                }
            }
            return super.onTouchEvent(event)
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

            val topHudHeight = 90f
            canvas.drawText("SCORE: $score", 28f, 60f, hudPaint)

            val availHeight = maxOf(100f, height - topHudHeight - 24f)
            val cellSize = minOf(width / cols.toFloat(), availHeight / rows.toFloat())
            val offsetX = (width - cellSize * cols) / 2f
            val offsetY = topHudHeight + (availHeight - cellSize * rows) / 2f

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

            if (isGameOver) {
                val midX = width / 2f
                val midY = height / 2f
                canvas.drawRect(0f, midY - 110f, width.toFloat(), midY + 110f, bgPaint)
                canvas.drawText("GAME OVER", midX, midY - 15f, gameOverPaint)
                canvas.drawText("Wynik: $score — dotknij, aby zagrać", midX, midY + 45f, subPaint)
            }
        }

        override fun onDetachedFromWindow() {
            super.onDetachedFromWindow()
            handler.removeCallbacks(gameLoop)
        }
    }
}
