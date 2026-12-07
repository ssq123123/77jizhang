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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeNotNull
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EmeraldExchangeSurfaceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext

    private fun capture(name: String, bitmap: Bitmap) {
        File(context.cacheDir, "emerald19-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun providerCanvasesAndBanner() {
        val appearance = AppAppearance.current(context)
        assumeTrue("Select 村民绿宝石交易所 before checking its device surfaces", appearance.id == "theme-19")
        assumeTrue("Keep a user's explicit alternate widget skin", WidgetSharedSupport.selectedSkin(context) == WidgetSkin.EMERALD_EXCHANGE)
        assertEquals(WidgetSkin.EMERALD_EXCHANGE, WidgetSharedSupport.effectiveSkin(context))
        fun widget(name: String, remote: RemoteViews, image: Int, hit: Int) {
            instrumentation.runOnMainSync {
                val view = remote.apply(context, FrameLayout(context))
                assertTrue(!view.findViewById<View>(hit).contentDescription.isNullOrEmpty())
                capture(name, (view.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
            }
        }
        widget("budget", BudgetAppWidgetProvider.buildRemoteViews(context, BudgetAppWidgetProvider.readWidgetState(context)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        widget("compact", CompactRecordAppWidgetProvider.buildRemoteViews(context, CompactRecordAppWidgetProvider.readWidgetState(context)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        widget("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(context, QuickTapAppWidgetProvider.readWidgetState(context)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        instrumentation.runOnMainSync {
            val view = appearance.recognitionBanner(context, "正在识别", true)
            view.measure(View.MeasureSpec.makeMeasureSpec(context.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            view.layout(0, 0, view.measuredWidth, view.measuredHeight)
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            capture("banner", bitmap)
        }
    }

    @Test fun connectedServiceOverlay() {
        assumeTrue("Select 村民绿宝石交易所 before checking its overlay", AppAppearance.current(context).id == "theme-19")
        val ui = instrumentation.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        val setting = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val resolver = context.contentResolver
        val enabled = Settings.Secure.getString(resolver, setting).orEmpty()
        val components = enabled.split(':').filter(String::isNotBlank)
        val authorized = components.singleOrNull { ComponentName.unflattenFromString(it)?.packageName == context.packageName }
        assumeNotNull("Enable the project's recognition service in Settings first", authorized)
        // Instrumentation stops the target process. Rebind only the service already authorized by the user.
        if (ScreenCaptureService.current == null) {
            ui.adoptShellPermissionIdentity(android.Manifest.permission.WRITE_SECURE_SETTINGS)
            try {
                check(Settings.Secure.putString(resolver, setting, (components - requireNotNull(authorized)).joinToString(":")))
                SystemClock.sleep(500)
            } finally {
                try { check(Settings.Secure.putString(resolver, setting, enabled)) }
                finally { ui.dropShellPermissionIdentity() }
            }
        }
        context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val deadline = SystemClock.uptimeMillis() + 5000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(100)
        val service = ScreenCaptureService.current
        val banner = RecognitionBanner(requireNotNull(service))
        try {
            banner.show("识别服务已连接")
            SystemClock.sleep(650)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            capture("overlay", requireNotNull(ui.takeScreenshot()))
            val record = (context.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.amountCents != null && it.bill.direction != null
            }
            if (record != null) {
                banner.show("已记账", recordId = record.id)
                SystemClock.sleep(650)
                assertTrue(banner.diagnostics().toString(), banner.attached)
                capture("record-overlay", requireNotNull(ui.takeScreenshot()))
            }
        } finally {
            instrumentation.runOnMainSync { banner.close() }
        }
    }
}
