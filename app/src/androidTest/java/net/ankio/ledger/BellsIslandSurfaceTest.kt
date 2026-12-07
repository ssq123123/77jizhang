package net.ankio.ledger

import android.app.UiAutomation
import android.content.ComponentName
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BellsIslandSurfaceTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val ctx get() = runner.targetContext

    private fun capture(name: String, bitmap: Bitmap) {
        File(ctx.cacheDir, "bells17-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun installedProvidersAndBanner() {
        val theme = AppAppearance.current(ctx)
        assumeTrue(theme.id == "theme-17" && WidgetSharedSupport.effectiveSkin(ctx) == WidgetSkin.BELLS_ISLAND)
        assertTrue(AppAppearance.isVipRequired(theme.id))
        fun provider(name: String, remote: RemoteViews, canvas: Int, hit: Int) = runner.runOnMainSync {
            val view = remote.apply(ctx, FrameLayout(ctx))
            assertFalse(view.findViewById<View>(hit).contentDescription.isNullOrBlank())
            capture(name, (view.findViewById<ImageView>(canvas).drawable as BitmapDrawable).bitmap)
        }
        provider("budget", BudgetAppWidgetProvider.buildRemoteViews(ctx, BudgetAppWidgetProvider.readWidgetState(ctx)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        provider("compact", CompactRecordAppWidgetProvider.buildRemoteViews(ctx, CompactRecordAppWidgetProvider.readWidgetState(ctx)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        provider("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(ctx, QuickTapAppWidgetProvider.readWidgetState(ctx)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        runner.runOnMainSync {
            val banner = theme.recognitionBanner(ctx, "正在识别", true)
            banner.measure(View.MeasureSpec.makeMeasureSpec(ctx.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            banner.layout(0, 0, banner.measuredWidth, banner.measuredHeight)
            val bitmap = Bitmap.createBitmap(banner.width, banner.height, Bitmap.Config.ARGB_8888)
            banner.draw(Canvas(bitmap))
            capture("banner", bitmap)
        }
    }

    @Test fun recognitionOnDevice() {
        assumeTrue(AppAppearance.current(ctx).id == "theme-17")
        val ui = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        val key = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val resolver = ctx.contentResolver
        val settings = Settings.Secure.getString(resolver, key).orEmpty()
        val components = settings.split(':').filter(String::isNotBlank)
        val existing = components.singleOrNull { ComponentName.unflattenFromString(it)?.packageName == ctx.packageName }
        assumeTrue("Recognition needs an already-authorized service", existing != null)
        // Instrumentation restarts this process; reconnect the previously authorized service only.
        if (ScreenCaptureService.current == null) {
            ui.adoptShellPermissionIdentity(android.Manifest.permission.WRITE_SECURE_SETTINGS)
            try {
                check(Settings.Secure.putString(resolver, key, (components - requireNotNull(existing)).joinToString(":")))
                SystemClock.sleep(450)
            } finally {
                try { check(Settings.Secure.putString(resolver, key, settings)) }
                finally { ui.dropShellPermissionIdentity() }
            }
        }
        ctx.startActivity(Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val end = SystemClock.uptimeMillis() + 5000L
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < end) SystemClock.sleep(100)
        val banner = RecognitionBanner(requireNotNull(ScreenCaptureService.current))
        fun captureWindow(name: String) {
            runner.waitForIdleSync()
            val deadline = SystemClock.uptimeMillis() + 5000
            while (!banner.attached && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(40)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            SystemClock.sleep(200)
            capture(name, requireNotNull(ui.takeScreenshot()))
        }
        try {
            banner.show("识别服务已连接")
            captureWindow("overlay")
            val saved = (ctx.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.amountCents != null && it.bill.direction != null
            }
            if (saved != null) {
                banner.show("已记账", recordId = saved.id)
                captureWindow("record-overlay")
            }
        } finally { runner.runOnMainSync { banner.close() } }
    }
}
