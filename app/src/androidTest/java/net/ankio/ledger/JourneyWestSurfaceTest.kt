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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class JourneyWestSurfaceTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val context: Context get() = runner.targetContext

    private fun save(name: String, bitmap: Bitmap) {
        File(context.cacheDir, "journey7-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun selectedThemeRendersWidgetFamilyAndBanner() {
        val skin = WidgetSharedSupport.effectiveSkin(context)
        assumeTrue("Requires an actual local VIP session using 西行取经", skin == WidgetSkin.JOURNEY_WEST)
        val appearance = AppAppearance.current(context)
        assumeTrue(appearance.id == "theme-7")
        assertTrue(AppAppearance.isVipRequired(appearance.id))
        fun capture(name: String, views: RemoteViews, canvasId: Int, hitId: Int) {
            runner.runOnMainSync {
                val root = views.apply(context, FrameLayout(context))
                assertFalse(root.findViewById<View>(hitId).contentDescription.isNullOrBlank())
                val bitmap = (root.findViewById<ImageView>(canvasId).drawable as BitmapDrawable).bitmap
                save(name, bitmap)
            }
        }
        capture("budget", BudgetAppWidgetProvider.buildRemoteViews(context, BudgetAppWidgetProvider.readWidgetState(context)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        capture("compact", CompactRecordAppWidgetProvider.buildRemoteViews(context, CompactRecordAppWidgetProvider.readWidgetState(context)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        capture("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(context, QuickTapAppWidgetProvider.readWidgetState(context)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        runner.runOnMainSync {
            val banner = appearance.recognitionBanner(context, "正在识别", true)
            banner.measure(View.MeasureSpec.makeMeasureSpec(context.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            banner.layout(0, 0, banner.measuredWidth, banner.measuredHeight)
            val image = Bitmap.createBitmap(banner.width, banner.height, Bitmap.Config.ARGB_8888)
            banner.draw(Canvas(image))
            save("banner-view", image)
        }
    }

    @Test fun connectedRecognitionWindow() {
        assumeTrue(AppAppearance.current(context).id == "theme-7")
        val automation = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val end = SystemClock.uptimeMillis() + 3500L
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < end) SystemClock.sleep(120)
        val service = ScreenCaptureService.current
        assumeTrue("Accessibility recognition service is not connected", service != null)
        val app = context.applicationContext as LedgerApp
        val record = app.store.all().firstOrNull { it.state == RecordState.POSTED && it.bill.amountCents != null && it.bill.direction != null }
        // Replay only the post-recognition presentation of a real saved record. Do not perform an edit.
        val banner = RecognitionBanner(requireNotNull(service))
        try {
            banner.show("识别服务已连接", recordId = record?.id)
            SystemClock.sleep(680)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            save("recognition-overlay", requireNotNull(automation.takeScreenshot()))
        } finally {
            runner.runOnMainSync { banner.close() }
        }
    }
}
