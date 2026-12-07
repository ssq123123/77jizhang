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
class ChuntianSurfacesTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val app: Context get() = runner.targetContext

    private fun save(name: String, bitmap: Bitmap) {
        File(app.cacheDir, "chuntian47-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun realWidgetsAndLoadingBanner() {
        val appearance = AppAppearance.current(app)
        assertEquals("theme-47", appearance.id)
        assertEquals(WidgetSkin.CHUNTIAN_CAFE, WidgetSharedSupport.effectiveSkin(app))
        fun widget(name: String, views: RemoteViews, image: Int, button: Int) {
            runner.runOnMainSync {
                val root = views.apply(app, FrameLayout(app))
                assertTrue(!root.findViewById<View>(button).contentDescription.isNullOrEmpty())
                save(name, (root.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
            }
        }
        widget("budget", BudgetAppWidgetProvider.buildRemoteViews(app, BudgetAppWidgetProvider.readWidgetState(app)),
            R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        widget("compact", CompactRecordAppWidgetProvider.buildRemoteViews(app, CompactRecordAppWidgetProvider.readWidgetState(app)),
            R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        widget("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(app, QuickTapAppWidgetProvider.readWidgetState(app)),
            R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        runner.runOnMainSync {
            val banner = appearance.recognitionBanner(app, "正在识别", true)
            banner.measure(View.MeasureSpec.makeMeasureSpec(app.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            banner.layout(0, 0, banner.measuredWidth, banner.measuredHeight)
            val bitmap = Bitmap.createBitmap(banner.width, banner.height, Bitmap.Config.ARGB_8888)
            banner.draw(Canvas(bitmap))
            save("native-banner", bitmap)
        }
    }

    @Test fun systemOverlayForAnExistingReceipt() {
        assertEquals("theme-47", AppAppearance.current(app).id)
        val ui = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        val activity = runner.startActivitySync(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val deadline = SystemClock.elapsedRealtime() + 6500
        while (SystemClock.elapsedRealtime() < deadline && (!activity.hasWindowFocus() || ScreenCaptureService.current == null)) {
            SystemClock.sleep(120)
        }
        // Do not change the user's accessibility, capsule, or account settings for this test.
        val service = ScreenCaptureService.current
        assumeNotNull(service)
        val banner = RecognitionBanner(requireNotNull(service))
        fun show(name: String, loading: Boolean, record: Long? = null) {
            banner.show(if (loading) "正在识别" else "已记账", loading = loading, recordId = record)
            val end = SystemClock.elapsedRealtime() + 2200
            while (!banner.attached && SystemClock.elapsedRealtime() < end) SystemClock.sleep(80)
            SystemClock.sleep(490)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            save(name, requireNotNull(ui.takeScreenshot()))
            runner.runOnMainSync { banner.close() }
            runner.waitForIdleSync()
        }
        try {
            show("overlay", true)
            val record = (app.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.amountCents != null && it.bill.direction != null
            }
            assumeNotNull(record)
            show("record-overlay", false, requireNotNull(record).id)
        } finally {
            runner.runOnMainSync { banner.close() }
        }
    }
}
