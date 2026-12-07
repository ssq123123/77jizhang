package net.ankio.ledger.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.drawable.Drawable
import android.net.Uri
import android.util.Base64
import android.util.Log
import net.ankio.ledger.core.Direction
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import kotlin.math.roundToInt

internal class CategoryIcons(private val context: Context) {
    companion object {
        const val ASSETS = "web/themes/theme-2/assets/category-icons"
        const val ASSETS_THEME_THREE = "web/themes/theme-3/assets/category-icons"
        const val MAX_PHOTO_TEXT = 220_000
        const val PHOTO_PREFIX = "photo:"
        private const val SIZE = 192
        private val namedCategoryThemes = setOf(
            "theme-willow-plumbob",
            "theme-grizzco-golden-egg",
            "theme-pellet-maze",
            "theme-coffee-jelly-flyer",
            "theme-daruma-coin-cart",
            "theme-grapevine-gold-seed",
            "theme-pinegrove-honey-wages",
            "theme-redwood-coop-tote",
            "theme-marmalade-suitcase",
            "theme-bagend-arkenstone",
            "theme-picnic-lens", "theme-neiku-abacus", "theme-forest-guild",
            "theme-clover-postcards", "theme-palico-canteen", "theme-elixir-vault",
            "theme-bridge-wallet-care", "theme-storybook-doors", "theme-jade-bun-shop",
            "theme-sunday-lasagna",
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
            "theme-goosecity-counter", "theme-yuuka-calculator", "theme-wheat-merchant",
            "theme-alchemy-watch", "theme-bubble-kart", "theme-peter-avenue-bank",
            "theme-gummy-airship", "theme-woodland-honey-larder", "theme-rabbit-tea-china",
            "theme-brownstone-cookie-jar",
            "theme-lunar-prism-ledger", "theme-attic-tandem-savings", "theme-xihong-chequebook",
            "theme-nadoutong-travel", "theme-wumen-treasure-basin", "theme-tutu-pocket-jar",
            "theme-dune-silver-freight", "theme-finishline-crown", "theme-northsea-birch-harbor",
            "theme-unicorn-chart-log",
        )
        private val digestPattern = Regex("[a-f0-9]{64}")
        private val bookPattern = Regex("ledger(?:-cloud-[a-f0-9-]{36})?\\.db")
        private val expense = mapOf(
            "餐饮" to "dining", "交通" to "transit", "购物" to "shopping", "娱乐" to "entertainment",
            "居住" to "housing", "医疗" to "medical", "教育" to "education", "服饰" to "clothing",
            "日用" to "household", "通讯" to "phone", "人情" to "social", "其他" to "other"
        )
        private val income = mapOf(
            "工资" to "salary", "奖金" to "bonus", "礼物" to "gift",
            "退款" to "refund", "其他收入" to "other-income"
        )

        private fun defaults(direction: Direction) = if (direction == Direction.EXPENSE) expense else income
        fun isBuiltIn(category: CustomCategory) = category.name in defaults(category.direction)
    }

    private val library by lazy {
        requireNotNull(context.assets.list(ASSETS)).filter { it.endsWith(".png") }
            .mapTo(hashSetOf()) { it.removeSuffix(".png") }
    }

    private fun prefs(book: String) = context.getSharedPreferences("category-icons-${checkedBook(book)}", Context.MODE_PRIVATE)
    private fun orderPrefs(book: String) = context.getSharedPreferences("category-order-${checkedBook(book)}", Context.MODE_PRIVATE)
    private fun billPrefs(book: String) = context.getSharedPreferences("bill-icons-${checkedBook(book)}", Context.MODE_PRIVATE)
    private fun checkedBook(book: String) = book.also { require(bookPattern.matches(it)) { "账本标识无效" } }
    private fun key(category: CustomCategory) = "${category.direction.name.lowercase()}:${category.name}"
    private fun photoFile(book: String, digest: String): File {
        require(digestPattern.matches(digest)) { "图片标识无效" }
        return File(context.filesDir, "category-icons/${checkedBook(book)}/$digest.png")
    }

