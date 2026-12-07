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
import android.accessibilityservice.AccessibilityServiceInfo
import android.graphics.BitmapFactory
import android.os.ParcelFileDescriptor
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import net.ankio.ledger.capture.InteractiveCapsuleModel
import net.ankio.ledger.ui.theme.AppAppearance
import net.ankio.ledger.ui.widget.BudgetAppWidgetProvider
import net.ankio.ledger.ui.widget.CompactRecordAppWidgetProvider
import net.ankio.ledger.ui.widget.QuickTapAppWidgetProvider
import net.ankio.ledger.ui.widget.WidgetSharedSupport
import net.ankio.ledger.ui.widget.WidgetSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNotNull
import org.junit.Assume.assumeTrue
import org.junit.Assume.assumeNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PeanutVaultSurfacesTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext

    private fun capture(name: String, bitmap: Bitmap) {
        File(context.cacheDir, "peanut27-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun assetsAndVipBoundary() {
        assertTrue(AppAppearance.isVipRequired("theme-27"))
        assertEquals(WidgetSkin.CLASSIC_PEACH, WidgetSharedSupport.resolveEffectiveSkin(WidgetSkin.ANYA_PEANUT_VAULT, false))
        assertEquals(WidgetSkin.ANYA_PEANUT_VAULT, WidgetSharedSupport.resolveEffectiveSkin(WidgetSkin.ANYA_PEANUT_VAULT, true))
        val root = "web/themes/theme-27/assets"
        val categories = requireNotNull(context.assets.list("$root/category-icons"))
        val keys = categories.filter { it.endsWith(".webp") }.map { it.substringBeforeLast('.') }.toSet()
        assertEquals(categories.filter { it.endsWith(".png") }.map { it.substringBeforeLast('.') }.toSet(), keys)
        assertTrue(keys.containsAll(listOf("dining","refund","salary","default")))
        for (key in keys) context.assets.open("$root/category-icons/$key.webp").use { assertNotNull(BitmapFactory.decodeStream(it)) }
        for (key in "books aa reimburse budget iou installment subscriptions wishes calendar gift gear stats credit cooling plus anya hero".split(" ")) {
            val art = net.ankio.ledger.ui.theme.twentyseventh.PeanutVaultArt.bitmap(context, key)
            assertTrue(key, art.hasAlpha() && android.graphics.Color.alpha(art.getPixel(0,0)) == 0)
        }
    }

    @Test fun providerCanvasesAndBanner() {
        val appearance = AppAppearance.current(context)
        assumeTrue("Select 阿尼亚的花生金库 before checking its device surfaces", appearance.id == "theme-27")
        assumeTrue("Keep a user's explicit alternate widget skin", WidgetSharedSupport.selectedSkin(context) == WidgetSkin.ANYA_PEANUT_VAULT)
        assertEquals(WidgetSkin.ANYA_PEANUT_VAULT, WidgetSharedSupport.effectiveSkin(context))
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
        assumeTrue("Select 阿尼亚的花生金库 before checking its overlay", AppAppearance.current(context).id == "theme-27")
        val ui = instrumentation.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        ui.serviceInfo = ui.serviceInfo.apply { flags = flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS }
        val setting = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val resolver = context.contentResolver
        val enabled = Settings.Secure.getString(resolver, setting).orEmpty()
        val components = enabled.split(':').filter(String::isNotBlank)
        val authorized = components.singleOrNull { ComponentName.unflattenFromString(it)?.packageName == context.packageName }
        assumeNotNull(authorized)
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
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val launcher = ParcelFileDescriptor.AutoCloseInputStream(
            ui.executeShellCommand("cmd role get-role-holders android.app.role.HOME")
        ).bufferedReader().use { it.readLine().trim() }
        context.startActivity(home)
        val deadline = SystemClock.uptimeMillis() + 5000
        while ((ScreenCaptureService.current == null || ui.rootInActiveWindow?.packageName?.toString() != launcher)
            && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(100)
        assertEquals(launcher, ui.rootInActiveWindow?.packageName?.toString())
        ui.waitForIdle(350, 5000)
        val service = ScreenCaptureService.current
        val banner = RecognitionBanner(requireNotNull(service))
        fun overlayNode(label: String): AccessibilityNodeInfo {
            val end = SystemClock.uptimeMillis() + 2500
            do {
                for (window in ui.windows.filter { it.type == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY }) {
                    window.root?.findAccessibilityNodeInfosByText(label)?.firstOrNull {
                        it.isVisibleToUser && it.isClickable
                    }?.let { return it }
                }
                SystemClock.sleep(55)
            } while (SystemClock.uptimeMillis() < end)
            error("No visible recognition control: $label")
        }
        fun captureDisplay(name: String) {
            ParcelFileDescriptor.AutoCloseInputStream(ui.executeShellCommand("screencap -p")).use {
                capture(name, requireNotNull(BitmapFactory.decodeStream(it)))
            }
        }
        try {
            banner.show("正在识别", loading = true)
            SystemClock.sleep(650)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            captureDisplay("overlay")
            val record = (context.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.amountCents != null && it.bill.direction != null
            }
            assertNotNull("A posted bill is needed for the interactive capsule", record)
            if (record != null) {
                banner.show("已记账", recordId = record.id)
                instrumentation.runOnMainSync { }
                val interactive = (context.applicationContext as LedgerApp).channels.capsuleConfig().mode != InteractiveCapsuleModel.MODE_MINIMAL
                if (interactive) {
                    val collapsed = overlayNode("点击展开快捷修改")
                    captureDisplay("record-overlay")
                    assertTrue(collapsed.performAction(AccessibilityNodeInfo.ACTION_CLICK))
                    overlayNode("收起面板")
                    // The node is exposed before the expanded card's 180 ms fade has drawn.
                    ui.waitForIdle(300, 3000)
                    captureDisplay("expanded")
                } else {
                    val end = SystemClock.uptimeMillis() + 1500
                    while (!banner.attached && SystemClock.uptimeMillis() < end) SystemClock.sleep(32)
                    assertTrue(banner.diagnostics().toString(), banner.attached)
                    captureDisplay("record-overlay")
                }
            }
        } finally {
            instrumentation.runOnMainSync { banner.close() }
        }
    }
}
