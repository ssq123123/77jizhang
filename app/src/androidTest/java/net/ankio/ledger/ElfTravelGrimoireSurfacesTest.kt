package net.ankio.ledger

import android.graphics.BitmapFactory
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import net.ankio.ledger.ui.theme.AppAppearance
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.elftravelgrimoire.ElfTravelGrimoireAppearance
import net.ankio.ledger.ui.widget.BudgetAppWidgetProvider
import net.ankio.ledger.ui.widget.CompactRecordAppWidgetProvider
import net.ankio.ledger.ui.widget.QuickTapAppWidgetProvider
import net.ankio.ledger.ui.widget.ThemeTwoWidgetRenderer
import net.ankio.ledger.ui.widget.WidgetSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ElfTravelGrimoireSurfacesTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val app get() = runner.targetContext

    @Test fun nativeFolioAndThreeWidgetFormatsUsePackagedArt() {
        val appearance = ElfTravelGrimoireAppearance
        val skin = WidgetSkin.ELF_TRAVEL_GRIMOIRE
        assertTrue(AppAppearance.isVipRequired(appearance.id))
        assertEquals(appearance.id, skin.themePack)
        assertEquals("elf_travel_grimoire", skin.id)
        val base = "web/themes/${appearance.id}/assets"
        listOf("objects/widget-mark.webp", "objects/widget-add.webp", "objects/widget-voice.webp",
            "category-icons/photography.png", "category-icons/dining.png").forEach { file ->
            app.assets.open("$base/$file").use { assertNotNull(file, BitmapFactory.decodeStream(it)) }
        }
        runner.runOnMainSync {
            NativePanelId.entries.forEach { surface ->
                val panel = appearance.panel(app, surface, surface.name, "")
                val heading = requireNotNull(panel.content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                assertNotNull((heading.getChildAt(0) as ImageView).drawable)
                panel.dismiss()
            }
            for (loading in listOf(false, true)) {
                val banner = appearance.recognitionBanner(app, "识别账单", loading) as LinearLayout
                assertNotNull((banner.getChildAt(0) as ImageView).drawable)
            }
            assertNotNull(appearance.backupConfirmation(app).create())
        }
        listOf(
            ThemeTwoWidgetRenderer.renderCompact2x2(app, CompactRecordAppWidgetProvider.readWidgetState(app), skinOverride = skin),
            ThemeTwoWidgetRenderer.renderBudget4x2(app, BudgetAppWidgetProvider.readWidgetState(app), skinOverride = skin),
            ThemeTwoWidgetRenderer.renderQuickTap4x1(app, QuickTapAppWidgetProvider.readWidgetState(app), skinOverride = skin),
        ).forEach { assertTrue(it.width > 0 && it.height > 0); it.recycle() }
    }
}
