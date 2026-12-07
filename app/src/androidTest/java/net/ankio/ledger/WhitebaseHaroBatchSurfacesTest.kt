package net.ankio.ledger

import android.content.Context
import android.graphics.BitmapFactory
import android.view.ContextThemeWrapper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import net.ankio.ledger.ui.theme.AppAppearance
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.whitebaseharo.WhitebaseHaroAppearance
import net.ankio.ledger.ui.widget.BudgetAppWidgetProvider
import net.ankio.ledger.ui.widget.CompactRecordAppWidgetProvider
import net.ankio.ledger.ui.widget.QuickTapAppWidgetProvider
import net.ankio.ledger.ui.widget.ThemeTwoWidgetRenderer
import net.ankio.ledger.ui.widget.WidgetSharedSupport
import net.ankio.ledger.ui.widget.WidgetSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WhitebaseHaroBatchSurfacesTest {
    @Test
    fun registeredPacksDrawWithRealWidgetStateWithoutChangingPreferences() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val compact = CompactRecordAppWidgetProvider.readWidgetState(ctx)
        val budget = BudgetAppWidgetProvider.readWidgetState(ctx)
        val quick = QuickTapAppWidgetProvider.readWidgetState(ctx)
        val ids = listOf(
            "theme-konoha-frog-purse",
            "theme-elf-travel-grimoire",
            "theme-wisteria-charcoal-ledger",
            "theme-duo-green-ledger",
            "theme-corner-cutlet-bank",
            "theme-acrylic-heart-vault",
            "theme-whitebase-haro",
            "theme-changan-crystal-vault",
            "theme-arles-sunflowers",
            "theme-zitan-curio-vault",
        )
        for (id in ids) {
            assertTrue(id, AppAppearance.isVipRequired(id))
            val skin = requireNotNull(WidgetSkin.selectedOrPackDefault(null, id))
            assertEquals(id.removePrefix("theme-").replace('-', '_'), skin.id)
            assertEquals(skin, WidgetSkin.fromId(skin.id))
            assertEquals(WidgetSkin.MINT_SODA, WidgetSkin.selectedOrPackDefault("mint_soda", id))
            assertEquals(WidgetSkin.CLASSIC_PEACH, WidgetSharedSupport.resolveEffectiveSkin(skin, false))
            assertEquals(skin, WidgetSharedSupport.resolveEffectiveSkin(skin, true))
            for (file in listOf("objects/widget-mark.webp", "objects/widget-add.webp", "objects/widget-voice.webp",
                "category-icons/photography.png", "category-icons/default.png")) {
                ctx.assets.open("web/themes/$id/assets/$file").use { fileStream ->
                    val bitmap = requireNotNull(BitmapFactory.decodeStream(fileStream)) { "$id/$file" }
                    bitmap.recycle()
                }
            }
            for (bitmap in listOf(
                ThemeTwoWidgetRenderer.renderCompact2x2(ctx, compact, skinOverride = skin),
                ThemeTwoWidgetRenderer.renderBudget4x2(ctx, budget, skinOverride = skin),
                ThemeTwoWidgetRenderer.renderQuickTap4x1(ctx, quick, skinOverride = skin),
            )) {
                assertTrue(id, bitmap.width > 0 && bitmap.height > 0 && bitmap.getPixel(bitmap.width / 2, bitmap.height / 2) != 0)
                bitmap.recycle()
            }
        }
    }

    @Test
    fun nativePanelsRecognitionAndConfirmationUseWhitebaseArt() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val appearance = WhitebaseHaroAppearance
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val themed = ContextThemeWrapper(ctx, appearance.windowStyle)
            for (surface in NativePanelId.entries) {
                val panel = appearance.panel(themed, surface, "整备记录", "")
                assertTrue(panel.ink == appearance.capsulePalette.ink)
                panel.dismiss()
            }
            assertNotNull(appearance.recognitionBanner(themed, "正在识别", true))
            assertNotNull(appearance.recognitionBanner(themed, "已识别", false))
            appearance.backupConfirmation(themed).create().dismiss()
        }
    }
}
