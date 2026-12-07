package net.ankio.ledger

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.UiAutomation
import android.content.ComponentName
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.provider.Settings
import android.view.View
import android.view.WindowManager
import android.view.InputDevice
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RemoteViews
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import net.ankio.ledger.capture.RecognitionBanner
import net.ankio.ledger.capture.ScreenCaptureService
import net.ankio.ledger.core.RecordState
import net.ankio.ledger.ui.theme.AppAppearance
import net.ankio.ledger.ui.widget.BudgetAppWidgetProvider
import net.ankio.ledger.ui.widget.CompactRecordAppWidgetProvider
import net.ankio.ledger.ui.widget.QuickTapAppWidgetProvider
import net.ankio.ledger.ui.widget.WidgetSharedSupport
import net.ankio.ledger.ui.widget.WidgetSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MoonLabSurfacesTest {
    private val instrument = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrument.targetContext
    private val ui get() = instrument.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)

    private fun save(name: String, image: Bitmap) {
        File(context.cacheDir, "moonlab32-$name.png").outputStream().use {
            assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }
    private fun capture(name: String) {
        ParcelFileDescriptor.AutoCloseInputStream(ui.executeShellCommand("screencap -p")).use {
            save(name, requireNotNull(BitmapFactory.decodeStream(it)))
        }
    }
    private fun awaitOverlay(text: String): AccessibilityNodeInfo {
        val end = SystemClock.uptimeMillis() + 5500
        do {
            for (window in ui.windows.filter { it.type == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY }) {
                window.root?.findAccessibilityNodeInfosByText(text)?.firstOrNull { it.isVisibleToUser }?.let { return it }
            }
            SystemClock.sleep(65)
        } while (SystemClock.uptimeMillis() < end)
        error("Recognition overlay not visible: $text")
    }

    @Test fun widgetProvidersAndVisibleRecognitionOverlay() {
        assertEquals("Select the theme using the VIP account first", "theme-32", AppAppearance.current(context).id)
        assertTrue(AppAppearance.isVipRequired("theme-32"))
        assertEquals(WidgetSkin.BANANA_MOON_LAB, WidgetSharedSupport.effectiveSkin(context))
        assertEquals(WidgetSkin.CLASSIC_PEACH, WidgetSharedSupport.resolveEffectiveSkin(WidgetSkin.BANANA_MOON_LAB, false))
        val prefs = WidgetSharedSupport.prefs(context)
        val skinKey = WidgetSharedSupport.KEY_WIDGET_SKIN
        val originalSkin = prefs.getString(skinKey, null)
        try {
            assertTrue(prefs.edit().remove(skinKey).commit())
            assertEquals(WidgetSkin.BANANA_MOON_LAB, WidgetSharedSupport.effectiveSkin(context, true))
            assertEquals(WidgetSkin.CLASSIC_PEACH, WidgetSharedSupport.effectiveSkin(context, false))
            WidgetSharedSupport.setSelectedSkin(context, WidgetSkin.MINT_SODA)
            assertEquals(WidgetSkin.MINT_SODA, WidgetSharedSupport.effectiveSkin(context, true))
        } finally {
            assertTrue(prefs.edit().putString(skinKey, originalSkin).commit())
        }
        fun provider(name: String, remote: RemoteViews, image: Int, hit: Int) {
            instrument.runOnMainSync {
                val view = remote.apply(context, FrameLayout(context))
                assertTrue(!view.findViewById<View>(hit).contentDescription.isNullOrEmpty())
                save(name, (view.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
            }
        }
        provider("provider-budget", BudgetAppWidgetProvider.buildRemoteViews(context, BudgetAppWidgetProvider.readWidgetState(context)),
            R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        provider("provider-compact", CompactRecordAppWidgetProvider.buildRemoteViews(context, CompactRecordAppWidgetProvider.readWidgetState(context)),
            R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        provider("provider-quicktap", QuickTapAppWidgetProvider.buildRemoteViews(context, QuickTapAppWidgetProvider.readWidgetState(context)),
            R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)

        val automation = ui
        automation.serviceInfo = automation.serviceInfo.apply { flags = flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS }
        val resolver = context.contentResolver
        val key = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val enabled = Settings.Secure.getString(resolver, key).orEmpty()
        val components = enabled.split(':').filter(String::isNotBlank)
        val own = requireNotNull(components.singleOrNull { ComponentName.unflattenFromString(it)?.packageName == context.packageName }) {
            "Enable the real recognition service in Android Settings first"
        }
        // Instrumentation restarts the target. Rebind only the service already enabled in Android.
        if (ScreenCaptureService.current == null) {
            automation.adoptShellPermissionIdentity(android.Manifest.permission.WRITE_SECURE_SETTINGS)
            try {
                check(Settings.Secure.putString(resolver,key,(components - own).joinToString(":")))
                SystemClock.sleep(450)
            } finally {
                try { check(Settings.Secure.putString(resolver,key,enabled)) } finally { automation.dropShellPermissionIdentity() }
            }
        }
        context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val end = SystemClock.uptimeMillis() + 6000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < end) SystemClock.sleep(70)
        automation.waitForIdle(300, 4000)
        val banner = RecognitionBanner(requireNotNull(ScreenCaptureService.current))
        try {
            fun capturePlain(message: String, loading: Boolean, name: String) {
                banner.show(message, loading = loading)
                // A plain feedback window deliberately has FLAG_NOT_TOUCHABLE and need not
                // appear in UiAutomation's interactive windows. Check WindowManager delivery.
                val deadline = SystemClock.uptimeMillis() + 2000
                var attached = false
                do {
                    instrument.runOnMainSync { attached = banner.attached }
                    if (!attached) SystemClock.sleep(40)
                } while (!attached && SystemClock.uptimeMillis() < deadline)
                instrument.runOnMainSync {
                    val delivery = banner.diagnostics()
                    assertTrue(delivery.toString(), banner.attached)
                    assertEquals(delivery.toString(), "capsule", delivery.getString("delivery"))
                    assertEquals(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, delivery.getInt("windowType"))
                }
                SystemClock.sleep(460)
                capture(name)
            }
            capturePlain("正在识别", true, "recognition")
            capturePlain("识别完成", false, "recognition-done")
            val record = requireNotNull((context.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.direction != null && it.bill.amountCents != null
            }) { "Post an anonymized ledger entry before running this test" }
            banner.show("已记账", recordId = record.id)
            awaitOverlay("点击展开快捷修改")
            SystemClock.sleep(250)
            capture("capsule")
            // The label is a child of the shell; tap the actual on-screen hit area.
            val bounds = Rect().also(awaitOverlay("点击展开快捷修改")::getBoundsInScreen)
            val down = SystemClock.uptimeMillis()
            for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
                val tap = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, bounds.exactCenterX(), bounds.exactCenterY(), 0)
                tap.source = InputDevice.SOURCE_TOUCHSCREEN
                try { assertTrue(automation.injectInputEvent(tap, true)) } finally { tap.recycle() }
            }
            awaitOverlay("收起面板")
            SystemClock.sleep(300)
            capture("capsule-expanded")
        } finally {
            instrument.runOnMainSync { banner.close() }
        }
    }
}
