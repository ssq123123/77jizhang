package net.ankio.ledger.ui.theme.twentyninth

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader

internal object SakuraJournalWidget {
    fun backdrop(context: Context, canvas: Canvas, card: RectF, subject: String) {
        val size = minOf(card.width() * .31f, card.height() * .62f)
        SakuraJournalArt.piece(context, canvas, subject, card.right - size * .65f, card.centerY(), size, 57)
    }

    fun frame(context: Context, canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(2.2f)
        val rim = RectF(card).apply { inset(inset, inset) }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(1f)
            shader = LinearGradient(rim.left, rim.top, rim.right, rim.bottom,
                intArrayOf(0xffdaac68.toInt(), 0xffffeab2.toInt(), 0xffc88b70.toInt(), 0xffe5bd68.toInt()), null, Shader.TileMode.CLAMP)
        }
        canvas.drawRoundRect(rim, radius - inset, radius - inset, paint)
        val wing = minOf(dp(15f), card.height() * .19f)
        SakuraJournalArt.piece(context, canvas, "wing", rim.left + radius * .69f, rim.top + wing * .59f, wing)
        canvas.save()
        canvas.scale(-1f, 1f, rim.centerX(), rim.centerY())
        SakuraJournalArt.piece(context, canvas, "wing", rim.left + radius * .69f, rim.top + wing * .59f, wing)
        canvas.restore()
        paint.style = Paint.Style.FILL
        val cy = rim.bottom - dp(2.1f)
        for (j in -1..1) {
            val cx = rim.centerX() + dp(8f) * j
            val r = if (j == 0) dp(3.7f) else dp(2.1f)
            val star = Path().apply {
                moveTo(cx, cy-r); lineTo(cx+r*.32f, cy-r*.28f); lineTo(cx+r, cy)
                lineTo(cx+r*.32f, cy+r*.28f); lineTo(cx, cy+r); lineTo(cx-r*.32f, cy+r*.28f)
                lineTo(cx-r, cy); lineTo(cx-r*.32f, cy-r*.28f); close()
            }
            canvas.drawPath(star, paint)
        }
    }
}
