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
class KairoSurfacesTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val app: Context get() = runner.targetContext

    private fun save(key: String, bmp: Bitmap) {
        File(app.cacheDir, "kairo46-$key.png").outputStream().use {
            assertTrue(bmp.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun selectedWidgetProvidersAndRecognitionView() {
        assertEquals("theme-46", AppAppearance.current(app).id)
        assertEquals(WidgetSkin.ONSEN_PRESIDENT, WidgetSharedSupport.effectiveSkin(app))
        fun capture(key: String, views: RemoteViews, picture: Int, action: Int) {
            runner.runOnMainSync {
                val bound = views.apply(app, FrameLayout(app))
                assertTrue(!bound.findViewById<View>(action).contentDescription.isNullOrBlank())
                save(key, (bound.findViewById<ImageView>(picture).drawable as BitmapDrawable).bitmap)
            }
        }
        capture("budget-widget", BudgetAppWidgetProvider.buildRemoteViews(app, BudgetAppWidgetProvider.readWidgetState(app)),
            R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        capture("compact-widget", CompactRecordAppWidgetProvider.buildRemoteViews(app, CompactRecordAppWidgetProvider.readWidgetState(app)),
            R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        capture("quick-widget", QuickTapAppWidgetProvider.buildRemoteViews(app, QuickTapAppWidgetProvider.readWidgetState(app)),
            R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        runner.runOnMainSync {
            val view = AppAppearance.current(app).recognitionBanner(app, "正在识别", true)
            view.measure(View.MeasureSpec.makeMeasureSpec(app.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            view.layout(0, 0, view.measuredWidth, view.measuredHeight)
            val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bmp))
            save("recognition-view", bmp)
        }
    }

    @Test fun connectedRecognitionServiceWindow() {
        assertEquals("theme-46", AppAppearance.current(app).id)
        val device = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        app.startActivity(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val deadline = SystemClock.elapsedRealtime() + 7000
        while (ScreenCaptureService.current == null && SystemClock.elapsedRealtime() < deadline) SystemClock.sleep(100)
        val service = ScreenCaptureService.current
        assumeTrue("No connected recognition service on this device", service != null)
        val banner = RecognitionBanner(requireNotNull(service))
        try {
            banner.show("正在识别", loading = true)
            val end = SystemClock.elapsedRealtime() + 2800
            while (!banner.attached && SystemClock.elapsedRealtime() < end) SystemClock.sleep(60)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            SystemClock.sleep(250)
            val display = requireNotNull(device.takeScreenshot())
            save("recognition-window", display)
        } finally {
            runner.runOnMainSync { banner.close() }
        }
    }
}

