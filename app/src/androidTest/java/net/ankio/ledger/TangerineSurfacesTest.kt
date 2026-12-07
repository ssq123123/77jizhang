package net.ankio.ledger

import android.app.UiAutomation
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
import org.junit.Assume.assumeNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TangerineSurfacesTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val app get() = runner.targetContext

    private fun save(name: String, art: Bitmap) {
        File(app.cacheDir, "tangerine41-$name.png").outputStream().use {
            assertTrue(art.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun currentProviderCanvasesAndBanner() {
        assertEquals("theme-41", AppAppearance.current(app).id)
        assertEquals(WidgetSkin.TANGERINE_TREASURY, WidgetSharedSupport.effectiveSkin(app))
        fun inspect(name: String, panel: RemoteViews, image: Int, button: Int) {
            runner.runOnMainSync {
                val view = panel.apply(app, FrameLayout(app))
                assertTrue(!view.findViewById<View>(button).contentDescription.isNullOrBlank())
                save(name, (view.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
            }
        }
        inspect("budget", BudgetAppWidgetProvider.buildRemoteViews(app, BudgetAppWidgetProvider.readWidgetState(app)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        inspect("compact", CompactRecordAppWidgetProvider.buildRemoteViews(app, CompactRecordAppWidgetProvider.readWidgetState(app)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        inspect("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(app, QuickTapAppWidgetProvider.readWidgetState(app)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        runner.runOnMainSync {
            val banner = AppAppearance.current(app).recognitionBanner(app, "正在识别", true)
            banner.measure(View.MeasureSpec.makeMeasureSpec(app.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            banner.layout(0, 0, banner.measuredWidth, banner.measuredHeight)
            val image = Bitmap.createBitmap(banner.width, banner.height, Bitmap.Config.ARGB_8888)
            banner.draw(Canvas(image))
            save("native-banner", image)
        }
    }

    @Test fun connectedRecognitionOverlay() {
        assertEquals("theme-41", AppAppearance.current(app).id)
        val automation = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        app.startActivity(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val until = SystemClock.uptimeMillis() + 5000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < until) SystemClock.sleep(100)
        val service = ScreenCaptureService.current
        assumeNotNull(service)
        val banner = RecognitionBanner(requireNotNull(service))
        try {
            banner.show("正在识别", loading = true)
            val deadline = SystemClock.uptimeMillis() + 3000
            while (!banner.attached && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(60)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            SystemClock.sleep(260)
            save("overlay", requireNotNull(automation.takeScreenshot()?.copy(Bitmap.Config.ARGB_8888, false)))
        } finally {
            runner.runOnMainSync { banner.close() }
        }
    }
}
