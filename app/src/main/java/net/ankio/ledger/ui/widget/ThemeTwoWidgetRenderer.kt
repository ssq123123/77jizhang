package net.ankio.ledger.ui.widget

import android.appwidget.AppWidgetManager
import net.ankio.ledger.ui.theme.seventh.JourneyWestArt
import net.ankio.ledger.ui.theme.eighth.RiftShopArt
import net.ankio.ledger.ui.theme.thirteenth.PokemonCenterArt
import net.ankio.ledger.ui.theme.twelfth.CloudPatisserieArt
import net.ankio.ledger.ui.theme.tenth.MahjongArt
import net.ankio.ledger.ui.theme.seventeenth.BellsIslandArt
import net.ankio.ledger.ui.theme.twentieth.WorldBankArt
import net.ankio.ledger.ui.theme.eighteenth.HyruleArt
import net.ankio.ledger.ui.theme.twentythird.B612Art
import net.ankio.ledger.ui.theme.twentysecond.MisaeArt
import net.ankio.ledger.ui.theme.twentyfirst.TopazArt
import net.ankio.ledger.ui.theme.twentyseventh.PeanutVaultArt
import net.ankio.ledger.ui.theme.twentyseventh.PeanutVaultWidget
import net.ankio.ledger.ui.theme.thirtythird.VillageTillArt
import net.ankio.ledger.ui.theme.thirtysixth.StarryArt
import net.ankio.ledger.ui.theme.fortyeighth.ArendelleArt
import net.ankio.ledger.ui.theme.fortyninth.CampD20Art
import net.ankio.ledger.ui.theme.fiftysecond.ShohokuArt
import net.ankio.ledger.ui.theme.fortyseventh.ChuntianArt
import net.ankio.ledger.ui.theme.fortysixth.KairoArt
import net.ankio.ledger.ui.theme.fortyfifth.BrickVaultArt
import net.ankio.ledger.ui.theme.fortieth.MendlArt
import net.ankio.ledger.ui.theme.fortythird.YorozuyaArt
import net.ankio.ledger.ui.theme.fiftyseventh.SeineMenuArt
import net.ankio.ledger.ui.theme.fiftyeighth.DunhuangArt
import net.ankio.ledger.ui.theme.fiftieth.PixiuArt
import net.ankio.ledger.ui.theme.fiftyfourth.ButterbearArt
import net.ankio.ledger.ui.theme.fiftysixth.WonkaArt
import net.ankio.ledger.ui.theme.fiftythird.SubwayBoardArt
import net.ankio.ledger.ui.theme.fiftyfirst.UncleVaultArt
import net.ankio.ledger.ui.theme.fiftyfifth.OnsenArt
import net.ankio.ledger.ui.theme.fortysecond.NyankoArt
import net.ankio.ledger.ui.theme.fortyfourth.CarrotArt
import net.ankio.ledger.ui.theme.fortyfirst.TangerineArt
import net.ankio.ledger.ui.theme.thirtyseventh.EggyIslandArt
import net.ankio.ledger.ui.theme.thirtyfourth.JuxialouArt
import net.ankio.ledger.ui.theme.thirtyfourth.JuxialouWidget
import net.ankio.ledger.ui.theme.grassland.GrasslandArt
import net.ankio.ledger.ui.theme.thirtyninth.MoominInk
import net.ankio.ledger.ui.theme.thirtieth.KirbyMochiArt
import net.ankio.ledger.ui.theme.thirtyfirst.BanchoArt
import net.ankio.ledger.ui.theme.thirtysecond.MoonLabArt
import net.ankio.ledger.ui.theme.thirtyfifth.CourtArt
import net.ankio.ledger.ui.theme.thirtieth.KirbyMochiWidget
import net.ankio.ledger.ui.theme.twentyfourth.MoleManorArt
import net.ankio.ledger.ui.theme.twentyfifth.ToyStoryArt
import net.ankio.ledger.ui.theme.twentyfifth.ToyStoryWidget
import net.ankio.ledger.ui.theme.twentyninth.SakuraJournalArt
import net.ankio.ledger.ui.theme.twentyninth.SakuraJournalWidget
import net.ankio.ledger.ui.theme.twentyeighth.PawpsicleStandArt
import net.ankio.ledger.ui.theme.twentyeighth.PawpsicleStandWidget
import net.ankio.ledger.ui.theme.twentysixth.CheeseVaultArt
import net.ankio.ledger.ui.theme.twentysixth.CheeseVaultWidget
import net.ankio.ledger.ui.theme.nineteenth.EmeraldExchangeArt
import net.ankio.ledger.ui.theme.fourteenth.MarigoldArt
import net.ankio.ledger.ui.theme.sixteenth.PalaceArt
import net.ankio.ledger.ui.theme.fifteenth.TongfuArt
import net.ankio.ledger.ui.theme.eleventh.WeedingArt
import net.ankio.ledger.ui.theme.ninth.BeikaOfficeArt
import net.ankio.ledger.ui.theme.fifth.PocketFarmArt
import net.ankio.ledger.ui.theme.sixth.QqFarmArt
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.text.TextPaint
import android.text.TextUtils
import android.util.LruCache
import android.util.SizeF
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

object ThemeTwoWidgetRenderer {
    const val MAX_BITMAP_BYTES = 560_000
    private const val STICKER_ASSET_DIR = "web/themes/theme-2/assets/category-icons"
    private const val STICKER_ASSET_DIR_T3 = "web/themes/theme-3/assets/category-icons"

    // Authoritative Theme 2 ("奶油蜜桃软糖风") Color Tokens
    const val COLOR_CANVAS_BASE = 0xFFFFFBF7.toInt()
    const val COLOR_SURFACE = 0xFFFFFFFF.toInt()
    const val COLOR_SURFACE_TRANSLUCENT = 0xB8FFFFFF.toInt()
    const val COLOR_GLOW_PEACH = 0xBDFFE7E6.toInt()
    const val COLOR_GLOW_CREAM = 0xBDFFF3DE.toInt()
    const val COLOR_WELL = 0xFFF7F4F1.toInt()
    const val COLOR_WHITE_RIM = 0xF2FFFFFF.toInt()
    const val COLOR_OUTER_HAIRLINE = 0x1232231C.toInt()

    const val COLOR_INK = 0xFF221B18.toInt()
    const val COLOR_INK_2 = 0xFF5E534D.toInt()
    const val COLOR_MUTED = 0xFF8C8079.toInt()
    const val COLOR_DEC_INK = 0x85221B18.toInt()

    const val COLOR_ACCENT = 0xFFEA5E44.toInt()
    const val COLOR_ACCENT_DEC = 0x8FEA5E44.toInt()
    const val COLOR_ACCENT_SOFT = 0xFFFFF0EA.toInt()
    const val COLOR_ACCENT_BORDER = 0x52FA765C.toInt()
    const val COLOR_DAILY_PILL = 0xFFFFF2EC.toInt()
    const val COLOR_PEACH_BG = 0xFFFFE4DE.toInt()
    const val COLOR_PEACH_INK = 0xFFC84B36.toInt()
    const val COLOR_CTA_START = 0xFFFFA062.toInt()
    const val COLOR_CTA_END = 0xFFFA6552.toInt()
    const val COLOR_CTA_GLOW = 0x50FA6552.toInt()

    const val COLOR_MINT_BG = 0xFFDCF5EA.toInt()
    const val COLOR_MINT_INK = 0xFF237855.toInt()

    const val HEATMAP_MINT = 0xFF55C996.toInt()
    const val HEATMAP_PEACH = 0xFFFFC2B4.toInt()
    const val HEATMAP_CORAL = 0xFFFA6552.toInt()
    const val HEATMAP_FUTURE = 0xFFEDE7E2.toInt()

    private val stickerCache = object : LruCache<String, Bitmap>(16) {
        override fun sizeOf(key: String, value: Bitmap): Int = 1
    }

    /**
     * Pure JVM-testable resolution planner ensuring ARGB_8888 RemoteViews bitmaps stay strictly
     * under [maxBytes] (560 KB) while preserving exact aspect ratio and crisp anti-aliased scaling.
     */
    fun computeSafeCanvasSize(
        widthDp: Int,
        heightDp: Int,
        density: Float,
        maxBytes: Int = MAX_BITMAP_BYTES,
    ): Pair<Int, Int> {
        val safeW = widthDp.coerceIn(64, 520)
        val safeH = heightDp.coerceIn(48, 420)
        val safeDensity = density.coerceIn(1.0f, 2.25f)

        var pxW = (safeW * safeDensity).toInt().coerceAtLeast(64)
        var pxH = (safeH * safeDensity).toInt().coerceAtLeast(48)
        val maxPixels = (maxBytes / 4).coerceAtLeast(64 * 48)
        val totalPixels = pxW.toLong() * pxH.toLong()
        if (totalPixels > maxPixels.toLong()) {
            val scale = sqrt(maxPixels.toDouble() / totalPixels.toDouble())
            pxW = floor(pxW * scale).toInt().coerceAtLeast(64)
            pxH = floor(pxH * scale).toInt().coerceAtLeast(48)
            while (pxW.toLong() * pxH.toLong() * 4L > maxBytes && pxW > 64 && pxH > 48) {
                pxW -= 1
                pxH = (pxW.toDouble() * safeH / safeW).toInt().coerceAtLeast(48)
            }
        }
        return pxW to pxH
    }

    fun resolveDimensionFromBounds(
        isPortrait: Boolean,
        minWidth: Int,
        maxWidth: Int,
        minHeight: Int,
        maxHeight: Int,
        sizeCandidates: List<Pair<Float, Float>> = emptyList(),
        defaultW: Int,
        defaultH: Int,
        clampMinW: Int,
        clampMaxW: Int,
        clampMinH: Int,
        clampMaxH: Int,
    ): Pair<Int, Int> {
        val validSizes = sizeCandidates.filter { it.first > 0f && it.second > 0f }
        if (validSizes.isNotEmpty()) {
            val chosen = if (isPortrait) {
                validSizes.minByOrNull { it.first / it.second }
            } else {
                validSizes.maxByOrNull { it.first / it.second }
            }
            if (chosen != null) {
                return chosen.first.roundToInt().coerceIn(clampMinW, clampMaxW) to
                    chosen.second.roundToInt().coerceIn(clampMinH, clampMaxH)
            }
        }
        val rawW = if (isPortrait) minWidth else if (maxWidth > 0) maxWidth else minWidth
        val rawH = if (isPortrait) {
            if (maxHeight > 0) maxHeight else minHeight
        } else {
            minHeight
        }
        val resolvedW = if (rawW > 0) rawW.coerceIn(clampMinW, clampMaxW) else defaultW
        val resolvedH = if (rawH > 0) rawH.coerceIn(clampMinH, clampMaxH) else defaultH
        return resolvedW to resolvedH
    }

