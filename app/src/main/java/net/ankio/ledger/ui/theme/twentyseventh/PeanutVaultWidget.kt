package net.ankio.ledger.ui.theme.twentyseventh

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

internal object PeanutVaultWidget {
    fun watermark(context: Context, canvas: Canvas, card: RectF, prop: String) {
        val size = minOf(card.height() * .72f, card.width() * .32f)
        PeanutVaultArt.piece(context, canvas, prop, card.right - size * .64f, card.centerY(), size, 53)
    }

    fun frame(context: Context, canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        val rim = RectF(card).apply { inset(dp(1.2f), dp(1.2f)) }
        paint.color = 0xff384b42.toInt(); paint.strokeWidth = dp(1.3f)
        canvas.drawRoundRect(rim, radius, radius, paint)
        rim.inset(dp(2f), dp(2f))
        paint.color = 0xffb99943.toInt(); paint.strokeWidth = dp(.8f)
        canvas.drawRoundRect(rim, radius - dp(2f), radius - dp(2f), paint)
        val edge = rim.left + radius * .65f
        val y = rim.bottom - dp(2.1f)
        paint.style = Paint.Style.FILL
        for (i in 0..4) {
            val x = edge + i * dp(2.7f)
            canvas.save()
            canvas.rotate(-32f, x, y)
            canvas.drawOval(x - dp(1.9f), y - dp(.7f), x + dp(1.9f), y + dp(.7f), paint)
            canvas.restore()
        }
        PeanutVaultArt.piece(context, canvas, "star", rim.right - radius * .64f, rim.top + dp(5.1f), dp(10f))
    }
}
