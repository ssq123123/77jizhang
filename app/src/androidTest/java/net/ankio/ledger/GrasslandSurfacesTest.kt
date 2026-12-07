package net.ankio.ledger

import android.app.UiAutomation
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.os.ParcelFileDescriptor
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
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GrasslandSurfacesTest {
    private val instrument = InstrumentationRegistry.getInstrumentation()
    private val context: Context get() = instrument.targetContext

    private fun capture(name: String, bitmap: Bitmap) {
        File(context.cacheDir, "pasture38-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun widgetProviders() {
        assertEquals("theme-38", AppAppearance.current(context).id)
        assertTrue(AppAppearance.isVipRequired("theme-38"))
        assertEquals(WidgetSkin.CLASSIC_PEACH, WidgetSharedSupport.resolveEffectiveSkin(WidgetSkin.GRASSLAND_PAN, false))
        val prefs = context.getSharedPreferences(WidgetSharedSupport.PREFS_NAME, Context.MODE_PRIVATE)
        val key = WidgetSharedSupport.KEY_WIDGET_SKIN
        val prior = prefs.getString(key, null)
        try {
            assertTrue(prefs.edit().remove(key).commit())
            assertEquals(WidgetSkin.GRASSLAND_PAN, WidgetSharedSupport.effectiveSkin(context))
            fun render(name: String, views: RemoteViews, image: Int, hit: Int) {
                instrument.runOnMainSync {
                    val root = views.apply(context, FrameLayout(context))
                    assertTrue(!root.findViewById<View>(hit).contentDescription.isNullOrBlank())
                    capture(name, (root.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
                }
            }
            render("budget", BudgetAppWidgetProvider.buildRemoteViews(context, BudgetAppWidgetProvider.readWidgetState(context)),
                R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
            render("compact", CompactRecordAppWidgetProvider.buildRemoteViews(context, CompactRecordAppWidgetProvider.readWidgetState(context)),
                R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
            render("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(context, QuickTapAppWidgetProvider.readWidgetState(context)),
                R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        } finally {
            assertTrue(prefs.edit().putString(key, prior).commit())
        }
    }

    @Test fun recognitionWindow() {
        assertEquals("theme-38", AppAppearance.current(context).id)
        val ui = instrument.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        val resolver = context.contentResolver
        val key = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val authorized = Settings.Secure.getString(resolver, key).orEmpty()
        val services = authorized.split(':').filter(String::isNotBlank)
        val own = services.singleOrNull { ComponentName.unflattenFromString(it)?.packageName == context.packageName }
        assumeTrue("Recognition service was not enabled on this device", own != null)
        if (ScreenCaptureService.current == null) {
            // Instrumentation restarts the app process; reattach only its already-enabled service.
            ui.adoptShellPermissionIdentity(android.Manifest.permission.WRITE_SECURE_SETTINGS)
            try {
                assertTrue(Settings.Secure.putString(resolver, key, (services - requireNotNull(own)).joinToString(":")))
                SystemClock.sleep(400)
            } finally {
                try { assertTrue(Settings.Secure.putString(resolver, key, authorized)) }
                finally { ui.dropShellPermissionIdentity() }
            }
        }
        val activity = instrument.startActivitySync(Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as MainActivity
        val ready = java.util.concurrent.CountDownLatch(1)
        val paintDeadline = SystemClock.uptimeMillis() + 12000
        do {
            instrument.runOnMainSync {
                if (activity.hasWindowFocus()) activity.webView.evaluateJavascript(
                    "typeof getState === 'function' && document.readyState === 'complete'") {
                    if (it == "true") ready.countDown()
                }
            }
        } while (!ready.await(90, java.util.concurrent.TimeUnit.MILLISECONDS) && SystemClock.uptimeMillis() < paintDeadline)
        assertEquals("App window is not ready", 0L, ready.count)
        val deadline = SystemClock.uptimeMillis() + 5000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(100)
        val banner = RecognitionBanner(requireNotNull(ScreenCaptureService.current))
        fun captureWindow(name: String) {
            instrument.waitForIdleSync()
            val end = SystemClock.uptimeMillis() + 3500
            while (!banner.attached && SystemClock.uptimeMillis() < end) SystemClock.sleep(40)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            SystemClock.sleep(480)
            ParcelFileDescriptor.AutoCloseInputStream(ui.executeShellCommand("screencap -p")).use {
                capture(name, requireNotNull(BitmapFactory.decodeStream(it)))
            }
        }
        try {
            banner.show("正在识别", loading = true)
            captureWindow("recognition")
            val record = (context.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.direction != null && it.bill.amountCents != null
            }
            if (record != null) {
                banner.show("已记账", recordId = record.id)
                captureWindow("record-capsule")
            }
        } finally {
            instrument.runOnMainSync { banner.close() }
        }
    }
}
