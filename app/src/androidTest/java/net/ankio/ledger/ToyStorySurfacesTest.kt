package net.ankio.ledger

import android.app.UiAutomation
import android.content.ComponentName
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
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


import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ToyStorySurfacesTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext

    private fun capture(name: String, bitmap: Bitmap) {
        File(context.cacheDir, "toy25-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun vipAndPackagedCutouts() {
        assertTrue(AppAppearance.isVipRequired("theme-25"))
        assertEquals(WidgetSkin.CLASSIC_PEACH, WidgetSharedSupport.resolveEffectiveSkin(WidgetSkin.HAMM_CLOUD_BANK, false))
        assertEquals(WidgetSkin.HAMM_CLOUD_BANK, WidgetSharedSupport.resolveEffectiveSkin(WidgetSkin.HAMM_CLOUD_BANK, true))
        val root = "web/themes/theme-25/assets/"
        val names = context.assets.list("${root}category-icons")!!.toSet()
        assertEquals(context.assets.list("web/themes/theme-20/assets/category-icons")!!.map { it.substringBeforeLast('.') + ".webp" }.toSet(), names)
        for (name in names) context.assets.open("${root}category-icons/$name").use {
            val image = requireNotNull(BitmapFactory.decodeStream(it))
            assertTrue(name, image.hasAlpha() && image.width >= 120)
            image.recycle()
        }
        assertEquals(17, context.assets.list("${root}manual-entry")!!.size)
    }
    @Test fun providerCanvasesAndBanner() {
        val appearance = AppAppearance.current(context)
        assertTrue("Select 火腿猪存钱罐与云朵房 before checking its device surfaces", appearance.id == "theme-25")
        assertTrue("Keep a user's explicit alternate widget skin", WidgetSharedSupport.selectedSkin(context) == WidgetSkin.HAMM_CLOUD_BANK)
        assertEquals(WidgetSkin.HAMM_CLOUD_BANK, WidgetSharedSupport.effectiveSkin(context))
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
        assertTrue("Select 火腿猪存钱罐与云朵房 before checking its overlay", AppAppearance.current(context).id == "theme-25")
        val ui = instrumentation.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        ui.serviceInfo = ui.serviceInfo.apply { flags = flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS }
        val setting = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val resolver = context.contentResolver
        val enabled = Settings.Secure.getString(resolver, setting).orEmpty()
        val components = enabled.split(':').filter(String::isNotBlank)
        val authorized = components.singleOrNull { ComponentName.unflattenFromString(it)?.packageName == context.packageName }
        assertTrue("Enable the recognition service before running the surface test", authorized != null)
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
        fun displayFrame(): Bitmap = ParcelFileDescriptor.AutoCloseInputStream(ui.executeShellCommand("screencap -p")).use {
            requireNotNull(BitmapFactory.decodeStream(it))
        }
        fun captureDisplay(name: String) = capture(name, displayFrame())
        try {
            banner.show("正在识别", loading = true)
            SystemClock.sleep(650)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            captureDisplay("overlay")
            val record = (context.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.amountCents != null && it.bill.direction != null
            }
            requireNotNull(record) { "A posted local record is required to verify the success capsule" }.let {
                banner.show("已记账", recordId = it.id)
                instrumentation.runOnMainSync { }
                val interactive = (context.applicationContext as LedgerApp).channels.capsuleConfig().mode != InteractiveCapsuleModel.MODE_MINIMAL
                if (interactive) {
                    val collapsed = overlayNode("点击展开快捷修改")
                    captureDisplay("record-overlay")
                    assertTrue(collapsed.performAction(AccessibilityNodeInfo.ACTION_CLICK))
                    // Accessibility exposes the control before the compositor presents the expanded card.
                    val palette = AppAppearance.current(context).capsulePalette
                    val faceColors = setOf(palette.surface, palette.wellBg, palette.bookWellBg, palette.bookSelectedBg)
                    val bounds = Rect()
                    val deadline = SystemClock.uptimeMillis() + 3500
                    var painted = false
                    do {
                        val collapse = overlayNode("收起面板")
                        requireNotNull(collapse.window).getBoundsInScreen(bounds)
                        val frame = displayFrame()
                        if (bounds.intersect(0, 0, frame.width, frame.height)) {
                            var face = 0
                            var ink = 0
                            for (y in bounds.top until bounds.bottom step 4) for (x in bounds.left until bounds.right step 4) {
                                val pixel = frame.getPixel(x, y)
                                if (pixel in faceColors) face++
                                if (pixel == palette.ink || pixel == palette.expenseInk || pixel == palette.incomeInk) ink++
                            }
                            painted = face > 100 && ink > 4
                            if (painted) capture("expanded", frame)
                        }
                        frame.recycle()
                        if (!painted) SystemClock.sleep(50)
                    } while (!painted && SystemClock.uptimeMillis() < deadline)
                    assertTrue("No rendered Toy Story capsule in the Android display", painted)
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