    fun state(book: String): JSONObject {
        val choices = JSONObject()
        prefs(book).all.forEach { (key, value) -> choices.put(key, value as String) }
        val order = JSONObject()
        val orderStore = orderPrefs(book)
        Direction.entries.forEach { dir ->
            val dirKey = dir.name.lowercase()
            val raw = orderStore.getString(dirKey, null)
            if (!raw.isNullOrBlank()) {
                runCatching { JSONArray(raw) }.getOrNull()?.let { order.put(dirKey, it) }
            }
        }
        return JSONObject().put("book", book).put("choices", choices).put("order", order)
    }

    @Synchronized
    fun saveOrder(book: String, direction: Direction, orderedNames: List<String>) {
        val clean = orderedNames.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val arr = JSONArray(clean).toString()
        check(orderPrefs(book).edit().putString(direction.name.lowercase(), arr).commit()) {
            "分类排序保存失败"
        }
    }

    fun isBundledIcon(id: String) = id in library

    fun billIcon(book: String, uid: String): String? = billPrefs(book).getString(uid, null)

    fun saveBillIcon(book: String, uid: String, id: String) {
        val preferences = billPrefs(book)
        if (!preferences.edit().putString(uid, id).commit()) {
            preferences.edit().remove(uid).apply()
            error("本笔图标保存失败")
        }
    }

    fun readPhoto(book: String, digest: String): ByteArray? =
        photoFile(book, digest).takeIf(File::isFile)?.readBytes()

