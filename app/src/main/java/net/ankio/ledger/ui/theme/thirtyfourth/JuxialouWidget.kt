package net.ankio.ledger.ui.theme.thirtyfourth

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

internal object JuxialouWidget {
    fun porcelain(context: Context, canvas: Canvas, card: RectF, objectName: String) {
        val size = minOf(card.width() * .28f, card.height() * .58f)
        JuxialouArt.piece(context, canvas, objectName, card.right - size * .69f, card.centerY(), size, 58)
    }

    fun rim(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xffbb965e.toInt()
            strokeWidth = dp(.8f)
            strokeCap = Paint.Cap.ROUND
        }
        val inset = dp(2.7f)
        val rim = RectF(card).apply { inset(inset, inset) }
        canvas.drawRoundRect(rim, radius - inset, radius - inset, line)
        canvas.save()
        canvas.translate(card.right - radius - dp(23f), card.bottom - dp(9f))
        canvas.scale(dp(1f), dp(1f))
        line.color = 0xff496f96.toInt()
        line.strokeWidth = 1.15f
        val cloud = Path().apply {
            moveTo(0f, 0f)
            cubicTo(6f, 0f, 7f, -6f, 13f, -6f)
            cubicTo(22f, -6f, 21f, -12f, 16f, -11f)
            cubicTo(13f, -11f, 13f, -8f, 16f, -8f)
            moveTo(6f, 1f)
            cubicTo(11f, 0f, 12f, -3f, 18f, -4f)
            cubicTo(24f, -5f, 25f, -8f, 25f, -10f)
        }
        canvas.drawPath(cloud, line)
        canvas.restore()
    }
}
