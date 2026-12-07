package net.ankio.ledger

import android.app.UiAutomation
import android.content.ComponentName
import android.content.Intent
import android.os.SystemClock
import android.provider.Settings

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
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
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeNotNull
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MisaeAppearanceSurfaceTest {
    @Test fun authorizedRecognitionServiceDisplaysTheActualOverlay() {
        val runner = InstrumentationRegistry.getInstrumentation()
        val ui = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        val context = runner.targetContext
        assumeTrue("Select the Misae theme on the test device", AppAppearance.current(context).id == "theme-22")
        val resolver = context.contentResolver
        val key = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val enabled = Settings.Secure.getString(resolver, key).orEmpty()
        val entries = enabled.split(':').filter(String::isNotBlank)
        val service = entries.singleOrNull { ComponentName.unflattenFromString(it)?.packageName == context.packageName }
        assumeNotNull("Recognition service not enabled on this device", service)
        if (ScreenCaptureService.current == null) {
            // Instrumentation restarts the app; reconnect only an already authorized service.
            ui.adoptShellPermissionIdentity(android.Manifest.permission.WRITE_SECURE_SETTINGS)
            try {
                check(Settings.Secure.putString(resolver, key, (entries - requireNotNull(service)).joinToString(":")))
                SystemClock.sleep(400)
            } finally {
                try { check(Settings.Secure.putString(resolver, key, enabled)) }
                finally { ui.dropShellPermissionIdentity() }
            }
        }
        context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val until = SystemClock.uptimeMillis() + 5500
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < until) SystemClock.sleep(100)
        val banner = RecognitionBanner(requireNotNull(ScreenCaptureService.current))
        fun capture(name: String) {
            SystemClock.sleep(700)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            File(context.cacheDir, "misae22-$name.png").outputStream().use {
                assertTrue(requireNotNull(ui.takeScreenshot()).compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        }
        try {
            banner.show("识别服务已连接")
            capture("overlay")
            val record = (context.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.amountCents != null && it.bill.direction != null
            }
            if (record != null) {
                banner.show("已记账", recordId = record.id)
                capture("record-overlay")
            }
        } finally {
            runner.runOnMainSync { banner.close() }
        }
    }

    @Test fun activeThemeUsesItsArtInTheBannerAndAllThreeProviders() {
        val runner = InstrumentationRegistry.getInstrumentation()
        val context = runner.targetContext
        val appearance = AppAppearance.current(context)
        assumeTrue("Select the Misae theme on the test device", appearance.id == "theme-22")
        assumeTrue("Respect any explicitly selected widget skin", WidgetSharedSupport.selectedSkin(context) == WidgetSkin.MISAE_CHOCOBI)
        assertTrue(WidgetSharedSupport.effectiveSkin(context) == WidgetSkin.MISAE_CHOCOBI)

        fun save(name: String, bmp: Bitmap) {
            File(context.cacheDir, "misae22-$name.png").outputStream().use {
                assertTrue(bmp.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
        }
        fun widget(name: String, views: RemoteViews, image: Int, hit: Int) {
            runner.runOnMainSync {
                val rendered = views.apply(context, FrameLayout(context))
                assertTrue(!rendered.findViewById<View>(hit).contentDescription.isNullOrBlank())
                save(name, (rendered.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
            }
        }
        widget("budget", BudgetAppWidgetProvider.buildRemoteViews(context, BudgetAppWidgetProvider.readWidgetState(context)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        widget("compact", CompactRecordAppWidgetProvider.buildRemoteViews(context, CompactRecordAppWidgetProvider.readWidgetState(context)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        widget("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(context, QuickTapAppWidgetProvider.readWidgetState(context)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        runner.runOnMainSync {
            for (loading in listOf(true, false)) {
                val view = appearance.recognitionBanner(context, if (loading) "正在识别" else "已识别", loading)
                view.measure(View.MeasureSpec.makeMeasureSpec(context.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
                view.layout(0, 0, view.measuredWidth, view.measuredHeight)
                val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
                view.draw(Canvas(bmp))
                save(if (loading) "recognizing" else "recognized", bmp)
            }
        }
    }
}
