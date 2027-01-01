package com.nexuseye.pet

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import kotlin.math.min
import kotlin.math.sin

class PetView(context: Context, private val moveWindow: (Int, Int) -> Unit) : View(context) {
    private var theme = PetTheme.load(context)
    private var features = PetFeatures.load(context)
    private var dragging = false
    private var thinking = false
    private var menuOpen = false
    private var mood = PetMood.CURIOUS
    private var accessory = PetAccessory.NONE
    private var lastX = 0f
    private var lastY = 0f
    private var downAt = 0L
    private var lastTapAt = 0L
    private var blinkUntil = 0L
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3.5f }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 11f; color = android.graphics.Color.WHITE }

    fun toggleThinking() { thinking = !thinking; invalidate() }
    fun reloadTheme() { theme = PetTheme.load(context); invalidate() }
    fun reloadFeatures() { features = PetFeatures.load(context); invalidate() }
    fun cycleMood() { mood = PetMood.values()[(mood.ordinal + 1) % PetMood.values().size]; invalidate() }
    fun cycleAccessory() { accessory = PetAccessory.values()[(accessory.ordinal + 1) % PetAccessory.values().size]; invalidate() }
    fun toggleMenu() { menuOpen = !menuOpen; invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val s = min(width, height).toFloat()
        val cx = width / 2f
        val cy = height / 2f
        val now = SystemClock.uptimeMillis()
        val blink = features.liveReactions && now < blinkUntil
        if (features.liveReactions && now % 4700L < 35L) blinkUntil = now + 130L
        val bob = if (features.liveReactions && !dragging) sin(now / 480.0).toFloat() * s * .012f else 0f
        val y = cy + bob

        if (features.hologram) {
            stroke.color = theme.bubble
            stroke.alpha = 65
            stroke.strokeWidth = 5f
            canvas.drawCircle(cx, y, s * .43f, stroke)
            stroke.alpha = 35
            canvas.drawArc(cx - s * .43f, y - s * .43f, cx + s * .43f, y + s * .43f,
                (now / 12L % 360L).toFloat(), 100f, false, stroke)
            stroke.alpha = 255
        }
        if (dragging) {
            stroke.color = theme.bubble
            stroke.strokeWidth = 4f
            canvas.drawCircle(cx, y, s * .39f, stroke)
            if (thinking) canvas.drawArc(cx - s*.35f, y-s*.35f, cx+s*.35f, y+s*.35f,
                (now / 5L % 360L).toFloat(), 110f, false, stroke)
        }

        val head = Path().apply {
            moveTo(cx-s*.31f,y-s*.05f); lineTo(cx-s*.37f,y-s*.39f); lineTo(cx-s*.10f,y-s*.28f)
            quadTo(cx,y-s*.34f,cx+s*.10f,y-s*.28f); lineTo(cx+s*.37f,y-s*.39f)
            lineTo(cx+s*.31f,y-s*.05f); quadTo(cx+s*.36f,y+s*.34f,cx,y+s*.35f)
            quadTo(cx-s*.36f,y+s*.34f,cx-s*.31f,y-s*.05f); close()
        }
        fill.color = theme.body
        canvas.drawPath(head, fill)
        stroke.color = theme.outline
        stroke.strokeWidth = 3.5f
        canvas.drawPath(head, stroke)

        val eyeY = y - s*.02f
        fill.color = theme.eye
        val eyeH = if (blink) s*.018f else s*.085f
        canvas.drawOval(RectF(cx-s*.22f, eyeY-eyeH, cx-s*.07f, eyeY+eyeH), fill)
        canvas.drawOval(RectF(cx+s*.07f, eyeY-eyeH, cx+s*.22f, eyeY+eyeH), fill)
        fill.color = theme.accent
        if (!blink) {
            canvas.drawCircle(cx-s*.145f, eyeY, s*.027f, fill)
            canvas.drawCircle(cx+s*.145f, eyeY, s*.027f, fill)
        }
        stroke.color = theme.accent
        stroke.strokeWidth = 2.5f
        val mouth = Path().apply {
            moveTo(cx-s*.08f, y+s*.17f)
            when (mood) {
                PetMood.HAPPY -> quadTo(cx, y+s*.29f, cx+s*.08f, y+s*.17f)
                PetMood.SLEEPY -> lineTo(cx+s*.08f, y+s*.17f)
                PetMood.IRRITATED -> quadTo(cx, y+s*.10f, cx+s*.08f, y+s*.17f)
                PetMood.CURIOUS -> quadTo(cx, y+s*.27f, cx+s*.08f, y+s*.17f)
            }
        }
        canvas.drawPath(mouth, stroke)

        if (features.wardrobe) drawAccessory(canvas, cx, y, s)
        if (features.moodSystem) {
            textPaint.color = theme.accent
            textPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(when(mood) {
                PetMood.HAPPY -> "♥"; PetMood.SLEEPY -> "zZ"; PetMood.CURIOUS -> "?"; PetMood.IRRITATED -> "!"
            }, cx, y+s*.48f, textPaint)
        }
        if (features.miniHud) {
            textPaint.color = android.graphics.Color.WHITE
            textPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date()),
                cx, s*.08f, textPaint)
        }
        if (features.digitalRoom) {
            stroke.color = theme.bubble
            stroke.alpha = 90
            canvas.drawRoundRect(cx-s*.46f, y-s*.47f, cx+s*.46f, y+s*.47f, s*.12f, s*.12f, stroke)
            stroke.alpha = 255
        }
        if (menuOpen && features.radialMenu) {
            stroke.color = theme.bubble
            stroke.strokeWidth = 2f
            canvas.drawCircle(cx, y, s*.49f, stroke)
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.color = theme.eye
            canvas.drawText("MOOD", cx, y-s*.40f, textPaint)
            canvas.drawText("SKIN", cx+s*.39f, y+s*.04f, textPaint)
            canvas.drawText("THINK", cx-s*.39f, y+s*.04f, textPaint)
        }
        if (features.liveReactions) postInvalidateDelayed(45L)
    }

    private fun drawAccessory(canvas: Canvas, cx: Float, cy: Float, s: Float) {
        stroke.color = theme.accent
        stroke.strokeWidth = 3f
        when (accessory) {
            PetAccessory.GLASSES -> {
                canvas.drawCircle(cx-s*.145f, cy-s*.02f, s*.095f, stroke)
                canvas.drawCircle(cx+s*.145f, cy-s*.02f, s*.095f, stroke)
                canvas.drawLine(cx-s*.05f, cy-s*.02f, cx+s*.05f, cy-s*.02f, stroke)
            }
            PetAccessory.HEADPHONES -> {
                canvas.drawArc(cx-s*.36f, cy-s*.35f, cx+s*.36f, cy+s*.27f, 190f, 160f, false, stroke)
                canvas.drawRoundRect(cx-s*.39f, cy-s*.03f, cx-s*.30f, cy+s*.16f, 5f, 5f, stroke)
                canvas.drawRoundRect(cx+s*.30f, cy-s*.03f, cx+s*.39f, cy+s*.16f, 5f, 5f, stroke)
            }
            PetAccessory.MASK -> canvas.drawRoundRect(cx-s*.23f, cy+s*.08f, cx+s*.23f, cy+s*.23f, 7f, 7f, stroke)
            PetAccessory.COLLAR -> canvas.drawArc(cx-s*.25f, cy+s*.12f, cx+s*.25f, cy+s*.48f, 5f, 170f, false, stroke)
            PetAccessory.NONE -> Unit
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                lastX = event.rawX; lastY = event.rawY; downAt = SystemClock.uptimeMillis()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = (event.rawX-lastX).toInt()
                val dy = (event.rawY-lastY).toInt()
                if (kotlin.math.abs(dx)+kotlin.math.abs(dy)>2) dragging = true
                moveWindow(dx,dy); lastX=event.rawX; lastY=event.rawY
                invalidate(); return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                val moved = dragging
                dragging = false
                val now = SystemClock.uptimeMillis()
                if (!moved && now-lastTapAt < 330L && features.teleportation) {
                    // A double tap cycles the pet's local scene; actual window relocation is managed by the service.
                    menuOpen = !menuOpen
                } else if (!moved && features.radialMenu) {
                    menuOpen = !menuOpen
                } else if (!moved && features.moodSystem) {
                    cycleMood()
                }
                lastTapAt = now
                invalidate(); return true
            }
        }
        return true
    }
}