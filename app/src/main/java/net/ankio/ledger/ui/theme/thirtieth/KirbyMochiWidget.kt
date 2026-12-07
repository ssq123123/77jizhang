package net.ankio.ledger.ui.theme.thirtieth

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF

internal object KirbyMochiWidget {
    fun paper(context: Context, canvas: Canvas, card: RectF, art: String) {
        val size = minOf(card.width() * .31f, card.height() * .58f)
        KirbyMochiArt.piece(context, canvas, art, card.right - size * .73f, card.centerY(), size, 60)
    }

    fun finish(context: Context, canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(3.5f)
        val rim = RectF(card).apply { inset(inset, inset) }
        val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xffd3adbc.toInt()
            style = Paint.Style.STROKE
            strokeWidth = dp(.9f)
            strokeCap = Paint.Cap.ROUND
            pathEffect = DashPathEffect(floatArrayOf(dp(2.3f), dp(2.6f)), 0f)
        }
        canvas.drawRoundRect(rim, radius - inset, radius - inset, pen)
        pen.pathEffect = null
        pen.strokeWidth = dp(1.8f)
        val cx = card.right - radius - dp(12f)
        val cy = card.top + dp(10f)
        val bands = intArrayOf(0xffed9db9.toInt(), 0xffffdf93.toInt(), 0xffb5dfdc.toInt(), 0xffb8d7f6.toInt())
        for ((i, color) in bands.withIndex()) {
            val r = dp(7.4f - i * 1.6f)
            pen.color = color
            canvas.drawArc(cx - r, cy - r, cx + r, cy + r, 204f, 129f, false, pen)
        }
        KirbyMochiArt.piece(context, canvas, "star", cx + dp(7.8f), cy - dp(3.8f), dp(7.3f))
    }
}
