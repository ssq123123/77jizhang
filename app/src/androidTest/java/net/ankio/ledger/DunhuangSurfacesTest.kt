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
import org.junit.Assume.assumeNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DunhuangSurfacesTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val app: Context get() = runner.targetContext
    private fun capture(name: String, bitmap: Bitmap) =
        File(app.cacheDir, "dunhuang58-$name.png").outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }

    @Test fun selectedAppearanceRendersNativeComponents() {
        val appearance = AppAppearance.current(app)
        assertEquals("theme-58", appearance.id)
        assertEquals(WidgetSkin.DUNHUANG_LOTUS, WidgetSharedSupport.effectiveSkin(app))
        fun widget(name: String, panel: RemoteViews, image: Int, action: Int) {
            runner.runOnMainSync {
                val view = panel.apply(app, FrameLayout(app))
                assertTrue(!view.findViewById<View>(action).contentDescription.isNullOrBlank())
                capture(name, (view.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
            }
        }
        widget("budget", BudgetAppWidgetProvider.buildRemoteViews(app, BudgetAppWidgetProvider.readWidgetState(app)),
            R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        widget("compact", CompactRecordAppWidgetProvider.buildRemoteViews(app, CompactRecordAppWidgetProvider.readWidgetState(app)),
            R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        widget("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(app, QuickTapAppWidgetProvider.readWidgetState(app)),
            R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        runner.runOnMainSync {
            val view = appearance.recognitionBanner(app, "正在识别", true)
            view.measure(View.MeasureSpec.makeMeasureSpec(app.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            view.layout(0, 0, view.measuredWidth, view.measuredHeight)
            val image = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(image))
            capture("native-banner", image)
        }
    }

    @Test fun alreadyEnabledServiceAttachesNativeBanner() {
        assertEquals("theme-58", AppAppearance.current(app).id)
        val ui = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        app.startActivity(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        ui.waitForIdle(400, 6000)
        // Instrumentation restarts the app process. On a test device the operator can
        // rebind the real, consented service in Android Settings during this wait.
        val requestedWait = InstrumentationRegistry.getArguments().getString("serviceWaitMs")?.toLong()
        val timeout = requestedWait ?: 3500L
        val deadline = SystemClock.elapsedRealtime() + timeout
        while (ScreenCaptureService.current == null && SystemClock.elapsedRealtime() < deadline) SystemClock.sleep(100)
        // Do not change the user's accessibility settings just to display this assertion.
        val service = ScreenCaptureService.current
        if (requestedWait == null) assumeNotNull(service) else checkNotNull(service) { "Recognition service did not bind" }
        app.startActivity(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        ui.waitForIdle(250, 3000)
        val banner = RecognitionBanner(requireNotNull(service))
        try {
            banner.show("正在识别", loading = true)
            val until = SystemClock.elapsedRealtime() + 2000
            while (!banner.attached && SystemClock.elapsedRealtime() < until) SystemClock.sleep(70)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            SystemClock.sleep(220)
            capture("system-overlay", requireNotNull(ui.takeScreenshot()))
        } finally {
            runner.runOnMainSync { banner.close() }
        }
    }
}
