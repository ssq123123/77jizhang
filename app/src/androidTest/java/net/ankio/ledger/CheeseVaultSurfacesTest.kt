package net.ankio.ledger

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.UiAutomation
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RemoteViews
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import net.ankio.ledger.capture.InteractiveCapsuleModel
import net.ankio.ledger.capture.RecognitionBanner
import net.ankio.ledger.capture.ScreenCaptureService
import net.ankio.ledger.core.RecordState
import net.ankio.ledger.ui.theme.AppAppearance
import net.ankio.ledger.ui.theme.twentysixth.CheeseVaultArt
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
class CheeseVaultSurfacesTest {
    private val instrument = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrument.targetContext
    private val skin = WidgetSkin.JERRY_CHEESE_VAULT

    private fun save(name: String, bitmap: Bitmap) {
        File(context.cacheDir, "cheese26-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun providersPaletteAndCategoryIcons() {
        val appearance = AppAppearance.current(context)
        assertEquals("theme-26", appearance.id)
        assertTrue(AppAppearance.isVipRequired(appearance.id))
        assertTrue(appearance.darkSystemIcons)
        assertEquals(0xfffffdf7.toInt(), appearance.capsulePalette.surface)
        assertEquals(WidgetSkin.CLASSIC_PEACH, WidgetSharedSupport.resolveEffectiveSkin(skin, false))
        assertEquals(skin, WidgetSharedSupport.effectiveSkin(context))
        val icons = requireNotNull(context.assets.list(CheeseVaultArt.CATEGORY_DIR)).filter { it.endsWith(".webp") }
        val expected = requireNotNull(context.assets.list(net.ankio.ledger.data.CategoryIcons.ASSETS))
            .filter { it.endsWith(".png") }.map { it.substringBeforeLast('.') }.toSet()
        assertEquals(expected, icons.map { it.substringBeforeLast('.') }.toSet())
        icons.forEach { name ->
            context.assets.open("${CheeseVaultArt.CATEGORY_DIR}/$name").use {
                val info = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeStream(it, null, info)
                assertEquals("image/webp", info.outMimeType)
                assertTrue(name, info.outWidth > 0 && info.outHeight > 0)
            }
        }
        fun widget(name: String, remote: RemoteViews, image: Int, hit: Int) {
            instrument.runOnMainSync {
                val root = remote.apply(context, FrameLayout(context))
                assertTrue(!root.findViewById<View>(hit).contentDescription.isNullOrBlank())
                save(name, (root.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
            }
        }
        widget("budget", BudgetAppWidgetProvider.buildRemoteViews(context, BudgetAppWidgetProvider.readWidgetState(context)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        widget("compact", CompactRecordAppWidgetProvider.buildRemoteViews(context, CompactRecordAppWidgetProvider.readWidgetState(context)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        widget("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(context, QuickTapAppWidgetProvider.readWidgetState(context)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        instrument.runOnMainSync {
            val view = appearance.recognitionBanner(context, "正在识别", true)
            view.measure(View.MeasureSpec.makeMeasureSpec(context.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            view.layout(0, 0, view.measuredWidth, view.measuredHeight)
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            save("banner", bitmap)
        }
    }

    @Test fun recognitionWindowOnDevice() {
        assertEquals("theme-26", AppAppearance.current(context).id)
        val ui = instrument.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        ui.serviceInfo = ui.serviceInfo.apply { flags = flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS }
        // The test never grants accessibility privileges. Enable the app in Android Settings on the acceptance device.
        val end = SystemClock.uptimeMillis() + 75_000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < end) SystemClock.sleep(100)
        val service = requireNotNull(ScreenCaptureService.current) { "在验收设备的系统设置中启用 77记账页面识别" }
        val launcher = ParcelFileDescriptor.AutoCloseInputStream(ui.executeShellCommand("cmd role get-role-holders android.app.role.HOME"))
            .bufferedReader().use { requireNotNull(it.readLine()).trim() }
        context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val ready = SystemClock.uptimeMillis() + 6000
        while (ui.rootInActiveWindow?.packageName?.toString() != launcher && SystemClock.uptimeMillis() < ready) SystemClock.sleep(100)
        assertEquals(launcher, ui.rootInActiveWindow?.packageName?.toString())
        ui.waitForIdle(350, 4000)
        val banner = RecognitionBanner(service)
        fun displayBitmap(): Bitmap =
            ParcelFileDescriptor.AutoCloseInputStream(ui.executeShellCommand("screencap -p")).use {
                requireNotNull(BitmapFactory.decodeStream(it))
            }
        fun captureDisplay(name: String) {
            val frame = displayBitmap()
            try { save(name, frame) } finally { frame.recycle() }
        }
        fun showsCheeseBook(before: Bitmap, frame: Bitmap): Boolean {
            // Only the top-centre overlay changes. Attachment alone can precede its first composited frame.
            var goldenPixels = 0
            for (y in 0 until frame.height/6 step 3) for (x in frame.width/4 until frame.width*3/4 step 3) {
                val now = frame.getPixel(x,y)
                if (Color.red(now) > 175 && Color.green(now) in 95..225 && Color.blue(now) < 108 &&
                    Color.blue(before.getPixel(x,y)) - Color.blue(now) > 35) goldenPixels++
            }
            return goldenPixels >= 24
        }
        fun control(label: String): AccessibilityNodeInfo {
            val deadline = SystemClock.uptimeMillis() + 3000
            do {
                for (window in ui.windows.filter { it.type == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY }) {
                    window.root?.findAccessibilityNodeInfosByText(label)?.firstOrNull { it.isVisibleToUser && it.isClickable }?.let { return it }
                }
                SystemClock.sleep(50)
            } while (SystemClock.uptimeMillis() < deadline)
            error("No visible capsule control: $label")
        }
        try {
            val baseline = displayBitmap()
            banner.show("正在识别", loading = true)
            val until = SystemClock.uptimeMillis() + 3000
            while (!banner.attached && SystemClock.uptimeMillis() < until) SystemClock.sleep(40)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            SystemClock.sleep(480) // The production entrance animation lasts 440 ms.
            var frame = displayBitmap()
            val drawnBy = SystemClock.uptimeMillis() + 2000
            try {
                while (!showsCheeseBook(baseline, frame) && SystemClock.uptimeMillis() < drawnBy) {
                    frame.recycle()
                    SystemClock.sleep(80)
                    frame = displayBitmap()
                }
                assertTrue("Cheese book not visible on the launcher", showsCheeseBook(baseline, frame))
                save("recognition-window", frame)
            } finally { baseline.recycle(); frame.recycle() }
            val app = context.applicationContext as LedgerApp
            assertTrue("Choose interactive recognition on the acceptance device", app.channels.capsuleConfig().mode != InteractiveCapsuleModel.MODE_MINIMAL)
            val record = requireNotNull(app.store.all().firstOrNull {
                it.bookUid == app.store.activeBookUid() && it.state == RecordState.POSTED && it.bill.amountCents != null && it.bill.direction != null
            }) { "Post a bill in the active acceptance ledger" }
            banner.show("已记账", recordId = record.id)
            val collapsed = control("点击展开快捷修改")
            captureDisplay("capsule-collapsed")
            assertTrue(collapsed.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            control("收起面板")
            ui.waitForIdle(300, 3000)
            captureDisplay("capsule-expanded")
        } finally {
            instrument.runOnMainSync { banner.close() }
        }
    }
}
