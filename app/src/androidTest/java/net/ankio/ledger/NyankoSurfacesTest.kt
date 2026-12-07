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
class NyankoSurfacesTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val app: Context get() = runner.targetContext

    private fun save(name: String, image: Bitmap) {
        File(app.cacheDir, "nyanko42-$name.png").outputStream().use {
            assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun providerViewsAndBannerUseSelectedArtwork() {
        val appearance = AppAppearance.current(app)
        assertEquals("theme-42", appearance.id)
        assertEquals(WidgetSkin.NYANKO_BANK, WidgetSharedSupport.effectiveSkin(app))
        fun widget(key: String, views: RemoteViews, bitmap: Int, action: Int) {
            runner.runOnMainSync {
                val root = views.apply(app, FrameLayout(app))
                assertTrue(!root.findViewById<View>(action).contentDescription.isNullOrBlank())
                save(key, (root.findViewById<ImageView>(bitmap).drawable as BitmapDrawable).bitmap)
            }
        }
        widget("budget", BudgetAppWidgetProvider.buildRemoteViews(app, BudgetAppWidgetProvider.readWidgetState(app)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        widget("compact", CompactRecordAppWidgetProvider.buildRemoteViews(app, CompactRecordAppWidgetProvider.readWidgetState(app)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        widget("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(app, QuickTapAppWidgetProvider.readWidgetState(app)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        runner.runOnMainSync {
            for ((key, loading) in listOf("loading" to true, "recognized" to false)) {
                val v = appearance.recognitionBanner(app, if (loading) "正在识别" else "已识别", loading)
                v.measure(View.MeasureSpec.makeMeasureSpec(app.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
                v.layout(0, 0, v.measuredWidth, v.measuredHeight)
                val image = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
                v.draw(Canvas(image)); save(key, image)
            }
        }
    }

    @Test fun connectedServiceDisplaysTheLoadingBanner() {
        assertEquals("theme-42", AppAppearance.current(app).id)
        val ui = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        app.startActivity(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val end = SystemClock.uptimeMillis() + 9500
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < end) SystemClock.sleep(150)
        val service = ScreenCaptureService.current
        assumeNotNull(service) // Do not grant or rewrite the user's accessibility settings for a skin test.
        SystemClock.sleep(2500)
        val banner = RecognitionBanner(requireNotNull(service))
        try {
            banner.show("正在识别", loading = true)
            val deadline = SystemClock.uptimeMillis() + 2500
            while (!banner.attached && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(60)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            SystemClock.sleep(250)
            save("overlay", requireNotNull(ui.takeScreenshot()))
        } finally { runner.runOnMainSync { banner.close() } }
    }
}
