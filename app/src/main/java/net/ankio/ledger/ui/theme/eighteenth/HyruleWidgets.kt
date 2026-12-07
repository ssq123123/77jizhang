package net.ankio.ledger.ui.theme.eighteenth

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import java.io.ByteArrayOutputStream
import net.ankio.ledger.ui.widget.BudgetAppWidgetProvider
import net.ankio.ledger.ui.widget.CompactRecordAppWidgetProvider
import net.ankio.ledger.ui.widget.QuickTapAppWidgetProvider
import net.ankio.ledger.ui.widget.ThemeTwoWidgetRenderer
import net.ankio.ledger.ui.widget.WidgetSkin
import org.json.JSONObject

internal object HyruleWidgets {
    // The studio uses the same privacy-masked state and canvases as the launcher.
    fun previews(context: Context): JSONObject {
        val skin = WidgetSkin.HYRULE_RUPEES
        val draw = ThemeTwoWidgetRenderer
        return JSONObject()
            .put("budget", url(draw.renderBudget4x2(context, BudgetAppWidgetProvider.readWidgetState(context), skinOverride = skin)))
            .put("compact", url(draw.renderCompact2x2(context, CompactRecordAppWidgetProvider.readWidgetState(context), skinOverride = skin)))
            .put("quicktap", url(draw.renderQuickTap4x1(context, QuickTapAppWidgetProvider.readWidgetState(context), skinOverride = skin)))
    }

    private fun url(bitmap: Bitmap): String = try {
        ByteArrayOutputStream().use { bytes ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, bytes))
            "data:image/png;base64," + Base64.encodeToString(bytes.toByteArray(), Base64.NO_WRAP)
        }
    } finally { bitmap.recycle() }
}