    fun extractWidgetSizeDp(
        context: Context,
        options: Bundle?,
        defaultW: Int,
        defaultH: Int,
        minW: Int,
        maxW: Int,
        minH: Int,
        maxH: Int,
    ): Pair<Int, Int> {
        if (options == null) return defaultW to defaultH
        val isPortrait = context.resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE
        val sizeCandidates: List<Pair<Float, Float>> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching {
                val list = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    options.getParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES, SizeF::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    options.getParcelableArrayList<SizeF>(AppWidgetManager.OPTION_APPWIDGET_SIZES)
                }
                list?.map { it.width to it.height }.orEmpty()
            }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        return resolveDimensionFromBounds(
            isPortrait = isPortrait,
            minWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0),
            maxWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0),
            minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0),
            maxHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0),
            sizeCandidates = sizeCandidates,
            defaultW = defaultW,
            defaultH = defaultH,
            clampMinW = minW,
            clampMaxW = maxW,
            clampMinH = minH,
            clampMaxH = maxH,
        )
    }

    fun renderCompact2x2(
        context: Context,
        state: CompactWidgetState,
        widthDp: Int = 171,
        heightDp: Int = 176,
        skinOverride: WidgetSkin? = null,
    ): Bitmap {
        val skin = skinOverride ?: WidgetSharedSupport.effectiveSkin(context)
        val density = context.resources.displayMetrics.density
        val (pxW, pxH) = computeSafeCanvasSize(widthDp, heightDp, density)
        val bitmap = Bitmap.createBitmap(pxW, pxH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val w = pxW.toFloat()
        val h = pxH.toFloat()
        val u = min(w / widthDp.toFloat().coerceAtLeast(64f), h / heightDp.toFloat().coerceAtLeast(64f))
        fun dp(v: Float) = v * u

        val radius = dp(26f).coerceAtMost(min(w, h) * 0.22f)
        val cardRect = RectF(0f, 0f, w, h)
        val clipPath = Path().apply { addRoundRect(cardRect, radius, radius, Path.Direction.CW) }

        canvas.save()
        canvas.clipPath(clipPath)
        drawCreamPeachBase(canvas, w, h, ::dp, skin)
        skin.themePack?.let { pack ->
            val size = min(cardRect.height() * .72f, cardRect.width() * .35f)
            drawPackImage(context, canvas, pack, "objects/widget-mark.webp", cardRect.right - size * .62f, cardRect.centerY(), size, 64)
        }
        if (skin == WidgetSkin.POKEMON_CENTER) PokemonCenterArt.station(context, canvas, cardRect)
        if (skin == WidgetSkin.MAHJONG) MahjongArt.watermark(context, canvas, cardRect)
        if (skin == WidgetSkin.BELLS_ISLAND) BellsIslandArt.watermark(context, canvas, cardRect, "nook")
        if (skin == WidgetSkin.WORLD_PROPERTY_BANK) WorldBankArt.background(context, canvas, cardRect, "hotel")
        if (skin == WidgetSkin.HYRULE_RUPEES) HyruleArt.hillside(context, canvas, cardRect)
        if (skin == WidgetSkin.EMERALD_EXCHANGE) EmeraldExchangeArt.landscape(context, canvas, cardRect)
        if (skin == WidgetSkin.MARIGOLD_YARD) MarigoldArt.garden(context, canvas, cardRect)
        if (skin == WidgetSkin.TOPAZ_NUMBY) TopazArt.watermark(context, canvas, cardRect)
        if (skin == WidgetSkin.MISAE_CHOCOBI) MisaeArt.watermark(context, canvas, cardRect, "budget")
        if (skin == WidgetSkin.ANYA_PEANUT_VAULT) PeanutVaultWidget.watermark(context, canvas, cardRect, "budget")
        if (skin == WidgetSkin.VILLAGE_TILL) VillageTillArt.backdrop(context, canvas, cardRect, "journal")
        if (skin == WidgetSkin.STARRY_PAYDAY) StarryArt.ticket(context, canvas, cardRect, "hitori")
        if (skin == WidgetSkin.ARENDELLE_CRYSTAL) ArendelleArt.watermark(context, canvas, cardRect, "stats")
        if (skin == WidgetSkin.TANGERINE_TREASURY) TangerineArt.watermark(context, canvas, cardRect, "stats")
        if (skin == WidgetSkin.CAMP_D20) CampD20Art.watermark(context, canvas, cardRect, "inn")
        if (skin == WidgetSkin.SHOHOKU_COURT) ShohokuArt.watermark(context, canvas, cardRect, "crossing")
        if (skin == WidgetSkin.CHUNTIAN_CAFE) ChuntianArt.backdrop(context, canvas, cardRect, "postcard")
        if (skin == WidgetSkin.CARROT_DEFENSE) CarrotArt.watermark(context, canvas, cardRect, "flag")
        if (skin == WidgetSkin.NYANKO_BANK) NyankoArt.vignette(context, canvas, cardRect, "cat")
        if (skin == WidgetSkin.ONSEN_PRESIDENT) KairoArt.watermark(context, canvas, cardRect, "stats")
        if (skin == WidgetSkin.BRICK_STUD_VAULT) BrickVaultArt.watermark(context, canvas, cardRect, "stats")
        if (skin == WidgetSkin.MENDL_KEYS) MendlArt.watermark(context, canvas, cardRect, "stats")
        if (skin == WidgetSkin.YOROZUYA_WAVE) YorozuyaArt.watermark(context, canvas, cardRect, "budget")
        if (skin == WidgetSkin.SEINE_MENU) SeineMenuArt.watermark(context, canvas, cardRect, "bistro")
        if (skin == WidgetSkin.DUNHUANG_LOTUS) DunhuangArt.watermark(context, canvas, cardRect, "gate")
        if (skin == WidgetSkin.BUTTERBEAR_BAKERY) ButterbearArt.watermark(context, canvas, cardRect, "cart")
        if (skin == WidgetSkin.PIXIU_JADE) PixiuArt.watermark(context, canvas, cardRect, "station")
        if (skin == WidgetSkin.WONKA_TICKET) WonkaArt.paper(context, canvas, cardRect, "hero")
        if (skin == WidgetSkin.SUBWAY_BOARD) SubwayBoardArt.watermark(context, canvas, cardRect, "platform")
        if (skin == WidgetSkin.UNCLE_ZODIAC) UncleVaultArt.watermark(context, canvas, cardRect, "store")
        if (skin == WidgetSkin.YUZU_ONSEN) OnsenArt.watermark(context, canvas, cardRect, "budget")
        if (skin == WidgetSkin.EGGY_RAINBOW_HOUSE) EggyIslandArt.shelf(context, canvas, cardRect, "books")
        if (skin == WidgetSkin.JUXIALOU_CHEF) JuxialouWidget.porcelain(context, canvas, cardRect, "books")
        if (skin == WidgetSkin.ACE_COURT) CourtArt.watermark(context, canvas, cardRect, "defense")
        if (skin == WidgetSkin.GRASSLAND_PAN) GrasslandArt.vignette(context, canvas, cardRect, "books")
        if (skin == WidgetSkin.BANANA_MOON_LAB) MoonLabArt.plate(context, canvas, cardRect, "wishes")
        if (skin == WidgetSkin.MOOMIN_HANDBAG) MoominInk.wash(context, canvas, cardRect, "books")
        if (skin == WidgetSkin.KIRBY_MOCHI_HOUSE) KirbyMochiWidget.paper(context, canvas, cardRect, "books")
        if (skin == WidgetSkin.BANCHO_SUSHI) BanchoArt.watermark(context, canvas, cardRect, "books")
        if (skin == WidgetSkin.SAKURA_CLEAR_JOURNAL) SakuraJournalWidget.backdrop(context, canvas, cardRect, "pudding")
        if (skin == WidgetSkin.HAMM_CLOUD_BANK) ToyStoryWidget.room(context, canvas, cardRect, "hamm")
        if (skin == WidgetSkin.MOLE_BEAN_BANK) MoleManorArt.backdrop(context, canvas, cardRect, "chef")
        if (skin == WidgetSkin.PAWPSICLE_STAND) PawpsicleStandWidget.backdrop(context, canvas, cardRect, "wallet")
        if (skin == WidgetSkin.JERRY_CHEESE_VAULT) CheeseVaultWidget.backdrop(context, canvas, cardRect, "vault")
        if (skin == WidgetSkin.B612_ROSE) B612Art.paper(context, canvas, cardRect, radius)
        if (skin == WidgetSkin.PALACE_ALLOWANCE) PalaceArt.silk(context, canvas, cardRect)
        if (skin == WidgetSkin.TONGFU_INN) TongfuArt.counter(context, canvas, cardRect)
        if (skin == WidgetSkin.WEEDING) WeedingArt.meadow(context, canvas, cardRect)
        if (skin == WidgetSkin.CLOUD_PATISSERIE) CloudPatisserieArt.decorate(context, canvas, cardRect, "hero")
        if (skin == WidgetSkin.JOURNEY_WEST) JourneyWestArt.landscape(context, canvas, cardRect)

        // Jelly liquid wave layer inside bottom half
        drawJellyEnergyWave(canvas, w, h, state, ::dp, skin)

        val pad = dp(14f)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val textPaint = createTextPaint()

        // Top row: Book chip + Eye toggle button
        val chipH = dp(24f)
        val eyeSize = dp(28f)
        val eyeCx = w - pad - eyeSize / 2f
        val eyeCy = pad + eyeSize / 2f

        val maxChipW = (w - pad * 2f - eyeSize - dp(6f)).coerceAtLeast(dp(56f))
        textPaint.textSize = dp(10.2f)
        textPaint.typeface = Typeface.DEFAULT_BOLD
        val chipTextMaxW = (maxChipW - dp(24f)).coerceAtLeast(dp(24f))
        val clippedBook = TextUtils.ellipsize(state.bookName, textPaint, chipTextMaxW, TextUtils.TruncateAt.END).toString()
        val bookTextW = textPaint.measureText(clippedBook)
        val chipW = (dp(24f) + bookTextW).coerceIn(dp(48f), maxChipW)
        val chipRect = RectF(pad, pad + (eyeSize - chipH) / 2f, pad + chipW, pad + (eyeSize + chipH) / 2f)

        paint.style = Paint.Style.FILL
        paint.shader = null
        paint.color = 0xE6FFFFFF.toInt()
        canvas.drawRoundRect(chipRect, chipH / 2f, chipH / 2f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(0.8f)
        paint.color = 0xF5FFFFFF.toInt()
        canvas.drawRoundRect(chipRect, chipH / 2f, chipH / 2f, paint)

        // Accent dot inside book chip
        paint.style = Paint.Style.FILL
        paint.color = skin.ctaEnd
        if (skin.themePack != null) {
            drawPackImage(context, canvas, skin.themePack, "objects/widget-mark.webp", chipRect.left + dp(10f), chipRect.centerY(), dp(17f))
        } else if (skin == WidgetSkin.QQ_FARM) {
            QqFarmArt.stamp(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(15f))
        } else if (skin == WidgetSkin.POCKET_FARM) {
            PocketFarmArt.stamp(context, canvas, "book", chipRect.left + dp(10f), chipRect.centerY(), dp(14f))
        } else if (skin == WidgetSkin.JOURNEY_WEST) {
            JourneyWestArt.book(context, canvas, chipRect.left + dp(10f), chipRect.centerY(), dp(14f))
        } else if (skin == WidgetSkin.POKEMON_CENTER) {
            PokemonCenterArt.draw(context, canvas, "notebook", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.CLOUD_PATISSERIE) {
            CloudPatisserieArt.draw(context, canvas, "ledger", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.WEEDING) {
            WeedingArt.draw(context, canvas, "notes", chipRect.left + dp(10f), chipRect.centerY(), dp(15f))
        } else if (skin == WidgetSkin.WORLD_PROPERTY_BANK) {
            WorldBankArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.PALACE_ALLOWANCE) {
            PalaceArt.draw(context, canvas, "volume", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.HYRULE_RUPEES) {
            HyruleArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.EMERALD_EXCHANGE) {
            EmeraldExchangeArt.draw(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.MARIGOLD_YARD) {
            MarigoldArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.ANYA_PEANUT_VAULT) {
            PeanutVaultArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.VILLAGE_TILL) {
            VillageTillArt.piece(context, canvas, "journal", chipRect.left + dp(9f), chipRect.centerY(), dp(12.4f))
        } else if (skin == WidgetSkin.STARRY_PAYDAY) {
            StarryArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.ARENDELLE_CRYSTAL) {
            ArendelleArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.TANGERINE_TREASURY) {
            TangerineArt.piece(context, canvas, "logbook", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.CAMP_D20) {
            CampD20Art.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.SHOHOKU_COURT) {
            ShohokuArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.CHUNTIAN_CAFE) {
            ChuntianArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.CARROT_DEFENSE) {
            CarrotArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.NYANKO_BANK) {
            NyankoArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.ONSEN_PRESIDENT) {
            KairoArt.piece(context, canvas, "journal", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.BRICK_STUD_VAULT) {
            BrickVaultArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.YOROZUYA_WAVE) {
            YorozuyaArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.MENDL_KEYS) {
            MendlArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.SEINE_MENU) {
            SeineMenuArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.DUNHUANG_LOTUS) {
            DunhuangArt.piece(context, canvas, "journal", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.BUTTERBEAR_BAKERY) {
            ButterbearArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.PIXIU_JADE) {
            PixiuArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.WONKA_TICKET) {
            WonkaArt.piece(context, canvas, "bill", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.SUBWAY_BOARD) {
            SubwayBoardArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.UNCLE_ZODIAC) {
            UncleVaultArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.YUZU_ONSEN) {
            OnsenArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.EGGY_RAINBOW_HOUSE) {
            EggyIslandArt.piece(context, canvas, "journal", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.JUXIALOU_CHEF) {
            JuxialouArt.piece(context, canvas, "journal", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.ACE_COURT) {
            CourtArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(17f))
        } else if (skin == WidgetSkin.GRASSLAND_PAN) {
            GrasslandArt.piece(context, canvas, "journal", chipRect.left + dp(10f), chipRect.centerY(), dp(17f))
        } else if (skin == WidgetSkin.BANANA_MOON_LAB) {
            MoonLabArt.draw(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(17f))
        } else if (skin == WidgetSkin.BANCHO_SUSHI) {
            BanchoArt.piece(context, canvas, "journal", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.MOOMIN_HANDBAG) {
            MoominInk.piece(context, canvas, "journal", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.KIRBY_MOCHI_HOUSE) {
            KirbyMochiArt.piece(context, canvas, "journal", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.PAWPSICLE_STAND) {
            PawpsicleStandArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(17f))
        } else if (skin == WidgetSkin.SAKURA_CLEAR_JOURNAL) {
            SakuraJournalArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.HAMM_CLOUD_BANK) {
            ToyStoryArt.draw(context, canvas, "journal", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.MOLE_BEAN_BANK) {
            MoleManorArt.piece(context, canvas, "journal", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.JERRY_CHEESE_VAULT) {
            CheeseVaultArt.draw(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.TOPAZ_NUMBY) {
            TopazArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.MISAE_CHOCOBI) {
            MisaeArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.B612_ROSE) {
            B612Art.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.TONGFU_INN) {
            TongfuArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.BELLS_ISLAND) {
            BellsIslandArt.piece(context, canvas, "notebook", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.MAHJONG) {
            MahjongArt.piece(context, canvas, "books", chipRect.left + dp(10f), chipRect.centerY(), dp(16f))
        } else if (skin == WidgetSkin.BEIKA_OFFICE) {
            BeikaOfficeArt.book(context, canvas, chipRect.left + dp(10f), chipRect.centerY(), dp(15f))
        } else if (skin == WidgetSkin.RIFT_SHOP) {
            RiftShopArt.book(context, canvas, chipRect.left + dp(10f), chipRect.centerY(), dp(15f))
        } else if (skin == WidgetSkin.MILKY_CAT) {
            net.ankio.ledger.ui.theme.fourth.MilkyCatWidget.book(context, canvas, chipRect.left + dp(10f), chipRect.centerY(), dp(15f))
        } else canvas.drawCircle(chipRect.left + dp(10f), chipRect.centerY(), dp(2.8f), paint)

        textPaint.color = COLOR_INK_2
        canvas.drawText(clippedBook, chipRect.left + dp(16.5f), baselineY(chipRect.centerY(), textPaint), textPaint)

        // Eye toggle button
        drawEyeButton(canvas, eyeCx, eyeCy, eyeSize, isMasked = state.isPrivacyMasked, dp = ::dp)

        // Center metric block
        val plusSize = dp(32f)
        val bandTop = pad + eyeSize + dp(6f)
        val bandBottom = (h - pad - plusSize - dp(4f)).coerceAtLeast(bandTop + dp(40f))
        val stackMid = (bandTop + bandBottom) * 0.5f

        textPaint.textSize = dp(10.8f)
        textPaint.typeface = Typeface.DEFAULT_BOLD
        textPaint.color = COLOR_MUTED
        val labelY = stackMid - dp(12f)
        canvas.drawText(state.displayTitle, pad, labelY, textPaint)
        val labelEndX = pad + textPaint.measureText(state.displayTitle) + dp(5f)

        // Optional status mini pill next to title
        val badgeText = when {
            state.isPrivacyMasked -> "防窥态"
            state.hasDailyBudget && state.isLowAllowance -> "余量 ${state.remainingPercent}%"
            else -> null
        }
        if (badgeText != null) {
            drawMiniPill(
                canvas = canvas,
                left = labelEndX,
                centerY = labelY - dp(3.5f),
                text = badgeText,
                bgColor = COLOR_PEACH_BG,
                textColor = COLOR_PEACH_INK,
                height = dp(15.5f),
                textSize = dp(9.0f),
                dp = ::dp,
            )
        }

        val amountMaxW = w - pad * 2f
        val amountColor = if (!state.isPrivacyMasked && state.hasDailyBudget && state.isLowAllowance) COLOR_ACCENT else COLOR_INK
        val decColor = if (!state.isPrivacyMasked && state.hasDailyBudget && state.isLowAllowance) COLOR_ACCENT_DEC else COLOR_DEC_INK
        drawThreeTierAmount(
            canvas = canvas,
            left = pad,
            baseline = labelY + dp(30f),
            cents = state.displayAmountCents,
            isMasked = state.isPrivacyMasked,
            maxWidth = amountMaxW,
            symbolSize = dp(15f),
            intSize = dp(28f),
            decSize = dp(16f),
            inkColor = amountColor,
            decColor = decColor,
        )

        // Bottom row: helper text + 32dp Jelly '+' circle button
        val plusCx = w - pad - plusSize / 2f
        val plusCy = h - pad - plusSize / 2f
        val subMaxW = (plusCx - plusSize / 2f - pad - dp(6f)).coerceAtLeast(dp(48f))
        textPaint.textSize = dp(10.2f)
        textPaint.typeface = Typeface.DEFAULT_BOLD
        textPaint.color = if (state.isPrivacyMasked) COLOR_MUTED else COLOR_INK_2
        val subText = if (state.isPrivacyMasked) "防窥已开启 · 点眼恢复" else state.displaySubText
        val clippedSub = TextUtils.ellipsize(subText, textPaint, subMaxW, TextUtils.TruncateAt.END).toString()
        canvas.drawText(clippedSub, pad, baselineY(plusCy, textPaint), textPaint)

        if (skin.themePack != null) drawPackImage(context, canvas, skin.themePack, "objects/widget-add.webp", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.POKEMON_CENTER) PokemonCenterArt.draw(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.CLOUD_PATISSERIE) CloudPatisserieArt.draw(context, canvas, "plus", plusCx, plusCy, plusSize)
        else if (skin == WidgetSkin.WEEDING) WeedingArt.draw(context, canvas, "plus", plusCx, plusCy, plusSize * 1.13f)
        else if (skin == WidgetSkin.MAHJONG) MahjongArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.WORLD_PROPERTY_BANK) WorldBankArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.HYRULE_RUPEES) HyruleArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.EMERALD_EXCHANGE) EmeraldExchangeArt.draw(context, canvas, "add", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.MARIGOLD_YARD) MarigoldArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.TOPAZ_NUMBY) TopazArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.MISAE_CHOCOBI) MisaeArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.ANYA_PEANUT_VAULT) PeanutVaultArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.VILLAGE_TILL) VillageTillArt.piece(context, canvas, "key", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.STARRY_PAYDAY) StarryArt.piece(context, canvas, "pick", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.ARENDELLE_CRYSTAL) ArendelleArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.TANGERINE_TREASURY) TangerineArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.CAMP_D20) CampD20Art.piece(context, canvas, "d20", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.SHOHOKU_COURT) ShohokuArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.CHUNTIAN_CAFE) ChuntianArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.CARROT_DEFENSE) CarrotArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.NYANKO_BANK) NyankoArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.ONSEN_PRESIDENT) KairoArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.BRICK_STUD_VAULT) BrickVaultArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.MENDL_KEYS) MendlArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.YOROZUYA_WAVE) YorozuyaArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.SEINE_MENU) SeineMenuArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.DUNHUANG_LOTUS) DunhuangArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.BUTTERBEAR_BAKERY) ButterbearArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.PIXIU_JADE) PixiuArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.WONKA_TICKET) WonkaArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.SUBWAY_BOARD) SubwayBoardArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.UNCLE_ZODIAC) UncleVaultArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.YUZU_ONSEN) OnsenArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.EGGY_RAINBOW_HOUSE) EggyIslandArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.JUXIALOU_CHEF) JuxialouArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.ACE_COURT) CourtArt.piece(context, canvas, "badge", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.GRASSLAND_PAN) GrasslandArt.piece(context, canvas, "pan", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.BANANA_MOON_LAB) MoonLabArt.draw(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.MOOMIN_HANDBAG) MoominInk.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.KIRBY_MOCHI_HOUSE) KirbyMochiArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.BANCHO_SUSHI) BanchoArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.SAKURA_CLEAR_JOURNAL) SakuraJournalArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.HAMM_CLOUD_BANK) ToyStoryArt.draw(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.MOLE_BEAN_BANK) MoleManorArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.PAWPSICLE_STAND) PawpsicleStandArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.JERRY_CHEESE_VAULT) CheeseVaultArt.draw(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.B612_ROSE) B612Art.piece(context, canvas, "star", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.PALACE_ALLOWANCE) PalaceArt.draw(context, canvas, "magnolia", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.TONGFU_INN) TongfuArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.12f)
        else if (skin == WidgetSkin.BELLS_ISLAND) BellsIslandArt.piece(context, canvas, "plus", plusCx, plusCy, plusSize * 1.1f)
        else drawJellyCircleButton(canvas, plusCx, plusCy, plusSize, ::dp, skin) { c, cx, cy, r ->
            val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_SURFACE
                style = Paint.Style.STROKE
                strokeWidth = dp(2.2f)
                strokeCap = Paint.Cap.ROUND
            }
            val arm = r * 0.42f
            c.drawLine(cx - arm, cy, cx + arm, cy, iconPaint)
            c.drawLine(cx, cy - arm, cx, cy + arm, iconPaint)
        }

        canvas.restore()
        if (skin == WidgetSkin.QQ_FARM) QqFarmArt.seedlings(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.POCKET_FARM) PocketFarmArt.field(canvas, cardRect, radius, ::dp)
        drawCardRim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.JOURNEY_WEST) JourneyWestArt.border(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.RIFT_SHOP) RiftShopArt.fittings(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.POKEMON_CENTER) PokemonCenterArt.trim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MAHJONG) MahjongArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.BELLS_ISLAND) BellsIslandArt.edge(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.WORLD_PROPERTY_BANK) WorldBankArt.lane(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.HYRULE_RUPEES) HyruleArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.EMERALD_EXCHANGE) EmeraldExchangeArt.seams(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MARIGOLD_YARD) MarigoldArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.TOPAZ_NUMBY) TopazArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MISAE_CHOCOBI) MisaeArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.ANYA_PEANUT_VAULT) PeanutVaultWidget.frame(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.VILLAGE_TILL) VillageTillArt.awning(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.STARRY_PAYDAY) StarryArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.ARENDELLE_CRYSTAL) ArendelleArt.crystalEdge(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.TANGERINE_TREASURY) TangerineArt.rope(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.CAMP_D20) CampD20Art.binding(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.SHOHOKU_COURT) ShohokuArt.binding(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.CARROT_DEFENSE) CarrotArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.NYANKO_BANK) NyankoArt.glaze(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.ONSEN_PRESIDENT) KairoArt.weave(canvas, cardRect, ::dp)
        if (skin == WidgetSkin.BRICK_STUD_VAULT) BrickVaultArt.studs(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MENDL_KEYS) MendlArt.moulding(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.YOROZUYA_WAVE) YorozuyaArt.hem(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.SEINE_MENU) SeineMenuArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.DUNHUANG_LOTUS) DunhuangArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.BUTTERBEAR_BAKERY) ButterbearArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.PIXIU_JADE) PixiuArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.SUBWAY_BOARD) SubwayBoardArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.UNCLE_ZODIAC) UncleVaultArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.YUZU_ONSEN) OnsenArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.EGGY_RAINBOW_HOUSE) EggyIslandArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.JUXIALOU_CHEF) JuxialouWidget.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.ACE_COURT) CourtArt.edge(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.GRASSLAND_PAN) GrasslandArt.seam(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.BANANA_MOON_LAB) MoonLabArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MOOMIN_HANDBAG) MoominInk.edge(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.KIRBY_MOCHI_HOUSE) KirbyMochiWidget.finish(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.BANCHO_SUSHI) BanchoArt.receiptEdge(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.HAMM_CLOUD_BANK) ToyStoryWidget.hem(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MOLE_BEAN_BANK) MoleManorArt.awning(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.SAKURA_CLEAR_JOURNAL) SakuraJournalWidget.frame(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.PAWPSICLE_STAND) PawpsicleStandWidget.corner(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.JERRY_CHEESE_VAULT) CheeseVaultWidget.rim(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.PALACE_ALLOWANCE) PalaceArt.goldEdge(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.TONGFU_INN) TongfuArt.trim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.WEEDING) WeedingArt.hem(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.BEIKA_OFFICE) BeikaOfficeArt.binding(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MILKY_CAT) net.ankio.ledger.ui.theme.fourth.MilkyCatWidget.stitch(canvas, cardRect, radius, ::dp)
        return bitmap
    }

    fun renderBudget4x2(
        context: Context,
        state: BudgetWidgetState,
        widthDp: Int = 356,
        heightDp: Int = 176,
        skinOverride: WidgetSkin? = null,
    ): Bitmap {
        val skin = skinOverride ?: WidgetSharedSupport.effectiveSkin(context)
        val density = context.resources.displayMetrics.density
        val (pxW, pxH) = computeSafeCanvasSize(widthDp, heightDp, density)
        val bitmap = Bitmap.createBitmap(pxW, pxH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val w = pxW.toFloat()
        val h = pxH.toFloat()
        val u = min(w / widthDp.toFloat().coerceAtLeast(180f), h / heightDp.toFloat().coerceAtLeast(96f))
        fun dp(v: Float) = v * u

        val radius = dp(26f).coerceAtMost(min(w, h) * 0.24f)
        val cardRect = RectF(0f, 0f, w, h)
        val clipPath = Path().apply { addRoundRect(cardRect, radius, radius, Path.Direction.CW) }

        canvas.save()
        canvas.clipPath(clipPath)
        drawCreamPeachBase(canvas, w, h, ::dp, skin)
        skin.themePack?.let { pack ->
            val size = min(cardRect.height() * .72f, cardRect.width() * .35f)
            drawPackImage(context, canvas, pack, "objects/widget-mark.webp", cardRect.right - size * .62f, cardRect.centerY(), size, 64)
        }
        if (skin == WidgetSkin.POKEMON_CENTER) PokemonCenterArt.station(context, canvas, cardRect)
        if (skin == WidgetSkin.MAHJONG) MahjongArt.watermark(context, canvas, cardRect)
        if (skin == WidgetSkin.BELLS_ISLAND) BellsIslandArt.watermark(context, canvas, cardRect, "house")
        if (skin == WidgetSkin.WORLD_PROPERTY_BANK) WorldBankArt.background(context, canvas, cardRect, "xiaomei")
        if (skin == WidgetSkin.HYRULE_RUPEES) HyruleArt.hillside(context, canvas, cardRect)
        if (skin == WidgetSkin.EMERALD_EXCHANGE) EmeraldExchangeArt.landscape(context, canvas, cardRect)
        if (skin == WidgetSkin.MARIGOLD_YARD) MarigoldArt.garden(context, canvas, cardRect)
        if (skin == WidgetSkin.TOPAZ_NUMBY) TopazArt.watermark(context, canvas, cardRect)
        if (skin == WidgetSkin.MISAE_CHOCOBI) MisaeArt.watermark(context, canvas, cardRect, "hero")
        if (skin == WidgetSkin.ANYA_PEANUT_VAULT) PeanutVaultWidget.watermark(context, canvas, cardRect, "hero")
        if (skin == WidgetSkin.VILLAGE_TILL) VillageTillArt.backdrop(context, canvas, cardRect, "counter")
        if (skin == WidgetSkin.STARRY_PAYDAY) StarryArt.ticket(context, canvas, cardRect, "reimburse")
        if (skin == WidgetSkin.ARENDELLE_CRYSTAL) ArendelleArt.watermark(context, canvas, cardRect, "hero")
        if (skin == WidgetSkin.TANGERINE_TREASURY) TangerineArt.watermark(context, canvas, cardRect, "hero")
        if (skin == WidgetSkin.CAMP_D20) CampD20Art.watermark(context, canvas, cardRect, "budget")
        if (skin == WidgetSkin.SHOHOKU_COURT) ShohokuArt.watermark(context, canvas, cardRect, "duo")
        if (skin == WidgetSkin.CHUNTIAN_CAFE) ChuntianArt.backdrop(context, canvas, cardRect, "tea-set")
        if (skin == WidgetSkin.CARROT_DEFENSE) CarrotArt.watermark(context, canvas, cardRect, "abo")
        if (skin == WidgetSkin.NYANKO_BANK) NyankoArt.vignette(context, canvas, cardRect, "reading")
        if (skin == WidgetSkin.ONSEN_PRESIDENT) KairoArt.watermark(context, canvas, cardRect, "kairo")
        if (skin == WidgetSkin.BRICK_STUD_VAULT) BrickVaultArt.watermark(context, canvas, cardRect, "hero")
        if (skin == WidgetSkin.MENDL_KEYS) MendlArt.watermark(context, canvas, cardRect, "hero")
        if (skin == WidgetSkin.YOROZUYA_WAVE) YorozuyaArt.watermark(context, canvas, cardRect, "hero")
        if (skin == WidgetSkin.SEINE_MENU) SeineMenuArt.watermark(context, canvas, cardRect, "chef")
        if (skin == WidgetSkin.DUNHUANG_LOTUS) DunhuangArt.watermark(context, canvas, cardRect, "hero")
        if (skin == WidgetSkin.BUTTERBEAR_BAKERY) ButterbearArt.watermark(context, canvas, cardRect, "bear")
        if (skin == WidgetSkin.PIXIU_JADE) PixiuArt.watermark(context, canvas, cardRect, "pixiu")
        if (skin == WidgetSkin.WONKA_TICKET) WonkaArt.paper(context, canvas, cardRect, "factory")
        if (skin == WidgetSkin.SUBWAY_BOARD) SubwayBoardArt.watermark(context, canvas, cardRect, "jake")
        if (skin == WidgetSkin.UNCLE_ZODIAC) UncleVaultArt.watermark(context, canvas, cardRect, "budget")
        if (skin == WidgetSkin.YUZU_ONSEN) OnsenArt.watermark(context, canvas, cardRect, "pool")
        if (skin == WidgetSkin.EGGY_RAINBOW_HOUSE) EggyIslandArt.shelf(context, canvas, cardRect, "hero")
        if (skin == WidgetSkin.JUXIALOU_CHEF) JuxialouWidget.porcelain(context, canvas, cardRect, "hero")
        if (skin == WidgetSkin.ACE_COURT) CourtArt.watermark(context, canvas, cardRect, "casefile")
        if (skin == WidgetSkin.GRASSLAND_PAN) GrasslandArt.vignette(context, canvas, cardRect, "payday")
        if (skin == WidgetSkin.BANANA_MOON_LAB) MoonLabArt.plate(context, canvas, cardRect, "moon")
        if (skin == WidgetSkin.MOOMIN_HANDBAG) MoominInk.wash(context, canvas, cardRect, "stats")
        if (skin == WidgetSkin.KIRBY_MOCHI_HOUSE) KirbyMochiWidget.paper(context, canvas, cardRect, "hero")
        if (skin == WidgetSkin.BANCHO_SUSHI) BanchoArt.watermark(context, canvas, cardRect, "duo")
        if (skin == WidgetSkin.SAKURA_CLEAR_JOURNAL) SakuraJournalWidget.backdrop(context, canvas, cardRect, "budget")
        if (skin == WidgetSkin.HAMM_CLOUD_BANK) ToyStoryWidget.room(context, canvas, cardRect, "ball")
        if (skin == WidgetSkin.MOLE_BEAN_BANK) MoleManorArt.backdrop(context, canvas, cardRect, "banker")
        if (skin == WidgetSkin.PAWPSICLE_STAND) PawpsicleStandWidget.backdrop(context, canvas, cardRect, "pawpsicle")
        if (skin == WidgetSkin.JERRY_CHEESE_VAULT) CheeseVaultWidget.backdrop(context, canvas, cardRect, "budget")
        if (skin == WidgetSkin.B612_ROSE) B612Art.paper(context, canvas, cardRect, radius)
        if (skin == WidgetSkin.PALACE_ALLOWANCE) PalaceArt.silk(context, canvas, cardRect)
        if (skin == WidgetSkin.TONGFU_INN) TongfuArt.counter(context, canvas, cardRect)
        if (skin == WidgetSkin.WEEDING) WeedingArt.meadow(context, canvas, cardRect)
        if (skin == WidgetSkin.CLOUD_PATISSERIE) CloudPatisserieArt.decorate(context, canvas, cardRect, "budget")
        if (skin == WidgetSkin.JOURNEY_WEST) JourneyWestArt.landscape(context, canvas, cardRect)

        val pad = dp(14f)
        val colGap = dp(10f)
        val innerW = w - pad * 2f - colGap
        val leftW = innerW * 0.535f
        val rightStart = pad + leftW + colGap
        val rightRect = RectF(rightStart, pad, w - pad, h - pad)

        val textPaint = createTextPaint()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // -------- LEFT COLUMN --------
        val eyeSize = dp(24f)
        val eyeCx = pad + leftW - eyeSize / 2f
        val eyeCy = pad + eyeSize / 2f

        val daysLabel = if (state.hasBudget) "余 ${state.daysLeft}天" else "未设预算"
        val daysPillW = measureMiniPillWidth(daysLabel, dp(9.5f), ::dp)
        val farmBookSpace = if (skin == WidgetSkin.POCKET_FARM && leftW >= dp(138f)) dp(15f) else 0f
        val bookTextMaxW = (leftW - eyeSize - daysPillW - dp(14f) - farmBookSpace).coerceAtLeast(dp(44f))
        textPaint.textSize = dp(10.8f)
        textPaint.typeface = Typeface.DEFAULT_BOLD
        textPaint.color = COLOR_INK_2
        val bookMonthRaw = "${state.bookName} ${state.monthLabel}"
        val clippedBookMonth = TextUtils.ellipsize(bookMonthRaw, textPaint, bookTextMaxW, TextUtils.TruncateAt.END).toString()
        if (farmBookSpace > 0f) {
            PocketFarmArt.stamp(context, canvas, "chest", pad + dp(6f), eyeCy, dp(13f))
        }
        canvas.drawText(clippedBookMonth, pad + farmBookSpace, baselineY(eyeCy, textPaint), textPaint)

        val bookEnd = pad + farmBookSpace + textPaint.measureText(clippedBookMonth) + dp(5f)
        drawMiniPill(
            canvas = canvas,
            left = bookEnd,
            centerY = eyeCy,
            text = daysLabel,
            bgColor = skin.accentSoft,
            textColor = skin.accent,
            height = dp(17.5f),
            textSize = dp(9.5f),
            dp = ::dp,
        )
        drawEyeButton(canvas, eyeCx, eyeCy, eyeSize, isMasked = state.isPrivacyMasked, dp = ::dp)

        // Bottom lightweight compact pills (+ 记一笔 & 导图)
        val actionH = dp(26f)
        val actionBottom = h - pad
        val actionTop = actionBottom - actionH
        val btnGap = dp(7f)
        val ctaW = dp(78f).coerceAtMost(leftW * 0.50f)
        val wellW = dp(64f).coerceAtMost((leftW - ctaW - btnGap).coerceAtLeast(dp(44f)))
        val ctaRect = RectF(pad, actionTop, pad + ctaW, actionBottom)
        val wellRect = RectF(ctaRect.right + btnGap, actionTop, ctaRect.right + btnGap + wellW, actionBottom)

        // Proportional center metric + secondary daily pill
        val bandTop = pad + eyeSize
        val bandBottom = actionTop
        val availMid = (bandBottom - bandTop).coerceAtLeast(dp(54f))
        val stackScale = (availMid / dp(74f)).coerceIn(0.76f, 1.04f)
        val stackH = dp(61f) * stackScale
        val stackTop = bandTop + (availMid - stackH) * 0.46f
        val titleBaseline = stackTop + dp(8.5f) * stackScale
        val amountBaseline = titleBaseline + dp(25.5f) * stackScale
        val dailyCenterY = amountBaseline + dp(18.5f) * stackScale
        val amtFontScale = stackScale.coerceAtMost(1f)

        val metricTitle = when {
            state.isPrivacyMasked && state.isOverspent -> "本月已超支 · 联动遮蔽"
            state.isPrivacyMasked -> "本月剩余可花 · 联动遮蔽"
            !state.hasBudget -> "本月支出 · 点击设预算"
            state.isOverspent -> "本月已超支"
            else -> "本月剩余可花"
        }
        textPaint.textSize = dp(10.2f) * amtFontScale
        textPaint.typeface = Typeface.DEFAULT_BOLD
        textPaint.color = if (!state.isPrivacyMasked && state.isOverspent) COLOR_ACCENT else COLOR_MUTED
        val metricLeft = if (skin == WidgetSkin.QQ_FARM && textPaint.measureText(metricTitle) + dp(17f) <= leftW) {
            QqFarmArt.stamp(context, canvas, "budget", pad + dp(7f), titleBaseline - dp(3.8f), dp(15f))
            pad + dp(17f)
        } else pad
        canvas.drawText(metricTitle, metricLeft, titleBaseline, textPaint)

        val mainCents = when {
            !state.hasBudget -> state.monthExpenseCents
            state.isOverspent -> state.overspentCents
            else -> state.remainingCents
        }
        val mainInk = if (!state.isPrivacyMasked && state.isOverspent) COLOR_ACCENT else COLOR_INK
        val mainDec = if (!state.isPrivacyMasked && state.isOverspent) COLOR_ACCENT_DEC else COLOR_DEC_INK
        drawThreeTierAmount(
            canvas = canvas,
            left = pad,
            baseline = amountBaseline,
            cents = mainCents,
            isMasked = state.isPrivacyMasked,
            maxWidth = leftW,
            symbolSize = dp(13.2f) * amtFontScale,
            intSize = dp(24.5f) * amtFontScale,
            decSize = dp(14f) * amtFontScale,
            inkColor = mainInk,
            decColor = mainDec,
        )

        drawDailyAllowancePill(canvas, pad, dailyCenterY, leftW, state, ::dp)

        // Jelly CTA pill
        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            ctaRect.left,
            ctaRect.top,
            ctaRect.right,
            ctaRect.bottom,
            skin.ctaStart,
            skin.ctaEnd,
            Shader.TileMode.CLAMP,
        )
        canvas.drawRoundRect(ctaRect, actionH / 2f, actionH / 2f, paint)
        paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(0.9f)
        paint.color = 0x58FFFFFF.toInt()
        canvas.drawRoundRect(
            RectF(ctaRect.left + dp(1f), ctaRect.top + dp(0.8f), ctaRect.right - dp(1f), ctaRect.bottom - dp(1f)),
            actionH / 2f,
            actionH / 2f,
            paint,
        )

        textPaint.textSize = dp(10.6f)
        textPaint.typeface = Typeface.DEFAULT_BOLD
        textPaint.color = if (skin == WidgetSkin.BRICK_STUD_VAULT) COLOR_INK else if (skin == WidgetSkin.VILLAGE_TILL) skin.accent else COLOR_SURFACE
        val ctaLabel = if (skin.themePack != null) "记一笔" else "+ 记一笔"
        val ctaTextW = textPaint.measureText(ctaLabel)
        val ctaArtSpace = if (skin.themePack != null) dp(15f) else 0f
        val ctaLeft = ctaRect.centerX() - (ctaTextW + ctaArtSpace) / 2f
        skin.themePack?.let { drawPackImage(context, canvas, it, "objects/widget-add.webp", ctaLeft + ctaArtSpace * .44f, ctaRect.centerY(), ctaArtSpace) }
        canvas.drawText(ctaLabel, ctaLeft + ctaArtSpace, baselineY(ctaRect.centerY(), textPaint), textPaint)

        // Secondary well pill (导图)
        paint.style = Paint.Style.FILL
        paint.color = COLOR_WELL
        canvas.drawRoundRect(wellRect, actionH / 2f, actionH / 2f, paint)
        textPaint.color = COLOR_INK_2
        val wellLabel = "导图"
        val iconSize = dp(10.5f)
        val wellTextW = textPaint.measureText(wellLabel)
        val groupW = iconSize + dp(4f) + wellTextW
        val groupStart = wellRect.centerX() - groupW / 2f
        if (skin.themePack != null) drawPackImage(context, canvas, skin.themePack, "category-icons/photography.png", groupStart + iconSize / 2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.POKEMON_CENTER) PokemonCenterArt.draw(context, canvas, "camera", groupStart + iconSize / 2f, wellRect.centerY(), iconSize * 1.2f)
        else if (skin == WidgetSkin.WORLD_PROPERTY_BANK) WorldBankArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.HYRULE_RUPEES) HyruleArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.EMERALD_EXCHANGE) EmeraldExchangeArt.draw(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.MARIGOLD_YARD) MarigoldArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.TOPAZ_NUMBY) TopazArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.MISAE_CHOCOBI) MisaeArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.ANYA_PEANUT_VAULT) PeanutVaultArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.VILLAGE_TILL) VillageTillArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.STARRY_PAYDAY) StarryArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.ARENDELLE_CRYSTAL) ArendelleArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.TANGERINE_TREASURY) TangerineArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.CAMP_D20) CampD20Art.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.SHOHOKU_COURT) ShohokuArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.CHUNTIAN_CAFE) ChuntianArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.CARROT_DEFENSE) CarrotArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.NYANKO_BANK) NyankoArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.ONSEN_PRESIDENT) KairoArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.BRICK_STUD_VAULT) BrickVaultArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.MENDL_KEYS) MendlArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.YOROZUYA_WAVE) YorozuyaArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.SEINE_MENU) SeineMenuArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.DUNHUANG_LOTUS) DunhuangArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.BUTTERBEAR_BAKERY) ButterbearArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.PIXIU_JADE) PixiuArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.WONKA_TICKET) WonkaArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.SUBWAY_BOARD) SubwayBoardArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.UNCLE_ZODIAC) UncleVaultArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.YUZU_ONSEN) OnsenArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.EGGY_RAINBOW_HOUSE) EggyIslandArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.JUXIALOU_CHEF) JuxialouArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.ACE_COURT) CourtArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.GRASSLAND_PAN) GrasslandArt.piece(context, canvas, "photography", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.BANANA_MOON_LAB) MoonLabArt.draw(context, canvas, "gear", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.MOOMIN_HANDBAG) MoominInk.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.KIRBY_MOCHI_HOUSE) KirbyMochiArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.BANCHO_SUSHI) BanchoArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.SAKURA_CLEAR_JOURNAL) SakuraJournalArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.HAMM_CLOUD_BANK) ToyStoryArt.draw(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.MOLE_BEAN_BANK) MoleManorArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.PAWPSICLE_STAND) PawpsicleStandArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.JERRY_CHEESE_VAULT) CheeseVaultArt.draw(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.B612_ROSE) B612Art.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.PALACE_ALLOWANCE) PalaceArt.draw(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.TONGFU_INN) TongfuArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.24f)
        else if (skin == WidgetSkin.BELLS_ISLAND) BellsIslandArt.piece(context, canvas, "camera", groupStart + iconSize/2f, wellRect.centerY(), iconSize * 1.23f)
        else drawMiniImageScanIcon(canvas, groupStart + iconSize / 2f, wellRect.centerY(), iconSize, COLOR_INK_2, ::dp)
        canvas.drawText(wellLabel, groupStart + iconSize + dp(4f), baselineY(wellRect.centerY(), textPaint), textPaint)

        // -------- RIGHT COLUMN: 30-DAY HEATMAP TRAY --------
        val trayRadius = dp(18f)
        paint.style = Paint.Style.FILL
        paint.color = COLOR_SURFACE_TRANSLUCENT
        canvas.drawRoundRect(rightRect, trayRadius, trayRadius, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(0.9f)
        paint.color = 0xF0FFFFFF.toInt()
        canvas.drawRoundRect(rightRect, trayRadius, trayRadius, paint)

        val trayPadX = dp(11f)
        val trayPadY = dp(9.5f)
        val headerY = rightRect.top + trayPadY + dp(8.5f)
        textPaint.textSize = dp(9.8f)
        textPaint.typeface = Typeface.DEFAULT_BOLD
        textPaint.color = COLOR_INK_2
        val monthShort = state.monthLabel.removePrefix("· ").trim()
        canvas.drawText("${monthShort}自律节奏", rightRect.left + trayPadX, headerY, textPaint)

        val zeroBadge = "${state.zeroSpendDays}天零花"
        val badgeW = measureMiniPillWidth(zeroBadge, dp(8.8f), ::dp)
        drawMiniPill(
            canvas = canvas,
            left = rightRect.right - trayPadX - badgeW,
            centerY = headerY - dp(3.3f),
            text = zeroBadge,
            bgColor = COLOR_MINT_BG,
            textColor = COLOR_MINT_INK,
            height = dp(15.5f),
            textSize = dp(8.8f),
            dp = ::dp,
        )

        // Swiss-watch 7x5 heatmap matrix
        val gridLeft = rightRect.left + trayPadX
        val gridRight = rightRect.right - trayPadX
        val gridTop = headerY + dp(8f)
        val footY = rightRect.bottom - trayPadY
        val gridBottom = footY - dp(12.5f)
        val availGridW = (gridRight - gridLeft).coerceAtLeast(dp(64f))
        val availGridH = (gridBottom - gridTop).coerceAtLeast(dp(44f))

        // Uniform square pitch across 7 columns x 5 rows
        val pitch = min(availGridW / 6.72f, availGridH / 4.72f)
        val dotRadius = (pitch * 0.28f).coerceAtLeast(dp(3.5f))
        val actualGridW = pitch * 6f + dotRadius * 2f
        val actualGridH = pitch * 4f + dotRadius * 2f
        val startCx = gridLeft + (availGridW - actualGridW) / 2f + dotRadius
        val startCy = gridTop + (availGridH - actualGridH) / 2f + dotRadius

        val totalDays = state.daysInMonth.coerceIn(28, 31)
        val heatmap = state.heatmapDays
        for (idx in 0 until totalDays) {
            val col = idx % 7
            val row = idx / 7
            val cx = startCx + col * pitch
            val cy = startCy + row * pitch
            val kind = heatmap.getOrNull(idx) ?: HeatmapDayKind.FUTURE
            paint.style = Paint.Style.FILL
            paint.color = when (kind) {
                HeatmapDayKind.ZERO -> HEATMAP_MINT
                HeatmapDayKind.MODERATE -> HEATMAP_PEACH
                HeatmapDayKind.HIGH -> HEATMAP_CORAL
                HeatmapDayKind.FUTURE -> HEATMAP_FUTURE
            }
            canvas.drawCircle(cx, cy, dotRadius, paint)

            // Crisp today anchor ring
            if (idx + 1 == state.dayOfMonth) {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = dp(1.2f)
                paint.color = skin.canvasBase
                canvas.drawCircle(cx, cy, dotRadius + dp(1.0f), paint)
                paint.strokeWidth = dp(1.2f)
                paint.color = skin.ctaEnd
                canvas.drawCircle(cx, cy, dotRadius + dp(2.0f), paint)
            }
        }

        // Heatmap footer
        textPaint.textSize = dp(8.3f)
        textPaint.typeface = Typeface.DEFAULT_BOLD
        textPaint.color = COLOR_MUTED
        canvas.drawText("1日", gridLeft, footY, textPaint)
        val midFoot = if (state.isPrivacyMasked) "热力照常可读" else "今日${state.dayOfMonth}日"
        val midFootW = textPaint.measureText(midFoot)
        canvas.drawText(midFoot, rightRect.centerX() - midFootW / 2f, footY, textPaint)
        val endFoot = "${totalDays}日"
        val endFootW = textPaint.measureText(endFoot)
        canvas.drawText(endFoot, gridRight - endFootW, footY, textPaint)

        canvas.restore()
        if (skin == WidgetSkin.QQ_FARM) QqFarmArt.seedlings(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.POCKET_FARM) PocketFarmArt.field(canvas, cardRect, radius, ::dp)
        drawCardRim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.JOURNEY_WEST) JourneyWestArt.border(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.RIFT_SHOP) RiftShopArt.fittings(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.POKEMON_CENTER) PokemonCenterArt.trim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MAHJONG) MahjongArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.BELLS_ISLAND) BellsIslandArt.edge(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.WORLD_PROPERTY_BANK) WorldBankArt.lane(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.HYRULE_RUPEES) HyruleArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.EMERALD_EXCHANGE) EmeraldExchangeArt.seams(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MARIGOLD_YARD) MarigoldArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.TOPAZ_NUMBY) TopazArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MISAE_CHOCOBI) MisaeArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.ANYA_PEANUT_VAULT) PeanutVaultWidget.frame(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.VILLAGE_TILL) VillageTillArt.awning(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.STARRY_PAYDAY) StarryArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.ARENDELLE_CRYSTAL) ArendelleArt.crystalEdge(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.TANGERINE_TREASURY) TangerineArt.rope(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.CAMP_D20) CampD20Art.binding(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.SHOHOKU_COURT) ShohokuArt.binding(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.CARROT_DEFENSE) CarrotArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.NYANKO_BANK) NyankoArt.glaze(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.ONSEN_PRESIDENT) KairoArt.weave(canvas, cardRect, ::dp)
        if (skin == WidgetSkin.BRICK_STUD_VAULT) BrickVaultArt.studs(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MENDL_KEYS) MendlArt.moulding(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.YOROZUYA_WAVE) YorozuyaArt.hem(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.SEINE_MENU) SeineMenuArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.DUNHUANG_LOTUS) DunhuangArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.BUTTERBEAR_BAKERY) ButterbearArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.PIXIU_JADE) PixiuArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.SUBWAY_BOARD) SubwayBoardArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.UNCLE_ZODIAC) UncleVaultArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.YUZU_ONSEN) OnsenArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.EGGY_RAINBOW_HOUSE) EggyIslandArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.JUXIALOU_CHEF) JuxialouWidget.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.ACE_COURT) CourtArt.edge(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.GRASSLAND_PAN) GrasslandArt.seam(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.BANANA_MOON_LAB) MoonLabArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MOOMIN_HANDBAG) MoominInk.edge(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.KIRBY_MOCHI_HOUSE) KirbyMochiWidget.finish(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.BANCHO_SUSHI) BanchoArt.receiptEdge(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.HAMM_CLOUD_BANK) ToyStoryWidget.hem(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MOLE_BEAN_BANK) MoleManorArt.awning(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.SAKURA_CLEAR_JOURNAL) SakuraJournalWidget.frame(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.PAWPSICLE_STAND) PawpsicleStandWidget.corner(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.JERRY_CHEESE_VAULT) CheeseVaultWidget.rim(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.PALACE_ALLOWANCE) PalaceArt.goldEdge(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.TONGFU_INN) TongfuArt.trim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.WEEDING) WeedingArt.hem(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.BEIKA_OFFICE) BeikaOfficeArt.binding(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MILKY_CAT) net.ankio.ledger.ui.theme.fourth.MilkyCatWidget.stitch(canvas, cardRect, radius, ::dp)
        return bitmap
    }

    fun renderQuickTap4x1(
        context: Context,
        state: QuickTapWidgetState,
        widthDp: Int = 356,
        heightDp: Int = 84,
        skinOverride: WidgetSkin? = null,
    ): Bitmap {
        val skin = skinOverride ?: WidgetSharedSupport.effectiveSkin(context)
        val density = context.resources.displayMetrics.density
        val (pxW, pxH) = computeSafeCanvasSize(widthDp, heightDp, density)
        val bitmap = Bitmap.createBitmap(pxW, pxH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val w = pxW.toFloat()
        val h = pxH.toFloat()
        val u = min(w / widthDp.toFloat().coerceAtLeast(180f), h / heightDp.toFloat().coerceAtLeast(48f))
        fun dp(v: Float) = v * u

        val radius = dp(26f).coerceAtMost(h * 0.45f)
        val cardRect = RectF(0f, 0f, w, h)
        val clipPath = Path().apply { addRoundRect(cardRect, radius, radius, Path.Direction.CW) }

        canvas.save()
        canvas.clipPath(clipPath)
        drawCreamPeachBase(canvas, w, h, ::dp, skin)
        skin.themePack?.let { pack ->
            val size = min(cardRect.height() * .72f, cardRect.width() * .35f)
            drawPackImage(context, canvas, pack, "objects/widget-mark.webp", cardRect.right - size * .62f, cardRect.centerY(), size, 64)
        }
        if (skin == WidgetSkin.POKEMON_CENTER) PokemonCenterArt.station(context, canvas, cardRect)
        if (skin == WidgetSkin.MAHJONG) MahjongArt.watermark(context, canvas, cardRect)
        if (skin == WidgetSkin.BELLS_ISLAND) BellsIslandArt.watermark(context, canvas, cardRect, "calendar")
        if (skin == WidgetSkin.WORLD_PROPERTY_BANK) WorldBankArt.background(context, canvas, cardRect, "plans")
        if (skin == WidgetSkin.HYRULE_RUPEES) HyruleArt.hillside(context, canvas, cardRect)
        if (skin == WidgetSkin.EMERALD_EXCHANGE) EmeraldExchangeArt.landscape(context, canvas, cardRect)
        if (skin == WidgetSkin.MARIGOLD_YARD) MarigoldArt.garden(context, canvas, cardRect)
        if (skin == WidgetSkin.TOPAZ_NUMBY) TopazArt.watermark(context, canvas, cardRect)
        if (skin == WidgetSkin.MISAE_CHOCOBI) MisaeArt.watermark(context, canvas, cardRect, "reimburse")
        if (skin == WidgetSkin.ANYA_PEANUT_VAULT) PeanutVaultWidget.watermark(context, canvas, cardRect, "reimburse")
        if (skin == WidgetSkin.VILLAGE_TILL) VillageTillArt.backdrop(context, canvas, cardRect, "pass")
        if (skin == WidgetSkin.STARRY_PAYDAY) StarryArt.ticket(context, canvas, cardRect, "venue")
        if (skin == WidgetSkin.ARENDELLE_CRYSTAL) ArendelleArt.watermark(context, canvas, cardRect, "aa")
        if (skin == WidgetSkin.TANGERINE_TREASURY) TangerineArt.watermark(context, canvas, cardRect, "subscriptions")
        if (skin == WidgetSkin.CAMP_D20) CampD20Art.watermark(context, canvas, cardRect, "aa")
        if (skin == WidgetSkin.SHOHOKU_COURT) ShohokuArt.watermark(context, canvas, cardRect, "gear")
        if (skin == WidgetSkin.CHUNTIAN_CAFE) ChuntianArt.backdrop(context, canvas, cardRect, "empty-basket")
        if (skin == WidgetSkin.CARROT_DEFENSE) CarrotArt.watermark(context, canvas, cardRect, "aa")
        if (skin == WidgetSkin.NYANKO_BANK) NyankoArt.vignette(context, canvas, cardRect, "aa")
        if (skin == WidgetSkin.ONSEN_PRESIDENT) KairoArt.watermark(context, canvas, cardRect, "gate")
        if (skin == WidgetSkin.BRICK_STUD_VAULT) BrickVaultArt.watermark(context, canvas, cardRect, "aa")
        if (skin == WidgetSkin.MENDL_KEYS) MendlArt.watermark(context, canvas, cardRect, "aa")
        if (skin == WidgetSkin.YOROZUYA_WAVE) YorozuyaArt.watermark(context, canvas, cardRect, "cooling")
        if (skin == WidgetSkin.SEINE_MENU) SeineMenuArt.watermark(context, canvas, cardRect, "remy")
        if (skin == WidgetSkin.DUNHUANG_LOTUS) DunhuangArt.watermark(context, canvas, cardRect, "deer")
        if (skin == WidgetSkin.BUTTERBEAR_BAKERY) ButterbearArt.watermark(context, canvas, cardRect, "hat")
        if (skin == WidgetSkin.PIXIU_JADE) PixiuArt.watermark(context, canvas, cardRect, "jiuyue")
        if (skin == WidgetSkin.WONKA_TICKET) WonkaArt.paper(context, canvas, cardRect, "bill")
        if (skin == WidgetSkin.SUBWAY_BOARD) SubwayBoardArt.watermark(context, canvas, cardRect, "gear")
        if (skin == WidgetSkin.UNCLE_ZODIAC) UncleVaultArt.watermark(context, canvas, cardRect, "puffer")
        if (skin == WidgetSkin.YUZU_ONSEN) OnsenArt.watermark(context, canvas, cardRect, "citrus")
        if (skin == WidgetSkin.EGGY_RAINBOW_HOUSE) EggyIslandArt.shelf(context, canvas, cardRect, "eggy")
        if (skin == WidgetSkin.JUXIALOU_CHEF) JuxialouWidget.porcelain(context, canvas, cardRect, "chef")
        if (skin == WidgetSkin.ACE_COURT) CourtArt.watermark(context, canvas, cardRect, "aa")
        if (skin == WidgetSkin.GRASSLAND_PAN) GrasslandArt.vignette(context, canvas, cardRect, "lamb")
        if (skin == WidgetSkin.BANANA_MOON_LAB) MoonLabArt.plate(context, canvas, cardRect, "scope")
        if (skin == WidgetSkin.MOOMIN_HANDBAG) MoominInk.wash(context, canvas, cardRect, "mother")
        if (skin == WidgetSkin.KIRBY_MOCHI_HOUSE) KirbyMochiWidget.paper(context, canvas, cardRect, "waddle")
        if (skin == WidgetSkin.BANCHO_SUSHI) BanchoArt.watermark(context, canvas, cardRect, "diver")
        if (skin == WidgetSkin.SAKURA_CLEAR_JOURNAL) SakuraJournalWidget.backdrop(context, canvas, cardRect, "kero")
        if (skin == WidgetSkin.HAMM_CLOUD_BANK) ToyStoryWidget.room(context, canvas, cardRect, "hamm")
        if (skin == WidgetSkin.MOLE_BEAN_BANK) MoleManorArt.backdrop(context, canvas, cardRect, "mole")
        if (skin == WidgetSkin.PAWPSICLE_STAND) PawpsicleStandWidget.backdrop(context, canvas, cardRect, "nick")
        if (skin == WidgetSkin.JERRY_CHEESE_VAULT) CheeseVaultWidget.backdrop(context, canvas, cardRect, "jerry")
        if (skin == WidgetSkin.B612_ROSE) B612Art.paper(context, canvas, cardRect, radius)
        if (skin == WidgetSkin.PALACE_ALLOWANCE) PalaceArt.silk(context, canvas, cardRect)
        if (skin == WidgetSkin.TONGFU_INN) TongfuArt.counter(context, canvas, cardRect)
        if (skin == WidgetSkin.WEEDING) WeedingArt.meadow(context, canvas, cardRect)
        if (skin == WidgetSkin.CLOUD_PATISSERIE) CloudPatisserieArt.decorate(context, canvas, cardRect, "avatar")
        if (skin == WidgetSkin.JOURNEY_WEST) JourneyWestArt.landscape(context, canvas, cardRect)

        val padX = dp(9f)
        val voiceSlotW = dp(40f)
        val gap = dp(6.5f)
        val voiceCx = w - padX - voiceSlotW / 2f
        val cy = h * 0.5f

        val slotsWidth = (w - padX * 2f - voiceSlotW - gap).coerceAtLeast(dp(120f))
        val slotW = (slotsWidth - gap * 2f) / 3f
        val capsuleH = (h - dp(24f)).coerceIn(dp(38f), dp(52f))
        val capTop = cy - capsuleH / 2f
        val capBottom = cy + capsuleH / 2f

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val textPaint = createTextPaint()

        for (i in 0 until 3) {
            val slot = state.slots.getOrNull(i) ?: continue
            val left = padX + i * (slotW + gap)
            val right = left + slotW
            val capRect = RectF(left, capTop, right, capBottom)
            val capRadius = capsuleH / 2f

            // Subtle diffuse drop shadow under capsule
            paint.style = Paint.Style.FILL
            paint.shader = null
            paint.color = 0x16916652
            canvas.drawRoundRect(
                RectF(capRect.left, capRect.top + dp(2f), capRect.right, capRect.bottom + dp(2.5f)),
                capRadius,
                capRadius,
                paint,
            )

            // Pure white capsule body
            paint.color = COLOR_SURFACE
            canvas.drawRoundRect(capRect, capRadius, capRadius, paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dp(0.8f)
            paint.color = 0xF5FFFFFF.toInt()
            canvas.drawRoundRect(capRect, capRadius, capRadius, paint)

            // Sticker circular icon
            val stickerSize = min(dp(29f), capsuleH - dp(14f)).coerceAtLeast(dp(22f))
            val stickerLeft = capRect.left + dp(6.5f)
            val stickerTop = cy - stickerSize / 2f
            val stickerRect = RectF(stickerLeft, stickerTop, stickerLeft + stickerSize, stickerTop + stickerSize)
            drawStickerCircle(context, canvas, slot.iconId, stickerRect, ::dp, skin)

            // 2-line compact label + price
            val textLeft = stickerRect.right + dp(6f)
            val textMaxW = (capRect.right - dp(7f) - textLeft).coerceAtLeast(dp(18f))

            textPaint.textSize = dp(10.6f)
            textPaint.typeface = Typeface.DEFAULT_BOLD
            textPaint.color = COLOR_INK
            val clippedTitle = TextUtils.ellipsize(slot.shortTitle, textPaint, textMaxW, TextUtils.TruncateAt.END).toString()
            canvas.drawText(clippedTitle, textLeft, cy - dp(2.6f), textPaint)

            textPaint.textSize = dp(10.0f)
            typefaceBold(textPaint)
            textPaint.color = if (slot.isConfiguredTemplate) skin.accent else COLOR_MUTED
            val clippedPrice = TextUtils.ellipsize(slot.priceText, textPaint, textMaxW, TextUtils.TruncateAt.END).toString()
            canvas.drawText(clippedPrice, textLeft, cy + dp(10.6f), textPaint)
        }

        // Rightmost Jelly voice / quick-add circle button
        val voiceBtnSize = min(dp(34f), h - dp(24f)).coerceAtLeast(dp(28f))
        if (skin.themePack != null) drawPackImage(context, canvas, skin.themePack, "objects/widget-voice.webp", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.POKEMON_CENTER) PokemonCenterArt.draw(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.WORLD_PROPERTY_BANK) WorldBankArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.HYRULE_RUPEES) HyruleArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.EMERALD_EXCHANGE) EmeraldExchangeArt.draw(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.MARIGOLD_YARD) MarigoldArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.TOPAZ_NUMBY) TopazArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.MISAE_CHOCOBI) MisaeArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.ANYA_PEANUT_VAULT) PeanutVaultArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.VILLAGE_TILL) VillageTillArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.STARRY_PAYDAY) StarryArt.piece(context, canvas, "mic", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.ARENDELLE_CRYSTAL) ArendelleArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.TANGERINE_TREASURY) TangerineArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.CAMP_D20) CampD20Art.piece(context, canvas, "voice", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.SHOHOKU_COURT) ShohokuArt.piece(context, canvas, "mic", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.CHUNTIAN_CAFE) ChuntianArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.CARROT_DEFENSE) CarrotArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.NYANKO_BANK) NyankoArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.ONSEN_PRESIDENT) KairoArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.BRICK_STUD_VAULT) BrickVaultArt.piece(context, canvas, "voice", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.MENDL_KEYS) MendlArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.YOROZUYA_WAVE) YorozuyaArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.SEINE_MENU) SeineMenuArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.DUNHUANG_LOTUS) DunhuangArt.piece(context, canvas, "voice", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.BUTTERBEAR_BAKERY) ButterbearArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.PIXIU_JADE) PixiuArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.WONKA_TICKET) WonkaArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.SUBWAY_BOARD) SubwayBoardArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.UNCLE_ZODIAC) UncleVaultArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.YUZU_ONSEN) OnsenArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.EGGY_RAINBOW_HOUSE) EggyIslandArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.JUXIALOU_CHEF) JuxialouArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.ACE_COURT) CourtArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.GRASSLAND_PAN) GrasslandArt.piece(context, canvas, "karaoke", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.BANANA_MOON_LAB) MoonLabArt.draw(context, canvas, "voice", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.MOOMIN_HANDBAG) MoominInk.piece(context, canvas, "voice", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.KIRBY_MOCHI_HOUSE) KirbyMochiArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.BANCHO_SUSHI) BanchoArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.SAKURA_CLEAR_JOURNAL) SakuraJournalArt.piece(context, canvas, "voice", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.HAMM_CLOUD_BANK) ToyStoryArt.draw(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.MOLE_BEAN_BANK) MoleManorArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.PAWPSICLE_STAND) PawpsicleStandArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.JERRY_CHEESE_VAULT) CheeseVaultArt.draw(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.B612_ROSE) B612Art.piece(context, canvas, "voice", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.PALACE_ALLOWANCE) PalaceArt.draw(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.TONGFU_INN) TongfuArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else if (skin == WidgetSkin.BELLS_ISLAND) BellsIslandArt.piece(context, canvas, "microphone", voiceCx, cy, voiceBtnSize)
        else drawJellyCircleButton(canvas, voiceCx, cy, voiceBtnSize, ::dp, skin) { c, cx, btnCy, r ->
            val micPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_SURFACE
                style = Paint.Style.STROKE
                strokeWidth = dp(1.45f)
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            val bodyW = r * 0.42f
            val bodyTop = btnCy - r * 0.48f
            val bodyBottom = btnCy + r * 0.08f
            c.drawRoundRect(
                RectF(cx - bodyW, bodyTop, cx + bodyW, bodyBottom),
                bodyW,
                bodyW,
                micPaint,
            )
            val arcR = r * 0.52f
            c.drawArc(
                RectF(cx - arcR, btnCy - arcR * 0.6f, cx + arcR, btnCy + arcR * 0.72f),
                12f,
                156f,
                false,
                micPaint,
            )
            c.drawLine(cx, btnCy + arcR * 0.72f, cx, btnCy + r * 0.56f, micPaint)
            c.drawLine(cx - r * 0.25f, btnCy + r * 0.56f, cx + r * 0.25f, btnCy + r * 0.56f, micPaint)
        }

        canvas.restore()
        if (skin == WidgetSkin.QQ_FARM) QqFarmArt.seedlings(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.POCKET_FARM) PocketFarmArt.field(canvas, cardRect, radius, ::dp)
        drawCardRim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.JOURNEY_WEST) JourneyWestArt.border(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.RIFT_SHOP) RiftShopArt.fittings(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.POKEMON_CENTER) PokemonCenterArt.trim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MAHJONG) MahjongArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.BELLS_ISLAND) BellsIslandArt.edge(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.WORLD_PROPERTY_BANK) WorldBankArt.lane(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.HYRULE_RUPEES) HyruleArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.EMERALD_EXCHANGE) EmeraldExchangeArt.seams(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MARIGOLD_YARD) MarigoldArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.TOPAZ_NUMBY) TopazArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MISAE_CHOCOBI) MisaeArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.ANYA_PEANUT_VAULT) PeanutVaultWidget.frame(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.VILLAGE_TILL) VillageTillArt.awning(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.STARRY_PAYDAY) StarryArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.ARENDELLE_CRYSTAL) ArendelleArt.crystalEdge(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.TANGERINE_TREASURY) TangerineArt.rope(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.CAMP_D20) CampD20Art.binding(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.SHOHOKU_COURT) ShohokuArt.binding(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.CARROT_DEFENSE) CarrotArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.NYANKO_BANK) NyankoArt.glaze(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.ONSEN_PRESIDENT) KairoArt.weave(canvas, cardRect, ::dp)
        if (skin == WidgetSkin.BRICK_STUD_VAULT) BrickVaultArt.studs(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MENDL_KEYS) MendlArt.moulding(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.YOROZUYA_WAVE) YorozuyaArt.hem(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.SEINE_MENU) SeineMenuArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.DUNHUANG_LOTUS) DunhuangArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.BUTTERBEAR_BAKERY) ButterbearArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.PIXIU_JADE) PixiuArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.SUBWAY_BOARD) SubwayBoardArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.UNCLE_ZODIAC) UncleVaultArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.YUZU_ONSEN) OnsenArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.EGGY_RAINBOW_HOUSE) EggyIslandArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.JUXIALOU_CHEF) JuxialouWidget.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.ACE_COURT) CourtArt.edge(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.GRASSLAND_PAN) GrasslandArt.seam(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.BANANA_MOON_LAB) MoonLabArt.rim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MOOMIN_HANDBAG) MoominInk.edge(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.KIRBY_MOCHI_HOUSE) KirbyMochiWidget.finish(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.BANCHO_SUSHI) BanchoArt.receiptEdge(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.HAMM_CLOUD_BANK) ToyStoryWidget.hem(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MOLE_BEAN_BANK) MoleManorArt.awning(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.SAKURA_CLEAR_JOURNAL) SakuraJournalWidget.frame(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.PAWPSICLE_STAND) PawpsicleStandWidget.corner(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.JERRY_CHEESE_VAULT) CheeseVaultWidget.rim(context, canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.PALACE_ALLOWANCE) PalaceArt.goldEdge(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.TONGFU_INN) TongfuArt.trim(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.WEEDING) WeedingArt.hem(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.BEIKA_OFFICE) BeikaOfficeArt.binding(canvas, cardRect, radius, ::dp)
        if (skin == WidgetSkin.MILKY_CAT) net.ankio.ledger.ui.theme.fourth.MilkyCatWidget.stitch(canvas, cardRect, radius, ::dp)
        return bitmap
    }

    private fun typefaceBold(paint: Paint) {
        paint.typeface = Typeface.DEFAULT_BOLD
    }

    private fun drawCreamPeachBase(
        canvas: Canvas,
        w: Float,
        h: Float,
        dp: (Float) -> Float,
        skin: WidgetSkin = WidgetSkin.CLASSIC_PEACH,
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = skin.canvasBase
        canvas.drawRect(0f, 0f, w, h, paint)

        // Top-left soft glow
        paint.shader = RadialGradient(
            0f,
            0f,
            maxOf(w, h) * 0.75f,
            intArrayOf(skin.glowTopLeft, skin.glowTopLeft and 0x00FFFFFF),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, w, h, paint)

        // Top-right soft blush glow
        paint.shader = RadialGradient(
            w,
            0f,
            maxOf(w, h) * 0.78f,
            intArrayOf(skin.glowTopRight, skin.glowTopRight and 0x00FFFFFF),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, w, h, paint)
    }

    private fun drawJellyEnergyWave(
        canvas: Canvas,
        w: Float,
        h: Float,
        state: CompactWidgetState,
        dp: (Float) -> Float,
        skin: WidgetSkin = WidgetSkin.CLASSIC_PEACH,
    ) {
        val ratio = when {
            state.isPrivacyMasked -> 0.36f
            else -> state.cupLevelRatio.coerceIn(0.16f, 0.56f)
        }
        val crestY = h * (1f - ratio)
        val backCrestY = (crestY - dp(5.5f)).coerceAtLeast(h * 0.38f)

        val backPath = Path().apply {
            moveTo(0f, backCrestY)
            cubicTo(w * 0.26f, backCrestY - dp(10f), w * 0.54f, backCrestY + dp(10f), w * 0.80f, backCrestY - dp(2f))
            cubicTo(w * 0.90f, backCrestY - dp(6f), w * 0.96f, backCrestY - dp(3f), w, backCrestY - dp(1f))
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }

        val frontCurve = Path().apply {
            moveTo(0f, crestY)
            cubicTo(w * 0.24f, crestY + dp(9f), w * 0.50f, crestY - dp(10f), w * 0.76f, crestY - dp(1f))
            cubicTo(w * 0.88f, crestY + dp(3f), w * 0.95f, crestY, w, crestY - dp(2f))
        }
        val frontFill = Path(frontCurve).apply {
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }

        val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        if (skin != WidgetSkin.CLASSIC_PEACH && !state.isPrivacyMasked && !(state.hasDailyBudget && state.isLowAllowance)) {
            wavePaint.color = (skin.glowTopLeft and 0x00FFFFFF) or 0x6A000000
            canvas.drawPath(backPath, wavePaint)
            val topTint = (skin.ctaStart and 0x00FFFFFF) or 0x48000000
            val midTint = (skin.glowTopLeft and 0x00FFFFFF) or 0xB0000000.toInt()
            val botTint = (skin.accentSoft and 0x00FFFFFF) or 0xE6000000.toInt()
            wavePaint.shader = LinearGradient(
                0f,
                crestY - dp(8f),
                0f,
                h,
                intArrayOf(topTint, midTint, botTint),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP,
            )
            canvas.drawPath(frontFill, wavePaint)
            wavePaint.shader = null
        } else {
            wavePaint.color = when {
                state.isPrivacyMasked -> 0x64F2DDD1
                state.hasDailyBudget && state.isLowAllowance -> 0x70FFCBC0
                else -> 0x70FFD9CC
            }
            canvas.drawPath(backPath, wavePaint)

            val gradTop = when {
                state.isPrivacyMasked -> 0x58F6DFD2
                state.hasDailyBudget && state.isLowAllowance -> 0x62FFA082
                else -> 0x58FFA884
            }
            val gradMid = when {
                state.isPrivacyMasked -> 0x90FFEFE6.toInt()
                state.hasDailyBudget && state.isLowAllowance -> 0xA8FFD6CC.toInt()
                else -> 0xB8FFDED2.toInt()
            }
            val gradBot = when {
                state.isPrivacyMasked -> 0xB8FFEFE6.toInt()
                state.hasDailyBudget && state.isLowAllowance -> 0xCEFFD6CC.toInt()
                else -> 0xE8FFECE4.toInt()
            }
            wavePaint.shader = LinearGradient(
                0f,
                crestY - dp(8f),
                0f,
                h,
                intArrayOf(gradTop, gradMid.toInt(), gradBot.toInt()),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP,
            )
            canvas.drawPath(frontFill, wavePaint)
            wavePaint.shader = null
        }

        // Milky highlight line along front liquid crest
        wavePaint.style = Paint.Style.STROKE
        wavePaint.strokeWidth = dp(1.3f)
        wavePaint.color = 0xDAFFFFFF.toInt()
        canvas.drawPath(frontCurve, wavePaint)
    }

    private fun drawEyeButton(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        isMasked: Boolean,
        dp: (Float) -> Float,
    ) {
        val r = size / 2f
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = if (isMasked) COLOR_ACCENT_SOFT else 0xE6FFFFFF.toInt()
        }
        canvas.drawCircle(cx, cy, r, bgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(0.9f)
            color = if (isMasked) COLOR_ACCENT_BORDER else 0xF5FFFFFF.toInt()
        }
        canvas.drawCircle(cx, cy, r - dp(0.45f), borderPaint)

        val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(1.45f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = if (isMasked) COLOR_ACCENT else COLOR_INK_2
        }
        val hw = size * 0.25f
        val hh = size * 0.16f
        val eyePath = Path().apply {
            moveTo(cx - hw, cy)
            quadTo(cx, cy - hh * 1.65f, cx + hw, cy)
            quadTo(cx, cy + hh * 1.65f, cx - hw, cy)
        }
        canvas.drawPath(eyePath, iconPaint)
        if (!isMasked) {
            canvas.drawCircle(cx, cy, size * 0.085f, iconPaint)
        } else {
            val slash = size * 0.22f
            canvas.drawLine(cx - slash, cy - slash, cx + slash, cy + slash, iconPaint)
        }
    }

    private fun drawJellyCircleButton(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        dp: (Float) -> Float,
        skin: WidgetSkin = WidgetSkin.CLASSIC_PEACH,
        drawContent: (Canvas, Float, Float, Float) -> Unit,
    ) {
        val r = size / 2f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        // Accent glow shadow
        paint.color = skin.ctaGlow
        canvas.drawCircle(cx, cy + dp(2.2f), r * 0.94f, paint)

        // Jelly gradient (reset alpha after glow shadow so shader renders at full opacity)
        paint.alpha = 255
        paint.shader = LinearGradient(
            cx - r,
            cy - r * 0.4f,
            cx + r,
            cy + r * 0.4f,
            skin.ctaStart,
            skin.ctaEnd,
            Shader.TileMode.CLAMP,
        )
        canvas.drawCircle(cx, cy, r, paint)
        paint.shader = null

        // Top gloss rim
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(0.95f)
        paint.color = 0x62FFFFFF
        canvas.drawCircle(cx, cy, r - dp(0.55f), paint)

        drawContent(canvas, cx, cy, r)
    }

    private fun drawThreeTierAmount(
        canvas: Canvas,
        left: Float,
        baseline: Float,
        cents: Long,
        isMasked: Boolean,
        maxWidth: Float,
        symbolSize: Float,
        intSize: Float,
        decSize: Float,
        inkColor: Int,
        decColor: Int,
    ) {
        val symbolPaint = createTextPaint().apply {
            typeface = Typeface.DEFAULT_BOLD
            color = inkColor
        }
        val intPaint = createTextPaint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = inkColor
        }
        val decPaint = createTextPaint().apply {
            typeface = Typeface.DEFAULT_BOLD
            color = decColor
        }

        if (isMasked) {
            symbolPaint.textSize = symbolSize
            intPaint.textSize = intSize * 0.86f
            intPaint.letterSpacing = 0.08f
            val symW = symbolPaint.measureText("¥")
            val gap = symbolSize * 0.22f
            canvas.drawText("¥", left, baseline, symbolPaint)
            canvas.drawText(WidgetSharedSupport.MASKED_STARS, left + symW + gap, baseline + intSize * 0.04f, intPaint)
            return
        }

        val parts = WidgetSharedSupport.splitYuanParts(cents)
        var scale = 1f
        while (scale > 0.62f) {
            symbolPaint.textSize = symbolSize * scale
            intPaint.textSize = intSize * scale
            decPaint.textSize = decSize * scale
            val totalW = symbolPaint.measureText(parts.symbol) +
                (symbolSize * 0.10f * scale) +
                intPaint.measureText(parts.integerPart) +
                decPaint.measureText(parts.decimalPart)
            if (totalW <= maxWidth) break
            scale -= 0.06f
        }

        var x = left
        canvas.drawText(parts.symbol, x, baseline, symbolPaint)
        x += symbolPaint.measureText(parts.symbol) + symbolSize * 0.10f * scale
        canvas.drawText(parts.integerPart, x, baseline, intPaint)
        x += intPaint.measureText(parts.integerPart)
        canvas.drawText(parts.decimalPart, x, baseline, decPaint)
    }

    private fun drawDailyAllowancePill(
        canvas: Canvas,
        left: Float,
        centerY: Float,
        maxWidth: Float,
        state: BudgetWidgetState,
        dp: (Float) -> Float,
    ) {
        val pillH = dp(21f)
        val textPaint = createTextPaint().apply {
            textSize = dp(10.0f)
            typeface = Typeface.DEFAULT_BOLD
        }
        val prefix: String
        val value: String
        val bgColor: Int
        val valueColor: Int

        when {
            state.needsHealthFix -> {
                prefix = ""
                value = state.todaySummaryText
                bgColor = COLOR_PEACH_BG
                valueColor = COLOR_PEACH_INK
            }
            state.hasBudget -> {
                prefix = "今日安心花 "
                value = if (state.isPrivacyMasked) WidgetSharedSupport.MASKED_AMOUNT_TEXT
                else "¥${BudgetAppWidgetProvider.formatGroupedYuan(state.dailyAvailableCents)}"
                bgColor = COLOR_DAILY_PILL
                valueColor = COLOR_ACCENT
            }
            else -> {
                prefix = "今日已花 "
                value = if (state.isPrivacyMasked) WidgetSharedSupport.MASKED_AMOUNT_TEXT
                else "¥${BudgetAppWidgetProvider.formatGroupedYuan(state.todayExpenseCents)}"
                bgColor = COLOR_DAILY_PILL
                valueColor = COLOR_INK_2
            }
        }

        val combined = "$prefix$value"
        val padH = dp(9f)
        val availableTextW = (maxWidth - padH * 2f).coerceAtLeast(dp(40f))
        val textW = textPaint.measureText(combined).coerceAtMost(availableTextW)
        val rect = RectF(left, centerY - pillH / 2f, left + textW + padH * 2f, centerY + pillH / 2f)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = bgColor
        }
        canvas.drawRoundRect(rect, pillH / 2f, pillH / 2f, bgPaint)

        val drawX = rect.left + padH
        val baseY = baselineY(rect.centerY(), textPaint)
        if (prefix.isNotEmpty() && textPaint.measureText(combined) <= availableTextW) {
            textPaint.color = COLOR_INK_2
            canvas.drawText(prefix, drawX, baseY, textPaint)
            val prefixW = textPaint.measureText(prefix)
            textPaint.color = valueColor
            canvas.drawText(value, drawX + prefixW, baseY, textPaint)
        } else {
            textPaint.color = valueColor
            val clipped = TextUtils.ellipsize(combined, textPaint, availableTextW, TextUtils.TruncateAt.END).toString()
            canvas.drawText(clipped, drawX, baseY, textPaint)
        }
    }

    private fun measureMiniPillWidth(text: String, textSize: Float, dp: (Float) -> Float): Float {
        val textPaint = createTextPaint().apply {
            this.textSize = textSize
            typeface = Typeface.DEFAULT_BOLD
        }
        return textPaint.measureText(text) + dp(12f)
    }

    private fun drawMiniPill(
        canvas: Canvas,
        left: Float,
        centerY: Float,
        text: String,
        bgColor: Int,
        textColor: Int,
        height: Float,
        textSize: Float,
        dp: (Float) -> Float,
    ) {
        val textPaint = createTextPaint().apply {
            this.textSize = textSize
            typeface = Typeface.DEFAULT_BOLD
            color = textColor
        }
        val padX = dp(6f)
        val pillW = textPaint.measureText(text) + padX * 2f
        val rect = RectF(left, centerY - height / 2f, left + pillW, centerY + height / 2f)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = bgColor
        }
        canvas.drawRoundRect(rect, height / 2f, height / 2f, bgPaint)
        canvas.drawText(text, rect.left + padX, baselineY(rect.centerY(), textPaint), textPaint)
    }

    private fun drawMiniImageScanIcon(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        color: Int,
        dp: (Float) -> Float,
    ) {
        val half = size * 0.48f
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = dp(1.35f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        canvas.drawRoundRect(RectF(cx - half, cy - half * 0.85f, cx + half, cy + half * 0.85f), dp(2.2f), dp(2.2f), p)
        val mountain = Path().apply {
            moveTo(cx - half * 0.65f, cy + half * 0.55f)
            lineTo(cx - half * 0.1f, cy - half * 0.05f)
            lineTo(cx + half * 0.25f, cy + half * 0.30f)
            lineTo(cx + half * 0.68f, cy - half * 0.25f)
        }
        canvas.drawPath(mountain, p)
    }

    private fun drawStickerCircle(
        context: Context,
        canvas: Canvas,
        iconId: String,
        target: RectF,
        dp: (Float) -> Float,
        skin: WidgetSkin,
    ) {
        val sticker = loadStickerBitmap(context, iconId, skin)
        val clip = Path().apply { addOval(target, Path.Direction.CW) }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.save()
        canvas.clipPath(clip)
        if (sticker != null && !sticker.isRecycled) {
            canvas.drawBitmap(sticker, null, target, paint)
        } else {
            paint.color = COLOR_PEACH_BG
            canvas.drawOval(target, paint)
            paint.color = COLOR_PEACH_INK
            canvas.drawCircle(target.centerX(), target.centerY(), target.width() * 0.22f, paint)
        }
        canvas.restore()

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(0.7f)
        paint.color = 0x20916652
        canvas.drawOval(target, paint)
    }

    private fun drawPackImage(
        context: Context, canvas: Canvas, pack: String, file: String,
        cx: Float, cy: Float, size: Float, alpha: Int = 255,
    ) {
        val path = "web/themes/$pack/assets/$file"
        val bmp = stickerCache.get(path) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { stickerCache.put(path, it) }
        }
        val scale = size / maxOf(bmp.width, bmp.height) / 2f
        val halfW = bmp.width * scale
        val halfH = bmp.height * scale
        canvas.drawBitmap(bmp, null, RectF(cx - halfW, cy - halfH, cx + halfW, cy + halfH),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).also { it.alpha = alpha })
    }

    private fun loadStickerBitmap(context: Context, iconId: String, skin: WidgetSkin): Bitmap? {
        val safeId = iconId.trim().ifEmpty { "default" }
        val useT3 = net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-3"
        val isMilky = skin == WidgetSkin.MILKY_CAT
        val cacheKey = if (skin.themePack != null) "${skin.themePack}:$safeId" else if (skin == WidgetSkin.SEINE_MENU) "seine57:$safeId" else if (skin == WidgetSkin.BRICK_STUD_VAULT) "brick45:$safeId" else if (skin == WidgetSkin.NYANKO_BANK) "nyanko42:$safeId" else if (skin == WidgetSkin.CARROT_DEFENSE) "carrot44:$safeId" else if (skin == WidgetSkin.CAMP_D20) "camp49:$safeId" else if (skin == WidgetSkin.SHOHOKU_COURT) "shohoku52:$safeId" else if (skin == WidgetSkin.TANGERINE_TREASURY) "tangerine41:$safeId" else if (skin == WidgetSkin.ARENDELLE_CRYSTAL) "fjord48:$safeId" else if (skin == WidgetSkin.BANCHO_SUSHI) "bancho31:$safeId" else if (skin == WidgetSkin.BANANA_MOON_LAB) "moon32:$safeId" else if (skin == WidgetSkin.ACE_COURT) "court35:$safeId" else if (skin == WidgetSkin.JUXIALOU_CHEF) "jux34:$safeId" else if (skin == WidgetSkin.EGGY_RAINBOW_HOUSE) "eggy37:$safeId" else if (skin == WidgetSkin.CHUNTIAN_CAFE) "cafe47:$safeId" else if (skin == WidgetSkin.ONSEN_PRESIDENT) "kairo46:$safeId" else if (skin == WidgetSkin.UNCLE_ZODIAC) "uncle51:$safeId" else if (skin == WidgetSkin.DUNHUANG_LOTUS) "dunhuang58:$safeId" else if (skin == WidgetSkin.WONKA_TICKET) "wonka56:$safeId" else if (skin == WidgetSkin.BUTTERBEAR_BAKERY) "butter54:$safeId" else if (skin == WidgetSkin.PIXIU_JADE) "pixiu50:$safeId" else if (skin == WidgetSkin.SUBWAY_BOARD) "subway53:$safeId" else if (skin == WidgetSkin.YUZU_ONSEN) "onsen55:$safeId" else if (skin == WidgetSkin.YOROZUYA_WAVE) "yorozuya43:$safeId" else if (skin == WidgetSkin.MENDL_KEYS) "mendl40:$safeId" else if (skin == WidgetSkin.STARRY_PAYDAY) "starry36:$safeId" else if (skin == WidgetSkin.HAMM_CLOUD_BANK) "toy25:$safeId" else if (skin == WidgetSkin.SAKURA_CLEAR_JOURNAL) "sakura29:$safeId" else if (skin == WidgetSkin.PAWPSICLE_STAND) "paw28:$safeId" else if (skin == WidgetSkin.VILLAGE_TILL) "village33:$safeId" else if (skin == WidgetSkin.GRASSLAND_PAN) "grass38:$safeId" else if (skin == WidgetSkin.MOOMIN_HANDBAG) "moomin39:$safeId" else if (skin == WidgetSkin.KIRBY_MOCHI_HOUSE) "kirby30:$safeId" else if (skin == WidgetSkin.ANYA_PEANUT_VAULT) "pv27:$safeId" else if (skin == WidgetSkin.JERRY_CHEESE_VAULT) "cheese:$safeId" else if (skin == WidgetSkin.MISAE_CHOCOBI) "misae:$safeId" else if (skin == WidgetSkin.B612_ROSE) "b612:$safeId" else if (skin == WidgetSkin.EMERALD_EXCHANGE) "emerald:$safeId" else if (skin == WidgetSkin.MOLE_BEAN_BANK) "mole24:$safeId" else if (skin == WidgetSkin.TOPAZ_NUMBY) "topaz:$safeId" else if (skin == WidgetSkin.HYRULE_RUPEES) "hyrule:$safeId" else if (skin == WidgetSkin.PALACE_ALLOWANCE) "palace:$safeId" else if (skin == WidgetSkin.WORLD_PROPERTY_BANK) "world-bank:$safeId" else if (skin == WidgetSkin.BELLS_ISLAND) "bells-island:$safeId" else if (skin == WidgetSkin.TONGFU_INN) "tongfu:$safeId" else if (skin == WidgetSkin.MARIGOLD_YARD) "marigold:$safeId" else if (skin == WidgetSkin.WEEDING) "weeding:$safeId" else if (skin == WidgetSkin.CLOUD_PATISSERIE) "cloud-patisserie:$safeId" else if (skin == WidgetSkin.POKEMON_CENTER) "pokemon-center:$safeId" else if (skin == WidgetSkin.MAHJONG) "mahjong:$safeId" else if (skin == WidgetSkin.BEIKA_OFFICE) "beika:$safeId" else if (skin == WidgetSkin.JOURNEY_WEST) "journey:$safeId" else if (skin == WidgetSkin.RIFT_SHOP) "rift:$safeId" else if (skin == WidgetSkin.QQ_FARM) "qqfarm:$safeId" else if (skin == WidgetSkin.POCKET_FARM) "farm:$safeId" else if (isMilky) "milk:$safeId" else if (useT3) "t3:$safeId" else safeId
        stickerCache.get(cacheKey)?.takeIf { !it.isRecycled }?.let { return it }

        val dir = if (skin.themePack != null) "web/themes/${skin.themePack}/assets/category-icons" else if (skin == WidgetSkin.SEINE_MENU) SeineMenuArt.CATEGORY_DIR else if (skin == WidgetSkin.BRICK_STUD_VAULT) BrickVaultArt.CATEGORY_DIR else if (skin == WidgetSkin.NYANKO_BANK) NyankoArt.CATEGORY_DIR else if (skin == WidgetSkin.CARROT_DEFENSE) CarrotArt.CATEGORY_DIR else if (skin == WidgetSkin.CAMP_D20) CampD20Art.CATEGORY_DIR else if (skin == WidgetSkin.SHOHOKU_COURT) ShohokuArt.CATEGORY_DIR else if (skin == WidgetSkin.TANGERINE_TREASURY) TangerineArt.CATEGORY_DIR else if (skin == WidgetSkin.ARENDELLE_CRYSTAL) ArendelleArt.CATEGORY_DIR else if (skin == WidgetSkin.BANCHO_SUSHI) BanchoArt.CATEGORY_DIR else if (skin == WidgetSkin.BANANA_MOON_LAB) MoonLabArt.CATEGORY_DIR else if (skin == WidgetSkin.ACE_COURT) CourtArt.CATEGORY_DIR else if (skin == WidgetSkin.JUXIALOU_CHEF) JuxialouArt.CATEGORY_DIR else if (skin == WidgetSkin.EGGY_RAINBOW_HOUSE) EggyIslandArt.CATEGORY_DIR else if (skin == WidgetSkin.CHUNTIAN_CAFE) ChuntianArt.CATEGORY_DIR else if (skin == WidgetSkin.ONSEN_PRESIDENT) KairoArt.CATEGORY_DIR else if (skin == WidgetSkin.UNCLE_ZODIAC) UncleVaultArt.CATEGORY_DIR else if (skin == WidgetSkin.DUNHUANG_LOTUS) DunhuangArt.CATEGORY_DIR else if (skin == WidgetSkin.WONKA_TICKET) WonkaArt.CATEGORY_DIR else if (skin == WidgetSkin.BUTTERBEAR_BAKERY) ButterbearArt.CATEGORY_DIR else if (skin == WidgetSkin.PIXIU_JADE) PixiuArt.CATEGORY_DIR else if (skin == WidgetSkin.SUBWAY_BOARD) SubwayBoardArt.CATEGORY_DIR else if (skin == WidgetSkin.YUZU_ONSEN) OnsenArt.CATEGORY_DIR else if (skin == WidgetSkin.YOROZUYA_WAVE) YorozuyaArt.CATEGORY_DIR else if (skin == WidgetSkin.MENDL_KEYS) MendlArt.CATEGORY_DIR else if (skin == WidgetSkin.STARRY_PAYDAY) StarryArt.CATEGORY_DIR else if (skin == WidgetSkin.HAMM_CLOUD_BANK) ToyStoryArt.CATEGORY_DIR else if (skin == WidgetSkin.SAKURA_CLEAR_JOURNAL) SakuraJournalArt.CATEGORY_DIR else if (skin == WidgetSkin.PAWPSICLE_STAND) PawpsicleStandArt.CATEGORY_DIR else if (skin == WidgetSkin.VILLAGE_TILL) VillageTillArt.CATEGORY_DIR else if (skin == WidgetSkin.GRASSLAND_PAN) GrasslandArt.CATEGORY_DIR else if (skin == WidgetSkin.MOOMIN_HANDBAG) MoominInk.CATEGORY_DIR else if (skin == WidgetSkin.KIRBY_MOCHI_HOUSE) KirbyMochiArt.CATEGORY_DIR else if (skin == WidgetSkin.ANYA_PEANUT_VAULT) PeanutVaultArt.CATEGORY_DIR else if (skin == WidgetSkin.JERRY_CHEESE_VAULT) CheeseVaultArt.CATEGORY_DIR else if (skin == WidgetSkin.MISAE_CHOCOBI) MisaeArt.CATEGORY_DIR else if (skin == WidgetSkin.B612_ROSE) B612Art.CATEGORY_DIR else if (skin == WidgetSkin.EMERALD_EXCHANGE) EmeraldExchangeArt.CATEGORY_DIR else if (skin == WidgetSkin.MOLE_BEAN_BANK) MoleManorArt.CATEGORY_DIR else if (skin == WidgetSkin.TOPAZ_NUMBY) TopazArt.CATEGORY_DIR else if (skin == WidgetSkin.HYRULE_RUPEES) HyruleArt.CATEGORY_DIR else if (skin == WidgetSkin.PALACE_ALLOWANCE) PalaceArt.CATEGORY_DIR else if (skin == WidgetSkin.WORLD_PROPERTY_BANK) WorldBankArt.CATEGORY_DIR else if (skin == WidgetSkin.BELLS_ISLAND) BellsIslandArt.CATEGORY_DIR else if (skin == WidgetSkin.TONGFU_INN) TongfuArt.CATEGORY_DIR else if (skin == WidgetSkin.MARIGOLD_YARD) MarigoldArt.CATEGORY_DIR else if (skin == WidgetSkin.WEEDING) WeedingArt.CATEGORY_DIR else if (skin == WidgetSkin.CLOUD_PATISSERIE) CloudPatisserieArt.CATEGORY_DIR else if (skin == WidgetSkin.POKEMON_CENTER) PokemonCenterArt.CATEGORY_DIR else if (skin == WidgetSkin.MAHJONG) MahjongArt.CATEGORY_DIR else if (skin == WidgetSkin.BEIKA_OFFICE) BeikaOfficeArt.CATEGORY_DIR else if (skin == WidgetSkin.JOURNEY_WEST) JourneyWestArt.CATEGORY_DIR else if (skin == WidgetSkin.RIFT_SHOP) RiftShopArt.CATEGORY_DIR else if (skin == WidgetSkin.QQ_FARM) QqFarmArt.CATEGORY_DIR else if (skin == WidgetSkin.POCKET_FARM) PocketFarmArt.CATEGORY_DIR else if (isMilky) "web/themes/theme-4/assets/category-icons" else if (useT3) STICKER_ASSET_DIR_T3 else STICKER_ASSET_DIR
        val candidates = if (safeId == "default") listOf("default") else listOf(safeId, "default")
        for (candidate in candidates) {
            val decoded = runCatching {
                net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, if (skin == WidgetSkin.HAMM_CLOUD_BANK || skin == WidgetSkin.PAWPSICLE_STAND || skin == WidgetSkin.KIRBY_MOCHI_HOUSE || skin == WidgetSkin.ANYA_PEANUT_VAULT || skin == WidgetSkin.JERRY_CHEESE_VAULT) "$dir/$candidate.webp" else "$dir/$candidate.png").use { stream ->
                    val raw = BitmapFactory.decodeStream(stream) ?: return@use null
                    if (raw.width <= 96 && raw.height <= 96) {
                        raw
                    } else {
                        val scaled = Bitmap.createScaledBitmap(raw, 96, 96, true)
                        if (scaled !== raw) raw.recycle()
                        scaled
                    }
                }
            }.getOrNull()
            if (decoded != null) {
                stickerCache.put(cacheKey, decoded)
                return decoded
            }
        }
        return null
    }

    private fun drawCardRim(canvas: Canvas, cardRect: RectF, radius: Float, dp: (Float) -> Float) {
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(1.1f)
            color = COLOR_WHITE_RIM
        }
        val inset = dp(0.6f)
        canvas.drawRoundRect(
            RectF(cardRect.left + inset, cardRect.top + inset, cardRect.right - inset, cardRect.bottom - inset),
            radius - inset,
            radius - inset,
            rimPaint,
        )
        rimPaint.strokeWidth = dp(0.6f)
        rimPaint.color = COLOR_OUTER_HAIRLINE
        canvas.drawRoundRect(
            RectF(cardRect.left + dp(0.3f), cardRect.top + dp(0.3f), cardRect.right - dp(0.3f), cardRect.bottom - dp(0.3f)),
            radius,
            radius,
            rimPaint,
        )
    }

    private fun createTextPaint(): TextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        fontFeatureSettings = "tnum"
    }

    private fun baselineY(centerY: Float, paint: Paint): Float {
        val fm = paint.fontMetrics
        return centerY - (fm.ascent + fm.descent) * 0.5f
    }
}
