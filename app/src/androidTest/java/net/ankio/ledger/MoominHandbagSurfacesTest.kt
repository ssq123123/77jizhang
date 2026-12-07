package net.ankio.ledger

import android.app.UiAutomation
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MoominHandbagSurfacesTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val app get() = runner.targetContext
    private fun shot(name: String, bitmap: Bitmap) {
        File(app.cacheDir, "moomin39-$name.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun widgetsFromSelectedDeviceTheme() {
        assertEquals("theme-39", AppAppearance.current(app).id)
        assertEquals(WidgetSkin.MOOMIN_HANDBAG, WidgetSharedSupport.effectiveSkin(app))
        fun capture(name: String, panel: RemoteViews, image: Int, action: Int) {
            runner.runOnMainSync {
                val root = panel.apply(app, FrameLayout(app))
                assertTrue(!root.findViewById<View>(action).contentDescription.isNullOrBlank())
                shot(name, (root.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
            }
        }
        capture("budget", BudgetAppWidgetProvider.buildRemoteViews(app, BudgetAppWidgetProvider.readWidgetState(app)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        capture("compact", CompactRecordAppWidgetProvider.buildRemoteViews(app, CompactRecordAppWidgetProvider.readWidgetState(app)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        capture("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(app, QuickTapAppWidgetProvider.readWidgetState(app)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
    }

    private fun withRecognition(check: (UiAutomation, RecognitionBanner) -> Unit) {
        assertEquals("theme-39", AppAppearance.current(app).id)
        val ui = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        ui.serviceInfo = ui.serviceInfo.apply { flags = flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS }
        val end = SystemClock.uptimeMillis() + 45000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < end) SystemClock.sleep(100)
        val banner = RecognitionBanner(requireNotNull(ScreenCaptureService.current) { "系统识别服务未连接" })
        val launcher = ParcelFileDescriptor.AutoCloseInputStream(ui.executeShellCommand("cmd role get-role-holders android.app.role.HOME"))
            .bufferedReader().use { requireNotNull(it.readLine()).trim() }
        app.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val ready = SystemClock.uptimeMillis() + 6000
        while (ui.rootInActiveWindow?.packageName?.toString() != launcher && SystemClock.uptimeMillis() < ready) SystemClock.sleep(100)
        assertEquals(launcher, ui.rootInActiveWindow?.packageName?.toString())
        ui.waitForIdle(350, 4000)
        try { check(ui, banner) } finally { runner.runOnMainSync { banner.close() } }
    }

    private fun frame(ui: UiAutomation): Bitmap =
        ParcelFileDescriptor.AutoCloseInputStream(ui.executeShellCommand("screencap -p")).use {
            requireNotNull(BitmapFactory.decodeStream(it))
        }

    @Test fun loadingFeedbackOnLauncher() = withRecognition { ui, banner ->
        val baseline = frame(ui)
        // A window may be attached before its opening animation has produced a composited frame.
        fun textAndIllustrationVisible(image: Bitmap): Boolean {
            var ink = 0
            for (y in 0 until image.height / 6 step 3) for (x in image.width / 4 until image.width * 3 / 4 step 3) {
                val after = android.graphics.Color.green(image.getPixel(x, y))
                if (after < 155 && android.graphics.Color.green(baseline.getPixel(x, y)) - after > 55) ink++
            }
            return ink >= 65
        }
        try {
            banner.show("正在识别", loading = true)
            val deadline = SystemClock.uptimeMillis() + 5000
            var captured = false
            do {
                SystemClock.sleep(100)
                val image = frame(ui)
                try {
                    if (banner.attached && textAndIllustrationVisible(image)) {
                        shot("recognition", image)
                        captured = true
                    }
                } finally { image.recycle() }
            } while (!captured && SystemClock.uptimeMillis() < deadline)
            assertTrue("桌面未绘制识别提示：${banner.diagnostics()}", captured)
        } finally { baseline.recycle() }
    }

    @Test fun recognitionOnExistingBill() = withRecognition { ui, banner ->
        fun capture(name: String) {
            val image = frame(ui)
            try { shot(name, image) } finally { image.recycle() }
        }
        fun control(label: String): AccessibilityNodeInfo {
            val end = SystemClock.uptimeMillis() + 4000
            do {
                for (window in ui.windows.filter { it.type == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY }) {
                    window.root?.findAccessibilityNodeInfosByText(label)?.firstOrNull {
                        it.isVisibleToUser && it.isClickable
                    }?.let { return it }
                }
                SystemClock.sleep(60)
            } while (SystemClock.uptimeMillis() < end)
            error("原生浮层没有显示：$label")
        }
        val store = (app.applicationContext as LedgerApp).store
        val bill = requireNotNull(store.all().firstOrNull {
            it.bookUid == store.activeBookUid() && it.state == RecordState.POSTED &&
                it.bill.direction != null && it.bill.amountCents != null
        }) { "当前验收账本没有已入账记录" }
        banner.show("已记账", recordId = bill.id)
        SystemClock.sleep(500)
        assertTrue(banner.diagnostics().toString(), banner.attached)
        if ((app.applicationContext as LedgerApp).channels.capsuleConfig().mode != InteractiveCapsuleModel.MODE_MINIMAL) {
            val expand = control("点击展开快捷修改")
            capture("capsule")
            assertTrue(expand.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            control("收起面板")
            ui.waitForIdle(300, 3000)
            capture("expanded")
        } else capture("capsule")
    }
}
