package net.ankio.ledger.ui.theme.twentysixth

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

internal object CheeseVaultWidget {
    // Keep the dairy stamp on the rim, away from balances, dates and touch targets.
    fun rim(context: Context, canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val y = card.top + dp(2.4f)
        val x = card.right - radius - dp(5f)
        for ((offset, size) in listOf(0f to 2.2f, 7f to 1.3f, 13f to 2.4f, 21f to 1.55f, 27f to 1f)) {
            paint.color = 0xffd9a03b.toInt()
            canvas.drawOval(x-dp(offset+size), y, x-dp(offset-size), y+dp(size*1.45f), paint)
            paint.color = 0xffffde78.toInt()
            canvas.drawOval(x-dp(offset+size*.8f), y+dp(.65f), x-dp(offset-size*.8f), y+dp(size*1.5f), paint)
        }
        val stamp = minOf(dp(18f), card.width()*.105f, card.height()*.16f)
        CheeseVaultArt.draw(context, canvas, "vault-mark", card.left + radius*.70f + stamp*.29f,
            card.bottom - stamp*.61f - dp(1f), stamp)
    }

    fun backdrop(context: Context, canvas: Canvas, card: RectF, prop: String) {
        val width = minOf(card.width()*.29f, card.height()*.54f)
        CheeseVaultArt.draw(context, canvas, prop, card.right-width*.62f, card.centerY(), width, 64)
    }
}
