package net.ankio.ledger.ui.theme.twentyfifth

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader

internal object ToyStoryWidget {
    fun room(context: Context, canvas: Canvas, card: RectF, figure: String) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.shader = LinearGradient(0f, 0f, card.width(), card.height(), 0xfffffdf8.toInt(), 0xfffff1d8.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(card, paint)
        val band = card.height() * .075f
        paint.shader = LinearGradient(0f, 0f, card.width(), 0f, 0xff56a8e8.toInt(), 0xff9ed9f2.toInt(), Shader.TileMode.CLAMP)
        canvas.drawRect(card.left, card.top, card.right, card.top + band, paint)
        canvas.save()
        canvas.clipRect(card.left, card.top, card.right, card.top + band)
        for (x in listOf(.18f, .55f, .86f)) {
            ToyStoryArt.draw(context, canvas, "cloud", card.left + x * card.width(), card.top + band * .66f, band * 2.7f)
        }
        canvas.restore()
        val w = minOf(card.width() * .31f, card.height() * .49f)
        ToyStoryArt.draw(context, canvas, figure, card.right - w * .59f, card.centerY() - band * .3f, w, 78)
    }

    fun hem(context: Context, canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val y = card.bottom - dp(3.5f)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xffbd9b75.toInt()
            strokeWidth = dp(.8f)
            pathEffect = DashPathEffect(floatArrayOf(dp(2.8f), dp(2.6f)), 0f)
        }
        canvas.drawLine(card.left + radius, y, card.right - radius, y, paint)
        ToyStoryArt.draw(context, canvas, "ball", card.right - radius * .8f, y - dp(1f), dp(8.5f))
    }
}
