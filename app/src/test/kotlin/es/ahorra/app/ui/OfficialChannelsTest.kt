package es.ahorra.app.ui

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** RC4: Instagram es el único canal social oficial; ningún otro canal inventado en código ni recursos. */
class OfficialChannelsTest {
    @Test
    fun instagramIsTheExactOfficialProfile() {
        assertEquals("https://www.instagram.com/gomv.agency?bqrl=MW4wbG9vcmJxeWFuYQ==", OfficialChannels.INSTAGRAM_URL)
        assertEquals("@gomv.agency", OfficialChannels.INSTAGRAM_HANDLE)
    }

    @Test
    fun noOtherSocialNetworksOrInventedContactChannelsInSources() {
        val root = listOf(File("src/main"), File("app/src/main")).first { it.exists() }
        val forbidden = Regex("facebook\\.com|fb\\.com|tiktok\\.com|twitter\\.com|x\\.com/|linkedin\\.com|youtube\\.com|youtu\\.be|t\\.me/|wa\\.me|mailto:|tel:", RegexOption.IGNORE_CASE)
        val hits = root.walkTopDown().filter { it.isFile && it.extension in setOf("kt", "xml") }
            .flatMap { f -> f.readLines().mapIndexedNotNull { i, l -> if (forbidden.containsMatchIn(l) && !l.trimStart().startsWith("//") && !l.trimStart().startsWith("*")) "${f.name}:${i + 1}" else null } }
            .toList()
        assertTrue(hits.isEmpty(), "canales no oficiales: $hits")
    }

    @Test
    fun onlyOneUrlLiteralPointsToInstagram() {
        val root = listOf(File("src/main"), File("app/src/main")).first { it.exists() }
        val n = root.walkTopDown().filter { it.isFile && it.extension == "kt" }.sumOf { f -> Regex("instagram\\.com").findAll(f.readText()).count() }
        assertEquals(1, n)
    }
}
