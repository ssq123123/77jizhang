package net.ankio.ledger

import android.app.UiAutomation
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.os.SystemClock
import android.os.ParcelFileDescriptor
import android.provider.Settings
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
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
class WeedingSurfacesTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val context: Context get() = runner.targetContext

    private fun capture(name: String, bitmap: Bitmap) {
        File(context.cacheDir, "weeding11-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun widgetsFromCurrentBook() {
        assumeTrue(AppAppearance.current(context).id == "theme-11")
        assertEquals(WidgetSkin.WEEDING, WidgetSharedSupport.effectiveSkin(context))
        fun render(name: String, remote: RemoteViews, canvas: Int, action: Int) {
            runner.runOnMainSync {
                val views = remote.apply(context, FrameLayout(context))
                assertTrue(!views.findViewById<View>(action).contentDescription.isNullOrBlank())
                capture(name, (views.findViewById<ImageView>(canvas).drawable as BitmapDrawable).bitmap)
            }
        }
        render("budget", BudgetAppWidgetProvider.buildRemoteViews(context, BudgetAppWidgetProvider.readWidgetState(context)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        render("compact", CompactRecordAppWidgetProvider.buildRemoteViews(context, CompactRecordAppWidgetProvider.readWidgetState(context)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        render("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(context, QuickTapAppWidgetProvider.readWidgetState(context)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
    }

    @Test fun attachedRecognitionWindows() {
        assumeTrue(AppAppearance.current(context).id == "theme-11")
        val ui = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        ui.serviceInfo = ui.serviceInfo.apply { flags = flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS }
        val key = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val original = Settings.Secure.getString(context.contentResolver, key).orEmpty()
        val services = original.split(':').filter(String::isNotBlank)
        val authorized = services.firstOrNull { ComponentName.unflattenFromString(it)?.packageName == context.packageName }
        assumeTrue("Recognition service must already be authorized", authorized != null)
        // Instrumentation restarts the target process. Reconnect only its pre-authorized service.
        if (ScreenCaptureService.current == null) {
            ui.adoptShellPermissionIdentity(android.Manifest.permission.WRITE_SECURE_SETTINGS)
            try {
                check(Settings.Secure.putString(context.contentResolver, key, services.filterNot { it == authorized }.joinToString(":")))
                SystemClock.sleep(450)
            } finally {
                try { check(Settings.Secure.putString(context.contentResolver, key, original)) }
                finally { ui.dropShellPermissionIdentity() }
            }
        }
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        // The app's package-visibility filter can resolve HOME to Settings' fallback instead of the actual host.
        val launcher = ParcelFileDescriptor.AutoCloseInputStream(ui.executeShellCommand("cmd role get-role-holders android.app.role.HOME"))
            .bufferedReader().use { it.readLines().single().trim() }
        context.startActivity(home)
        val end = SystemClock.uptimeMillis() + 6000
        while ((ScreenCaptureService.current == null || ui.rootInActiveWindow?.packageName != launcher) &&
            SystemClock.uptimeMillis() < end) SystemClock.sleep(100)
        assertEquals(launcher, ui.rootInActiveWindow?.packageName)
        val banner = RecognitionBanner(requireNotNull(ScreenCaptureService.current))
        fun visible(label: String): AccessibilityNodeInfo {
            val until = SystemClock.uptimeMillis() + 2500
            do {
                for (window in ui.windows.filter { it.type == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY }) {
                    window.root?.findAccessibilityNodeInfosByText(label)?.firstOrNull { it.isVisibleToUser && it.isClickable }?.let { return it }
                }
                SystemClock.sleep(50)
            } while (SystemClock.uptimeMillis() < until)
            error("Missing visible overlay control: $label")
        }
        fun display(name: String) {
            // Capture the whole composed display, including the separate accessibility window.
            ParcelFileDescriptor.AutoCloseInputStream(ui.executeShellCommand("screencap -p")).use {
                capture(name, requireNotNull(BitmapFactory.decodeStream(it)))
            }
        }
        try {
            banner.show("正在识别", loading = true)
            // Passive progress windows are non-touchable; only the receipt has accessibility actions.
            runner.runOnMainSync { }
            SystemClock.sleep(620)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            display("overlay")
            val posted = (context.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.amountCents != null && it.bill.direction != null
            }
            if (posted != null) {
                banner.show("已记账", recordId = posted.id)
                runner.runOnMainSync { }
                SystemClock.sleep(480)
                assertTrue(banner.attached)
                display("record-overlay")
                if ((context.applicationContext as LedgerApp).channels.capsuleConfig().mode != InteractiveCapsuleModel.MODE_MINIMAL) {
                    assertTrue(visible("点击展开快捷修改").performAction(AccessibilityNodeInfo.ACTION_CLICK))
                    visible("收起面板")
                    ui.waitForIdle(300, 3000)
                    display("expanded")
                }
            }
        } finally { runner.runOnMainSync { banner.close() } }
    }
}

