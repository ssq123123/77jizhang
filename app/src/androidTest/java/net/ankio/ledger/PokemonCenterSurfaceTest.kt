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
class PokemonCenterSurfaceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext

    private fun capture(name: String, bitmap: Bitmap) {
        File(context.cacheDir, "pokemon13-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun realWidgetCanvases() {
        assumeTrue(AppAppearance.current(context).id == "theme-13")
        assertEquals(WidgetSkin.POKEMON_CENTER, WidgetSharedSupport.effectiveSkin(context))
        fun captureWidget(name: String, views: RemoteViews, image: Int, hit: Int) {
            instrumentation.runOnMainSync {
                val root = views.apply(context, FrameLayout(context))
                assertTrue(!root.findViewById<View>(hit).contentDescription.isNullOrBlank())
                capture(name, (root.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
            }
        }
        captureWidget("budget", BudgetAppWidgetProvider.buildRemoteViews(context, BudgetAppWidgetProvider.readWidgetState(context)),
            R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        captureWidget("compact", CompactRecordAppWidgetProvider.buildRemoteViews(context, CompactRecordAppWidgetProvider.readWidgetState(context)),
            R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        captureWidget("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(context, QuickTapAppWidgetProvider.readWidgetState(context)),
            R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        instrumentation.runOnMainSync {
            val view = AppAppearance.current(context).recognitionBanner(context, "正在识别", true)
            view.measure(View.MeasureSpec.makeMeasureSpec(context.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            view.layout(0, 0, view.measuredWidth, view.measuredHeight)
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            capture("recognition-view", bitmap)
        }
    }

    @Test fun connectedRecognitionOverlay() {
        assumeTrue(AppAppearance.current(context).id == "theme-13")
        val ui = instrumentation.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val deadline = SystemClock.uptimeMillis() + 5000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(100)
        val service = ScreenCaptureService.current
        assumeTrue("Requires a connected recognition service; this check never changes permissions", service != null)
        val banner = RecognitionBanner(requireNotNull(service))
        try {
            banner.show("识别服务已连接")
            SystemClock.sleep(650)
            assertTrue(banner.attached)
            capture("recognition", requireNotNull(ui.takeScreenshot()))
            val posted = (context.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.amountCents != null && it.bill.direction != null
            }
            if (posted != null) {
                banner.show("已记账", recordId = posted.id)
                SystemClock.sleep(650)
                assertTrue(banner.attached)
                capture("record-capsule", requireNotNull(ui.takeScreenshot()))
            }
        } finally { instrumentation.runOnMainSync { banner.close() } }
    }
}
