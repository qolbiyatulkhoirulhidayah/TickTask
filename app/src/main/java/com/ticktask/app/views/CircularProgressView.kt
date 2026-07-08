package com.ticktask.app.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class CircularProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var progress: Float = 0f
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rectF = RectF()

    init {
        backgroundPaint.style = Paint.Style.STROKE
        backgroundPaint.strokeWidth = 11f
        backgroundPaint.color = Color.parseColor("#E5E5E5")

        progressPaint.style = Paint.Style.STROKE
        progressPaint.strokeWidth = 10f
        progressPaint.color = Color.parseColor("#77ABC9")
        progressPaint.strokeCap = Paint.Cap.ROUND

        textPaint.textAlign = Paint.Align.CENTER
        textPaint.color = context.resources.getColor(android.R.color.black)
        textPaint.textSize = 20f
        textPaint.isFakeBoldText = true
    }

    fun setProgress(progress: Float) {
        this.progress = progress.coerceIn(0f, 100f)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f
        val radius = (width - paddingLeft - paddingRight - 10) / 2f

        rectF.set(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )

        // Background circle
        canvas.drawArc(rectF, -90f, 360f, false, backgroundPaint)

        // Progress circle
        val sweepAngle = (progress / 100f) * 360f
        canvas.drawArc(rectF, -90f, sweepAngle, false, progressPaint)

        // Text
        val text = "${progress.toInt()}%"
        val textY = centerY - (textPaint.descent() + textPaint.ascent()) / 2
        canvas.drawText(text, centerX, textY, textPaint)
    }
}