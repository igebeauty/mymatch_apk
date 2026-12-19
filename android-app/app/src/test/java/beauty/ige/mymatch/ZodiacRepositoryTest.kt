package beauty.ige.mymatch

import beauty.ige.mymatch.data.AppRoute
import beauty.ige.mymatch.data.MonthDay
import beauty.ige.mymatch.data.ZodiacRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

class ZodiacRepositoryTest {

    private lateinit var repo: ZodiacRepository

    @Before
    fun setUp() {
        val candidates = listOf(
            File("src/main/assets/data/zodiac_bundle.json"),
            File("app/src/main/assets/data/zodiac_bundle.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate zodiac_bundle.json in test working directory: ${File(".").absolutePath}")
        repo = ZodiacRepository.fromJsonString(file.readText(Charsets.UTF_8))
    }

    @Test
    fun all16LanguagesAnd12SignsPresentWithCompleteData() {
        assertEquals(16, repo.languages.size)
        assertEquals(12, repo.signOrder.size)

        for (langOpt in repo.languages) {
            val lang = langOpt.code
            val ui = repo.getUI(lang)
            assertEquals(12, ui.monthsShort.size)
            assertEquals(12, ui.monthsLong.size)
            assertEquals(4, ui.elements.size)
            assertEquals(3, ui.qualities.size)

            val themeCopy = repo.getThemeCopy(lang)
            assertTrue(themeCopy.title.isNotBlank())
            assertTrue(themeCopy.system.isNotBlank())

            for (signId in repo.signOrder) {
                val def = repo.getSignDef(signId)
                assertEquals(3, def.bestMatches.size)

                val copy = repo.getSignCopy(lang, signId)
                assertTrue("$lang/$signId missing name", copy.name.isNotBlank())
                assertTrue("$lang/$signId missing planet", copy.planet.isNotBlank())
                assertTrue("$lang/$signId missing archetype", copy.archetype.isNotBlank())
                assertTrue("$lang/$signId missing loveEssence", copy.loveEssence.isNotBlank())
                assertEquals("$lang/$signId positive traits", 5, copy.positiveTraits.size)
                assertEquals("$lang/$signId negative traits", 5, copy.negativeTraits.size)
            }
        }
    }

    @Test
    fun birthdayLookupMatchesWebsiteDateRangesExactly() {
        assertEquals("aries", repo.getSignByBirthday(3, 21))
        assertEquals("aries", repo.getSignByBirthday(4, 20))
        assertEquals("taurus", repo.getSignByBirthday(4, 21))
        assertEquals("gemini", repo.getSignByBirthday(6, 1))
        assertEquals("cancer", repo.getSignByBirthday(7, 4))
        assertEquals("leo", repo.getSignByBirthday(8, 15))
        assertEquals("virgo", repo.getSignByBirthday(9, 10))
        assertEquals("libra", repo.getSignByBirthday(10, 12))
        assertEquals("scorpio", repo.getSignByBirthday(11, 11))
        assertEquals("sagittarius", repo.getSignByBirthday(12, 1))
        assertEquals("capricorn", repo.getSignByBirthday(12, 25))
        assertEquals("capricorn", repo.getSignByBirthday(1, 5))
        assertEquals("aquarius", repo.getSignByBirthday(2, 10))
        assertEquals("pisces", repo.getSignByBirthday(3, 19))
    }

    @Test
    fun compatibilityPercentageAndReadingsMatchWebsiteLogic() {
        assertEquals(98, repo.computeMatchPercent("aries", "leo"))
        assertEquals(94, repo.computeMatchPercent("aries", "sagittarius"))
        assertEquals(90, repo.computeMatchPercent("aries", "libra"))
        assertEquals(85, repo.computeMatchPercent("aries", "aries"))
        assertEquals(81, repo.computeMatchPercent("aries", "gemini"))
        assertEquals(74, repo.computeMatchPercent("aries", "cancer"))

        val topReading = repo.getPairingReading("en", "aries", "leo")
        assertTrue(topReading.isTopMatch)
        assertTrue(topReading.fullWhy.isNotBlank())
        assertTrue(topReading.balanceTip.isNotBlank())

        val sameSignReading = repo.getPairingReading("en", "aries", "aries")
        assertFalse(sameSignReading.isTopMatch)
        assertTrue(sameSignReading.fullWhy.contains("Aries"))

        val diffReading = repo.getPairingReading("fr", "aries", "taurus")
        assertFalse(diffReading.isTopMatch)
        assertFalse(diffReading.fullWhy.contains("{mySign}"))
        assertFalse(diffReading.fullWhy.contains("{partnerSign}"))
    }

    @Test
    fun dateRangeFormattingFollowsLocaleConventions() {
        val en = repo.formatDateRange("en", MonthDay(3, 21), MonthDay(4, 20), true)
        assertEquals("Mar 21 – Apr 20", en)

        val de = repo.formatDateRange("de", MonthDay(3, 21), MonthDay(4, 20), true)
        assertEquals("21. Mär – 20. Apr", de)

        val ja = repo.formatDateRange("ja", MonthDay(3, 21), MonthDay(4, 20), true)
        assertEquals("3月21日 – 4月20日", ja)

        val nl = repo.formatDateRange("nl", MonthDay(3, 21), MonthDay(4, 20), true)
        assertEquals("21 Mrt – 20 Apr", nl)
    }

    @Test
    fun deepLinkParsingAndFallbacksAreSafe() {
        assertEquals(
            AppRoute.Partner("scorpio", "pisces"),
            repo.parseDeepLinkParams("partner", "SCORPIO", "Pisces")
        )
        assertEquals(
            AppRoute.Matches("libra"),
            repo.parseDeepLinkParams("matches", "libra", null)
        )
        assertEquals(
            AppRoute.Matches("aries"),
            repo.parseDeepLinkParams("matches", "invalid_sign", null)
        )
        assertEquals(
            AppRoute.Home("leo"),
            repo.parseDeepLinkParams(null, "leo", null)
        )
        assertNull(repo.parseDeepLinkParams(null, null, null))
    }
}
