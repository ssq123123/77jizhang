package net.ankio.ledger.ui.theme.twentyeighth

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

internal object PawpsicleStandWidget {
    fun backdrop(context: Context, canvas: Canvas, card: RectF, prop: String) {
        val size = minOf(card.width() * .38f, card.height() * .76f)
        PawpsicleStandArt.piece(context, canvas, prop, card.right - size * .67f, card.centerY(), size, 83)
    }

    fun corner(context: Context, canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val u = minOf(dp(1f), card.height() / 56f)
        val x = card.right - radius * .8f - 18 * u
        val y = card.top + 6 * u
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.save()
        try {
            canvas.clipPath(Path().apply { addRoundRect(card, radius, radius, Path.Direction.CW) })
            // A little boulevard canopy stays in the rim, outside the amounts and tap targets.
            paint.color = 0xff77aa85.toInt()
            val palm = Path().apply {
                moveTo(x, y); quadTo(x - 6*u, y - 8*u, x - 16*u, y - u); quadTo(x - 6*u, y - 4*u, x, y)
                quadTo(x - 7*u, y, x - 11*u, y + 8*u); quadTo(x - 5*u, y + 2*u, x, y)
                quadTo(x + 5*u, y - 6*u, x + 12*u, y - 2*u); quadTo(x + 4*u, y - 3*u, x, y)
                quadTo(x + 2*u, y + 3*u, x + u, y + 11*u); lineTo(x - u, y + 11*u); close()
            }
            canvas.drawPath(palm, paint)
            PawpsicleStandArt.piece(context, canvas, "paw", x+13*u, y+2*u, 12*u, 235)
        } finally {
            canvas.restore()
        }
    }
}
