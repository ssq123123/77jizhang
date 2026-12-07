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
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RemoteViews
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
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
class B612SurfaceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext

    private fun capture(name: String, bitmap: Bitmap) {
        File(context.cacheDir, "b612-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    private fun findWebView(view: View): WebView? = when (view) {
        is WebView -> view
        is ViewGroup -> (0 until view.childCount).firstNotNullOfOrNull { findWebView(view.getChildAt(it)) }
        else -> null
    }

    private fun awaitLedgerFrame(activity: MainActivity) {
        val drawn = CountDownLatch(1)
        val until = SystemClock.uptimeMillis() + 12_000
        var requested = false
        while (SystemClock.uptimeMillis() < until && drawn.count != 0L) {
            instrumentation.runOnMainSync {
                val web = findWebView(activity.window.decorView)
                if (!requested && web != null && web.progress == 100 && web.contentHeight > 0) {
                    requested = true
                    web.postVisualStateCallback(23L, object : WebView.VisualStateCallback() {
                        override fun onComplete(requestId: Long) = drawn.countDown()
                    })
                }
            }
            drawn.await(100, TimeUnit.MILLISECONDS)
        }
        assertEquals("Real WebView was not drawn before the overlay capture", 0L, drawn.count)
    }

    @Test fun roseTracksLocalSavings() {
        val qaBook = InstrumentationRegistry.getArguments().getString("b612QaBook")
        assumeNotNull("Run only against the explicitly selected local QA account", qaBook)
        val store = (context.applicationContext as LedgerApp).store
        check(BuildConfig.SUPABASE_URL == "http://127.0.0.1:54321" && qaBook == store.databaseName)
        check(AppAppearance.current(context).id == "theme-23")
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as MainActivity
        awaitLedgerFrame(activity)
        val web = requireNotNull(findWebView(activity.window.decorView))
        val ui = instrumentation.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        fun js(expression: String): String {
            val done = CountDownLatch(1)
            var result = ""
            instrumentation.runOnMainSync { web.evaluateJavascript(expression) { result = it; done.countDown() } }
            check(done.await(8, TimeUnit.SECONDS)) { "WebView did not answer" }
            return result
        }
        fun until(checkJs: String) {
            val deadline = SystemClock.uptimeMillis() + 7000
            while (SystemClock.uptimeMillis() < deadline) {
                if (js(checkJs) == "true") return
                SystemClock.sleep(80)
            }
            error("Expected on the real page: $checkJs")
        }
        val db = store.writableDatabase
        val uid = UUID.randomUUID().toString()
        val movement = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        // Write only this fixture and its unlinked deposit. No real account or existing goal is modified.
        try {
            db.execSQL("""INSERT INTO wishes(uid,name,target,icon,mode,remind,is_pinned,sort_order,saved_cents,created_at,updated_at)
                VALUES(?,'玫瑰花房',10000,'gift','FREE',0,1,(SELECT coalesce(min(sort_order),0)-1 FROM wishes),0,?,?)""", arrayOf<Any>(uid,now,now))
            val goalId = db.rawQuery("SELECT id FROM wishes WHERE uid=?", arrayOf(uid)).use { it.moveToFirst(); it.getLong(0) }
            for ((pct, stage) in listOf(0 to 0, 50 to 3, 100 to 5)) {
                if (pct > 0) {
                    db.beginTransaction()
                    try {
                        if (pct == 50) db.execSQL("""INSERT INTO wish_records(uid,wish_id,record_type,amount_cents,created_at,updated_at)
                            VALUES(?,?,'DEPOSIT',5000,?,?)""", arrayOf<Any>(movement,goalId,now,now))
                        else db.execSQL("UPDATE wish_records SET amount_cents=10000 WHERE uid=? AND wish_id=?", arrayOf<Any>(movement,goalId))
                        db.execSQL("UPDATE wishes SET saved_cents=? WHERE uid=?", arrayOf<Any>(pct*100,uid))
                        db.setTransactionSuccessful()
                    } finally { db.endTransaction() }
                }
                js("go('home');refresh(true)")
                until("ledgerView.summary.plans.goals[0].id===$goalId && document.querySelector('#plan-goals progress').value===$pct && document.querySelector('#home [data-service=wishes] img').src.includes('/rose-$stage.webp')")
                js("document.querySelector('#home .hub-service[data-service=wishes]').click()")
                val card = "#ws-body [data-ws-goal=\"$goalId\"]"
                until("document.querySelector('$card .ws-pct') && getComputedStyle(document.querySelector('$card .ws-pct'),'::before').backgroundImage.includes('/rose-$stage.webp')")
                js("document.querySelector('$card').click()")
                val badge = "getComputedStyle(document.querySelector('#ws-body .ws-milestone-pct'),'::before').backgroundImage"
                until("document.querySelector('#ws-body .ws-milestone-pct') && JSON.parse($badge.slice(4,-1)) === new URL('themes/theme-23/assets/objects/rose-$stage.webp',document.baseURI).href")
                js("window.b612ProofImage=new Image();b612ProofImage.src=JSON.parse($badge.slice(4,-1))")
                until("b612ProofImage.complete && b612ProofImage.naturalWidth > 0")
                if (pct > 0) {
                    awaitLedgerFrame(activity)
                    SystemClock.sleep(400)
                    capture("rose-$pct", requireNotNull(ui.takeScreenshot()))
                }
            }
        } finally {
            db.beginTransaction()
            try {
                db.delete("wish_records","uid=?", arrayOf(movement))
                db.delete("wishes","uid=?", arrayOf(uid))
                db.setTransactionSuccessful()
            } finally { db.endTransaction() }
            js("go('home');refresh(true)")
        }
    }

    @Test fun providerCanvasesAndBanner() {
        val appearance = AppAppearance.current(context)
        assumeTrue("Select B612 星球玫瑰手账 before checking its device surfaces", appearance.id == "theme-23")
        assumeTrue("Keep a user's explicit alternate widget skin", WidgetSharedSupport.selectedSkin(context) == WidgetSkin.B612_ROSE)
        assertEquals(WidgetSkin.B612_ROSE, WidgetSharedSupport.effectiveSkin(context))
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
        assumeTrue("Select B612 星球玫瑰手账 before checking its overlay", AppAppearance.current(context).id == "theme-23")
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
        val activity = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as MainActivity
        awaitLedgerFrame(activity)
        val deadline = SystemClock.uptimeMillis() + 5000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(100)
        val service = ScreenCaptureService.current
        val banner = RecognitionBanner(requireNotNull(service))
        try {
            banner.show("正在识别", loading = true)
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
