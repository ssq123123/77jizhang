package net.ankio.ledger

import android.app.UiAutomation
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.os.SystemClock
import android.provider.Settings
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
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArendelleSurfaceTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val app: Context get() = runner.targetContext

    private fun save(name: String, bitmap: Bitmap) {
        File(app.cacheDir, "fjord48-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun existingWidgetProviders() {
        assertEquals("theme-48", AppAppearance.current(app).id)
        assertEquals(WidgetSkin.ARENDELLE_CRYSTAL, WidgetSharedSupport.effectiveSkin(app))
        fun capture(name: String, views: RemoteViews, image: Int, target: Int) = runner.runOnMainSync {
            val view = views.apply(app, FrameLayout(app))
            assertTrue(!view.findViewById<View>(target).contentDescription.isNullOrBlank())
            save(name, (view.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
        }
        capture("budget", BudgetAppWidgetProvider.buildRemoteViews(app, BudgetAppWidgetProvider.readWidgetState(app)),
            R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        capture("compact", CompactRecordAppWidgetProvider.buildRemoteViews(app, CompactRecordAppWidgetProvider.readWidgetState(app)),
            R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        capture("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(app, QuickTapAppWidgetProvider.readWidgetState(app)),
            R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
    }

    @Test fun nativeRecognitionFeedback() {
        assertEquals("theme-48", AppAppearance.current(app).id)
        runner.runOnMainSync {
            for ((name, loading) in listOf("banner-loading" to true, "banner-posted" to false)) {
                val view = AppAppearance.current(app).recognitionBanner(app, if (loading) "正在识别" else "已记账", loading)
                view.measure(View.MeasureSpec.makeMeasureSpec(app.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST),
                    View.MeasureSpec.UNSPECIFIED)
                view.layout(0, 0, view.measuredWidth, view.measuredHeight)
                val image = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
                view.draw(Canvas(image))
                save(name, image)
            }
        }
        val ui = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        app.startActivity(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        runner.waitForIdleSync()
        val deadline = SystemClock.elapsedRealtime() + 6500
        while (ScreenCaptureService.current == null && SystemClock.elapsedRealtime() < deadline) SystemClock.sleep(120)
        // Never grant overlay or accessibility permissions in a device appearance check.
        val context = ScreenCaptureService.current ?: app
        assumeTrue("Recognition or overlay permission is required", ScreenCaptureService.current != null || Settings.canDrawOverlays(app))
        val banner = RecognitionBanner(context)
        fun capture(name: String) {
            val until = SystemClock.elapsedRealtime() + 3200
            while (!banner.attached && SystemClock.elapsedRealtime() < until) SystemClock.sleep(60)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            SystemClock.sleep(350)
            save(name, requireNotNull(ui.takeScreenshot()))
            runner.runOnMainSync { banner.close() }
        }
        try {
            banner.show("正在识别", loading = true)
            capture("recognizing")
            val record = (app.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.amountCents != null && it.bill.direction != null
            }
            assumeTrue("No posted record for the expanded capsule", record != null)
            banner.show("已记账", recordId = requireNotNull(record).id)
            capture("posted")
        } finally {
            runner.runOnMainSync { banner.close() }
        }
    }
}
