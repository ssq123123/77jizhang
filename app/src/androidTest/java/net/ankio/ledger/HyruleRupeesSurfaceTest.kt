package net.ankio.ledger

import android.app.UiAutomation
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable
import android.os.SystemClock
import android.provider.Settings
import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import android.view.accessibility.AccessibilityWindowInfo
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RemoteViews
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import net.ankio.ledger.capture.RecognitionBanner
import net.ankio.ledger.capture.InteractiveCapsuleModel
import net.ankio.ledger.capture.ScreenCaptureService
import net.ankio.ledger.capture.captureServiceComponent
import net.ankio.ledger.core.RecordState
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
class HyruleRupeesSurfaceTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val ctx get() = runner.targetContext

    private fun capture(name: String, bitmap: Bitmap) {
        File(ctx.cacheDir, "hyrule18-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun providerSurfaces() {
        assumeTrue(AppAppearance.current(ctx).id == "theme-18")
        assertEquals(WidgetSkin.HYRULE_RUPEES, WidgetSharedSupport.effectiveSkin(ctx))
        fun provider(name: String, views: RemoteViews, image: Int, hit: Int) = runner.runOnMainSync {
            val root = views.apply(ctx, FrameLayout(ctx))
            assertTrue(!root.findViewById<View>(hit).contentDescription.isNullOrBlank())
            capture(name, (root.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
        }
        provider("budget", BudgetAppWidgetProvider.buildRemoteViews(ctx, BudgetAppWidgetProvider.readWidgetState(ctx)),
            R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        provider("compact", CompactRecordAppWidgetProvider.buildRemoteViews(ctx, CompactRecordAppWidgetProvider.readWidgetState(ctx)),
            R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        provider("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(ctx, QuickTapAppWidgetProvider.readWidgetState(ctx)),
            R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
    }

    @Test fun authorizedSystemOverlay() {
        assumeTrue(AppAppearance.current(ctx).id == "theme-18")
        val ui = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        ui.serviceInfo = ui.serviceInfo.apply { flags = flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS }
        val key = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val original = Settings.Secure.getString(ctx.contentResolver, key).orEmpty()
        val granted = original.split(':').firstOrNull { ComponentName.unflattenFromString(it) == captureServiceComponent(ctx) }
        assumeTrue("Requires the already authorized recognition service", granted != null)
        // Instrumentation restarts the target process. Rebind its existing grant, not another service's.
        if (ScreenCaptureService.current == null) {
            ui.adoptShellPermissionIdentity(android.Manifest.permission.WRITE_SECURE_SETTINGS)
            try {
                check(Settings.Secure.putString(ctx.contentResolver, key, original.split(':').filterNot { it == granted }.joinToString(":")))
                SystemClock.sleep(400)
            } finally {
                try { check(Settings.Secure.putString(ctx.contentResolver, key, original)) }
                finally { ui.dropShellPermissionIdentity() }
            }
        }
        ctx.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val deadline = SystemClock.uptimeMillis() + 6000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(100)
        val banner = RecognitionBanner(requireNotNull(ScreenCaptureService.current))
        try {
            SystemClock.sleep(500)
            banner.show("识别服务已连接", loading = true)
            SystemClock.sleep(700)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            capture("recognition", requireNotNull(ui.takeScreenshot()))
            val record = (ctx.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.amountCents != null && it.bill.direction != null
            }
            assumeTrue("Record capsule requires a saved bill", record != null)
            banner.show("已记账", recordId = requireNotNull(record).id)
            SystemClock.sleep(700)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            capture("record-capsule", requireNotNull(ui.takeScreenshot()))
            if ((ctx.applicationContext as LedgerApp).channels.capsuleConfig().mode != InteractiveCapsuleModel.MODE_MINIMAL) {
                fun overlayBounds(): Rect {
                    val window = ui.windows.first { it.type == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY }
                    return Rect().also(window::getBoundsInScreen)
                }
                val compact = overlayBounds()
                val down = SystemClock.uptimeMillis()
                for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
                    val tap = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, compact.exactCenterX(), compact.exactCenterY(), 0)
                    tap.source = InputDevice.SOURCE_TOUCHSCREEN
                    try { check(ui.injectInputEvent(tap, true)) } finally { tap.recycle() }
                }
                SystemClock.sleep(500)
                assertTrue("Expected expanded recognition controls", overlayBounds().height() > compact.height())
                capture("record-expanded", requireNotNull(ui.takeScreenshot()))
            }
        } finally { runner.runOnMainSync { banner.close() } }
    }
}
