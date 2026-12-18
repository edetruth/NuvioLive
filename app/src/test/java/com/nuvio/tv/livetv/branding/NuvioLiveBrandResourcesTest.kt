package com.nuvio.tv.livetv.branding

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The nuviolive variant must not show the old brand: strings, logo art and the colour-icon aliases (#21). */
class NuvioLiveBrandResourcesTest {
    private val appDir: File = listOf(File("."), File("app")).first { File(it, "src/nuviolive/variant").isDirectory }
    private val variantRes = File(appDir, "src/nuviolive/variant/res")
    private val mainRes = File(appDir, "src/main/res")
    private val brandKeys = listOf(
        "update_installed_title", "iptv_crash_title", "iptv_crash_report_page_title", "cd_nuvio_logo",
        "playback_engine_vlc_desc"
    )
    private val stringRegex = Regex("""<string name="([^"]+)"[^>]*>(.*?)</string>""", RegexOption.DOT_MATCHES_ALL)

    private fun stringsOf(dir: File): Map<String, String> =
        dir.listFiles { f -> f.name.startsWith("strings") && f.extension == "xml" }.orEmpty()
            .flatMap { stringRegex.findAll(it.readText()).map { m -> m.groupValues[1] to m.groupValues[2] } }
            .toMap()

    @Test
    fun `variant strings in every language never name the old brand`() {
        val banned = listOf("Nuvio TV Launcher", "Nuvio One", "OneTube")
        val dirs = variantRes.listFiles { f -> f.isDirectory && f.name.startsWith("values") }.orEmpty()
        assertTrue(dirs.size > 30)
        for (dir in dirs) for ((key, value) in stringsOf(dir)) {
            banned.forEach { assertTrue("${dir.name}/$key shows '$it'", !value.contains(it, ignoreCase = true)) }
        }
    }

    @Test
    fun `every language that defines a branded string is overridden in the variant`() {
        val english = stringsOf(File(variantRes, "values"))
        brandKeys.forEach { assertTrue("values/$it missing", it in english) }
        val mainDirs = mainRes.listFiles { f -> f.isDirectory && Regex("values(-[A-Za-z+]+)*").matches(f.name) }.orEmpty()
        for (dir in mainDirs) {
            val mainStrings = stringsOf(dir)
            val variant = stringsOf(File(variantRes, dir.name))
            brandKeys.filter { it in mainStrings }.forEach {
                assertTrue("${dir.name}/$it not overridden", it in variant)
            }
        }
    }

    @Test
    fun `logo art is the Live art as transparent PNGs in every theme colour`() {
        val names = listOf("", "_gold", "_jade", "_rose_gold", "_arctic_blue", "_graphite").map { "app_logo_wordmark$it" }
        for (name in names + "app_logo_mark") {
            val variant = pngHeader(File(variantRes, "drawable-nodpi/$name.png"))
            val old = pngHeader(File(mainRes, "drawable-nodpi/$name.png"))
            assertEquals("$name size", old.take(2), variant.take(2))
            assertEquals("$name is RGBA (has transparency)", 6, variant[2])
        }
    }

    /** width, height, colour type from the PNG header (6 = RGBA). */
    private fun pngHeader(f: File): List<Int> {
        val b = f.inputStream().use { it.readNBytes(26) }
        fun int(at: Int) = ((b[at].toInt() and 255) shl 24) or ((b[at + 1].toInt() and 255) shl 16) or
            ((b[at + 2].toInt() and 255) shl 8) or (b[at + 3].toInt() and 255)
        return listOf(int(16), int(20), b[25].toInt())
    }

    @Test
    fun `colour icon aliases are removed and the picker is switched off`() {
        val manifest = File(appDir, "src/nuviolive/variant/AndroidManifest.xml").readText()
        listOf("ArcticBlue", "Emerald", "RoseGold", "Copper", "Graphite").forEach {
            assertTrue("alias $it", manifest.contains("""android:name=".launcher.AppIcon$it" tools:node="remove""""))
        }
        assertTrue(File(appDir, "nuviolive.gradle").readText().contains("app_icon_picker"))
    }
}
