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
        val gaze = if (features.liveReactions) sin(now / 1700.0).toFloat() * s * .012f else 0f
        val earFlick = if (features.liveReactions && now % 8300L < 220L) sin(now / 45.0).toFloat() * s * .018f else 0f

        // Tail and paws are drawn behind the face so the silhouette reads as a small cat.
        drawTail(canvas, cx, y, s, now)
        drawPaws(canvas, cx, y, s)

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
        // Inner ear panels and soft cheek plates add depth without bitmap assets.
        val earPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = theme.accent; alpha = 105 }
        val leftEar = Path().apply { moveTo(cx-s*.325f, y-s*.31f); lineTo(cx-s*.19f, y-s*.235f); lineTo(cx-s*.285f, y-s*.13f); close() }
        val rightEar = Path().apply { moveTo(cx+s*.325f, y-s*.31f); lineTo(cx+s*.19f, y-s*.235f); lineTo(cx+s*.285f, y-s*.13f); close() }
        canvas.save()
        canvas.rotate(-earFlick, cx-s*.27f, y-s*.25f)
        canvas.drawPath(leftEar, earPaint)
        canvas.restore()
        canvas.save()
        canvas.rotate(earFlick, cx+s*.27f, y-s*.25f)
        canvas.drawPath(rightEar, earPaint)
        canvas.restore()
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
            canvas.drawCircle(cx-s*.145f + gaze, eyeY, s*.027f, fill)
            canvas.drawCircle(cx+s*.145f + gaze, eyeY, s*.027f, fill)
            fill.color = android.graphics.Color.WHITE
            canvas.drawCircle(cx-s*.17f + gaze, eyeY-s*.027f, s*.012f, fill)
            canvas.drawCircle(cx+s*.12f + gaze, eyeY-s*.027f, s*.012f, fill)
        }
        // Layered muzzle: soft cheek pads, philtrum, expressive mouth and curved whiskers.
        fill.color = theme.accent
        fill.alpha = 34
        canvas.drawOval(RectF(cx-s*.19f, y+s*.105f, cx-s*.015f, y+s*.235f), fill)
        canvas.drawOval(RectF(cx+s*.015f, y+s*.105f, cx+s*.19f, y+s*.235f), fill)
        fill.alpha = 255

        val nose = Path().apply {
            moveTo(cx-s*.035f, y+s*.105f)
            quadTo(cx, y+s*.145f, cx+s*.035f, y+s*.105f)
            quadTo(cx, y+s*.16f, cx-s*.035f, y+s*.105f)
        }
        fill.color = theme.accent
        canvas.drawPath(nose, fill)
        stroke.color = theme.outline
        stroke.alpha = 210
        stroke.strokeWidth = maxOf(1.2f, s*.008f)
        canvas.drawLine(cx, y+s*.15f, cx, y+s*.195f, stroke)

        val mouth = Path().apply {
            moveTo(cx, y+s*.195f)
            when (mood) {
                PetMood.HAPPY -> {
                    quadTo(cx-s*.045f, y+s*.27f, cx-s*.085f, y+s*.225f)
                    moveTo(cx, y+s*.195f); quadTo(cx+s*.045f, y+s*.27f, cx+s*.085f, y+s*.225f)
                }
                PetMood.SLEEPY -> {
                    moveTo(cx-s*.06f, y+s*.225f); quadTo(cx, y+s*.24f, cx+s*.06f, y+s*.225f)
                }
                PetMood.IRRITATED -> {
                    moveTo(cx-s*.07f, y+s*.235f); lineTo(cx+s*.07f, y+s*.235f)
                }
                PetMood.CURIOUS -> {
                    moveTo(cx-s*.045f, y+s*.225f); quadTo(cx, y+s*.29f, cx+s*.045f, y+s*.225f)
                }
            }
        }
        stroke.color = theme.accent
        stroke.strokeWidth = maxOf(1.8f, s*.012f)
        stroke.strokeCap = Paint.Cap.ROUND
        canvas.drawPath(mouth, stroke)
        if (mood == PetMood.HAPPY || mood == PetMood.CURIOUS) {
            fill.color = android.graphics.Color.rgb(75, 20, 45)
            canvas.drawOval(RectF(cx-s*.027f, y+s*.235f, cx+s*.027f, y+s*.275f), fill)
            fill.color = android.graphics.Color.rgb(255, 115, 155)
            canvas.drawOval(RectF(cx-s*.018f, y+s*.258f, cx+s*.018f, y+s*.275f), fill)
        }
        stroke.color = theme.outline
        stroke.alpha = 190
        stroke.strokeWidth = maxOf(1f, s*.0055f)
        for (side in listOf(-1f, 1f)) {
            for (i in 0..2) {
                val sy = y+s*(.145f+i*.035f)
                val whisker = Path().apply {
                    moveTo(cx+side*s*.16f, sy)
                    quadTo(cx+side*s*.255f, sy-s*.035f+i*s*.018f, cx+side*s*(.37f+i*.012f), sy-s*.055f+i*s*.052f)
                }
                canvas.drawPath(whisker, stroke)
            }
        }
        stroke.alpha = 255
        stroke.strokeCap = Paint.Cap.BUTT

        // Fine fur strokes along cheeks and chest.
        stroke.color = theme.outline
        stroke.alpha = 150
        stroke.strokeWidth = maxOf(1f, s*.006f)
        for (side in listOf(-1f, 1f)) {
            for (i in 0..4) {
                val xx = cx + side*s*(.255f + i*.008f)
                val yy = y + s*(.20f + i*.024f)
                canvas.drawLine(xx, yy, xx + side*s*.028f, yy+s*.015f, stroke)
            }
        }
        stroke.alpha = 255
        // Cheek glow dots.
        fill.color = theme.accent
        fill.alpha = 85
        canvas.drawOval(RectF(cx-s*.29f, y+s*.105f, cx-s*.23f, y+s*.15f), fill)
        canvas.drawOval(RectF(cx+s*.23f, y+s*.105f, cx+s*.29f, y+s*.15f), fill)
        fill.alpha = 255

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

    private fun drawTail(canvas: Canvas, cx: Float, cy: Float, s: Float, now: Long) {
        val swing = if (features.liveReactions && !dragging) sin(now / 620.0).toFloat() * s * .035f else 0f
        val tail = Path().apply {
            moveTo(cx+s*.25f, cy+s*.24f)
            cubicTo(cx+s*.43f, cy+s*.12f+swing, cx+s*.48f, cy+s*.43f-swing, cx+s*.34f, cy+s*.39f)
        }
        stroke.color = theme.outline
        stroke.strokeWidth = s*.075f
        stroke.strokeCap = Paint.Cap.ROUND
        canvas.drawPath(tail, stroke)
        stroke.color = theme.accent
        stroke.strokeWidth = s*.025f
        canvas.drawPath(tail, stroke)
        stroke.strokeCap = Paint.Cap.BUTT
    }

    private fun drawPaws(canvas: Canvas, cx: Float, cy: Float, s: Float) {
        fill.color = theme.body
        val pawY = cy+s*.285f
        canvas.drawRoundRect(cx-s*.25f, pawY, cx-s*.04f, pawY+s*.12f, s*.06f, s*.06f, fill)
        canvas.drawRoundRect(cx+s*.04f, pawY, cx+s*.25f, pawY+s*.12f, s*.06f, s*.06f, fill)
        stroke.color = theme.outline
        stroke.strokeWidth = 2f
        canvas.drawRoundRect(cx-s*.25f, pawY, cx-s*.04f, pawY+s*.12f, s*.06f, s*.06f, stroke)
        canvas.drawRoundRect(cx+s*.04f, pawY, cx+s*.25f, pawY+s*.12f, s*.06f, s*.06f, stroke)
        stroke.color = theme.accent
        stroke.strokeWidth = 1.2f
        for (i in 0..2) {
            val offset = (i-1)*s*.035f
            canvas.drawLine(cx-s*.19f+offset, pawY+s*.075f, cx-s*.19f+offset, pawY+s*.105f, stroke)
            canvas.drawLine(cx+s*.19f+offset, pawY+s*.075f, cx+s*.19f+offset, pawY+s*.105f, stroke)
        }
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