    fun drawable(book: String, direction: Direction, name: String): Drawable? {
        val reference = prefs(book).getString(key(CustomCategory(name, direction)), null)
            ?: (defaults(direction)[name] ?: "default")
        if (reference.startsWith(PHOTO_PREFIX)) {
            val file = photoFile(book, reference.removePrefix(PHOTO_PREFIX))
            return file.takeIf(File::isFile)?.inputStream()?.use { Drawable.createFromStream(it, file.name) }
        }
        val themeId = net.ankio.ledger.ui.theme.AppAppearance.current(context).id
        if (themeId in namedCategoryThemes) {
            val path = "web/themes/$themeId/assets/category-icons/$reference.png"
            return net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { Drawable.createFromStream(it, path) }
        }
        if (themeId == "theme-27") {
            val path = "${net.ankio.ledger.ui.theme.twentyseventh.PeanutVaultArt.CATEGORY_DIR}/$reference.webp"
            return net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { Drawable.createFromStream(it, path) }
        }
        if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-28") {
            val path = "${net.ankio.ledger.ui.theme.twentyeighth.PawpsicleStandArt.CATEGORY_DIR}/$reference.webp"
            return net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { Drawable.createFromStream(it, path) }
        }
        if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-42") {
            val path = "${net.ankio.ledger.ui.theme.fortysecond.NyankoArt.CATEGORY_DIR}/$reference.png"
            return net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { Drawable.createFromStream(it, path) }
        }
        val cheeseVault = net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-26"
        if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-33") {
            val path = "${net.ankio.ledger.ui.theme.thirtythird.VillageTillArt.CATEGORY_DIR}/$reference.png"
            return net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { Drawable.createFromStream(it, path) }
        }
        if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-36") {
            val path = "${net.ankio.ledger.ui.theme.thirtysixth.StarryArt.CATEGORY_DIR}/$reference.png"
            return net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { Drawable.createFromStream(it, path) }
        }
        if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-35") {
            val path = "${net.ankio.ledger.ui.theme.thirtyfifth.CourtArt.CATEGORY_DIR}/$reference.png"
            return net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { Drawable.createFromStream(it, path) }
        }
        if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-38") {
            val path = "${net.ankio.ledger.ui.theme.grassland.GrasslandArt.CATEGORY_DIR}/$reference.png"
            return net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { Drawable.createFromStream(it, path) }
        }
        if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-32") {
            val path = "${net.ankio.ledger.ui.theme.thirtysecond.MoonLabArt.CATEGORY_DIR}/$reference.png"
            return net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { Drawable.createFromStream(it, path) }
        }
        if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-31") {
            val path = "${net.ankio.ledger.ui.theme.thirtyfirst.BanchoArt.CATEGORY_DIR}/$reference.png"
            return net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { Drawable.createFromStream(it, path) }
        }
        if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-39") {
            val path = "${net.ankio.ledger.ui.theme.thirtyninth.MoominInk.CATEGORY_DIR}/$reference.png"
            return net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { Drawable.createFromStream(it, path) }
        }
        if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-30") {
            val path = "${net.ankio.ledger.ui.theme.thirtieth.KirbyMochiArt.CATEGORY_DIR}/$reference.webp"
            return net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { Drawable.createFromStream(it, path) }
        }
        if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-25") {
            val path = "${net.ankio.ledger.ui.theme.twentyfifth.ToyStoryArt.CATEGORY_DIR}/$reference.webp"
            return net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { Drawable.createFromStream(it, path) }
        }
        if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-46") {
            val path = "${net.ankio.ledger.ui.theme.fortysixth.KairoArt.CATEGORY_DIR}/$reference.png"
            return net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { Drawable.createFromStream(it, path) }
        }
        val assetsDir = if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-54") net.ankio.ledger.ui.theme.fiftyfourth.ButterbearArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-57") net.ankio.ledger.ui.theme.fiftyseventh.SeineMenuArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-45") net.ankio.ledger.ui.theme.fortyfifth.BrickVaultArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-44") net.ankio.ledger.ui.theme.fortyfourth.CarrotArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-49") net.ankio.ledger.ui.theme.fortyninth.CampD20Art.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-52") net.ankio.ledger.ui.theme.fiftysecond.ShohokuArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-41") net.ankio.ledger.ui.theme.fortyfirst.TangerineArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-48") net.ankio.ledger.ui.theme.fortyeighth.ArendelleArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-34") net.ankio.ledger.ui.theme.thirtyfourth.JuxialouArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-37") net.ankio.ledger.ui.theme.thirtyseventh.EggyIslandArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-47") net.ankio.ledger.ui.theme.fortyseventh.ChuntianArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-43") net.ankio.ledger.ui.theme.fortythird.YorozuyaArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-40") net.ankio.ledger.ui.theme.fortieth.MendlArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-58") net.ankio.ledger.ui.theme.fiftyeighth.DunhuangArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-56") net.ankio.ledger.ui.theme.fiftysixth.WonkaArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-50") net.ankio.ledger.ui.theme.fiftieth.PixiuArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-53") net.ankio.ledger.ui.theme.fiftythird.SubwayBoardArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-51") net.ankio.ledger.ui.theme.fiftyfirst.UncleVaultArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-55") net.ankio.ledger.ui.theme.fiftyfifth.OnsenArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-29") net.ankio.ledger.ui.theme.twentyninth.SakuraJournalArt.CATEGORY_DIR else if (cheeseVault) net.ankio.ledger.ui.theme.twentysixth.CheeseVaultArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-22") net.ankio.ledger.ui.theme.twentysecond.MisaeArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-24") net.ankio.ledger.ui.theme.twentyfourth.MoleManorArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-23") net.ankio.ledger.ui.theme.twentythird.B612Art.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-19") net.ankio.ledger.ui.theme.nineteenth.EmeraldExchangeArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-21") net.ankio.ledger.ui.theme.twentyfirst.TopazArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-18") net.ankio.ledger.ui.theme.eighteenth.HyruleArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-16") net.ankio.ledger.ui.theme.sixteenth.PalaceArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-20") net.ankio.ledger.ui.theme.twentieth.WorldBankArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-17") net.ankio.ledger.ui.theme.seventeenth.BellsIslandArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-15") net.ankio.ledger.ui.theme.fifteenth.TongfuArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-14") net.ankio.ledger.ui.theme.fourteenth.MarigoldArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-11") net.ankio.ledger.ui.theme.eleventh.WeedingArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-12") net.ankio.ledger.ui.theme.twelfth.CloudPatisserieArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-13") net.ankio.ledger.ui.theme.thirteenth.PokemonCenterArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-10") net.ankio.ledger.ui.theme.tenth.MahjongArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-9") net.ankio.ledger.ui.theme.ninth.BeikaOfficeArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-7") net.ankio.ledger.ui.theme.seventh.JourneyWestArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-8") net.ankio.ledger.ui.theme.eighth.RiftShopArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-6") net.ankio.ledger.ui.theme.sixth.QqFarmArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-5") net.ankio.ledger.ui.theme.fifth.PocketFarmArt.CATEGORY_DIR else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-4") "web/themes/theme-4/assets/category-icons" else if (net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-3") ASSETS_THEME_THREE else ASSETS
        val path = if (cheeseVault) "$assetsDir/$reference.webp" else "$assetsDir/$reference.png"
        return net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, path).use { Drawable.createFromStream(it, path) }
    }

    fun preview(uri: Uri): String {
        val image = ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val width = info.size.width
            val height = info.size.height
            val ratio = (576.0 / maxOf(width, height)).coerceAtMost(1.0)
            decoder.setTargetSize((width * ratio).roundToInt().coerceAtLeast(1), (height * ratio).roundToInt().coerceAtLeast(1))
        }
        val size = minOf(image.width, image.height)
        val crop = Bitmap.createBitmap(image, (image.width - size) / 2, (image.height - size) / 2, size, size)
        val icon = Bitmap.createScaledBitmap(crop, SIZE, SIZE, true)
        try {
            val bytes = ByteArrayOutputStream().use { out ->
                check(icon.compress(Bitmap.CompressFormat.PNG, 100, out)) { "图片处理失败" }
                out.toByteArray()
            }
            return Base64.encodeToString(bytes, Base64.NO_WRAP)
        } finally {
            if (icon !== crop) icon.recycle()
            if (crop !== image) crop.recycle()
            image.recycle()
        }
    }

    @Synchronized
    fun save(book: String, category: CustomCategory, id: String, photo: String) {
        require(photo.length <= MAX_PHOTO_TEXT && (photo.isEmpty() || id.isEmpty())) { "图片数据无效" }
        require(id.isEmpty() || id in library) { "请选择图标库中的图标" }
        val preferences = prefs(book)
        val key = key(category)
        val before = preferences.getString(key, null)
        val value = if (photo.isEmpty()) id.takeIf { it.isNotEmpty() && it != (defaults(category.direction)[category.name] ?: "default") }
        else savePhoto(book, photo)
        if (value == before) return
        if (!preferences.edit().putString(key, value).commit()) {
            preferences.edit().putString(key, before).commit()
            removeUnusedPhoto(book, value)
            error("分类图标保存失败")
        }
        removeUnusedPhoto(book, before)
    }

    private fun savePhoto(book: String, photo: String): String {
        val bytes = Base64.decode(photo, Base64.NO_WRAP)
        val dimensions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, dimensions)
        require(dimensions.outMimeType == "image/png" && dimensions.outWidth == SIZE && dimensions.outHeight == SIZE) {
            "请重新从相册选图"
        }
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
        val target = photoFile(book, digest)
        if (!target.isFile) {
            val dir = requireNotNull(target.parentFile)
            check(dir.isDirectory || dir.mkdirs()) { "无法保存分类图片" }
            val temp = File.createTempFile("icon-", ".tmp", dir)
            try {
                temp.writeBytes(bytes)
                Files.move(temp.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE)
            } finally {
                temp.delete()
            }
        }
        return "$PHOTO_PREFIX$digest"
    }

    private fun removeUnusedPhoto(book: String, reference: String?) {
        if (reference == null || !reference.startsWith(PHOTO_PREFIX) || prefs(book).all.containsValue(reference)) return
        val file = photoFile(book, reference.removePrefix(PHOTO_PREFIX))
        if (file.isFile && !file.delete()) Log.w("CategoryIcons", "Could not remove an unused photo")
    }
}
