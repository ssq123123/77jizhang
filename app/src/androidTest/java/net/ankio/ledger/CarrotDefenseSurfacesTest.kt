package net.ankio.ledger

import android.app.UiAutomation
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.os.SystemClock
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RemoteViews
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import net.ankio.ledger.capture.RecognitionBanner
import net.ankio.ledger.capture.ScreenCaptureService
import net.ankio.ledger.core.RecordState
import net.ankio.ledger.ui.MainActivity
import net.ankio.ledger.ui.theme.AppAppearance
import net.ankio.ledger.ui.widget.BudgetAppWidgetProvider
import net.ankio.ledger.ui.widget.CompactRecordAppWidgetProvider
import net.ankio.ledger.ui.widget.QuickTapAppWidgetProvider
import net.ankio.ledger.ui.widget.WidgetSharedSupport
import net.ankio.ledger.ui.widget.WidgetSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CarrotDefenseSurfacesTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val context: Context get() = runner.targetContext

    private fun save(name: String, image: Bitmap) {
        File(context.cacheDir, "carrot44-$name.png").outputStream().use {
            assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun selectedProviderViewsAndRecognitionBanner() {
        val appearance = AppAppearance.current(context)
        assertEquals("theme-44", appearance.id)
        assertTrue(appearance.isVipTheme)
        val prefs = context.getSharedPreferences(WidgetSharedSupport.PREFS_NAME, Context.MODE_PRIVATE)
        val key = WidgetSharedSupport.KEY_WIDGET_SKIN
        val previous = prefs.getString(key, null)
        try {
            // Exercise the normal follow-theme branch without replacing an explicit choice permanently.
            if (previous != null) assertTrue(prefs.edit().remove(key).commit())
            assertEquals(WidgetSkin.CARROT_DEFENSE, WidgetSharedSupport.effectiveSkin(context))
            fun render(name: String, views: RemoteViews, imageId: Int, hitId: Int) {
                runner.runOnMainSync {
                    val root = views.apply(context, FrameLayout(context))
                    assertTrue(!root.findViewById<View>(hitId).contentDescription.isNullOrBlank())
                    save(name, (root.findViewById<ImageView>(imageId).drawable as BitmapDrawable).bitmap)
                }
            }
            render("budget", BudgetAppWidgetProvider.buildRemoteViews(context, BudgetAppWidgetProvider.readWidgetState(context)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
            render("compact", CompactRecordAppWidgetProvider.buildRemoteViews(context, CompactRecordAppWidgetProvider.readWidgetState(context)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
            render("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(context, QuickTapAppWidgetProvider.readWidgetState(context)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        } finally {
            if (previous != null) assertTrue(prefs.edit().putString(key, previous).commit())
        }
        runner.runOnMainSync {
            val banner = appearance.recognitionBanner(context, "正在识别", true)
            banner.measure(View.MeasureSpec.makeMeasureSpec(context.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            banner.layout(0, 0, banner.measuredWidth, banner.measuredHeight)
            val image = Bitmap.createBitmap(banner.width, banner.height, Bitmap.Config.ARGB_8888)
            banner.draw(Canvas(image))
            save("native-banner", image)
        }
    }

    @Test fun attachedRecognitionServiceOverAccountingActivity() {
        assertEquals("theme-44", AppAppearance.current(context).id)
        val ui = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val deadline = SystemClock.elapsedRealtime() + 5000
        while (ScreenCaptureService.current == null && SystemClock.elapsedRealtime() < deadline) SystemClock.sleep(100)
        val service = ScreenCaptureService.current
        assumeNotNull(service)
        val banner = RecognitionBanner(requireNotNull(service))
        fun capture(name: String) {
            val until = SystemClock.elapsedRealtime() + 2500
            while (!banner.attached && SystemClock.elapsedRealtime() < until) SystemClock.sleep(50)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            SystemClock.sleep(270)
            save(name, requireNotNull(ui.takeScreenshot()).copy(Bitmap.Config.ARGB_8888, false))
        }
        try {
            SystemClock.sleep(1300)
            banner.show("正在识别", loading = true)
            capture("recognition")
            val record = (context.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.direction != null && it.bill.amountCents != null
            }
            if (record != null) {
                banner.show("已记账", recordId = record.id)
                capture("posted")
            }
        } finally {
            runner.runOnMainSync { banner.close() }
        }
    }
}
