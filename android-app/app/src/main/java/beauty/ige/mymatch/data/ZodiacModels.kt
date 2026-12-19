package beauty.ige.mymatch.data

data class LanguageOption(
    val code: String,
    val nativeName: String
)

data class MonthDay(
    val month: Int,
    val day: Int
)

data class SignDef(
    val id: String,
    val element: String,
    val quality: String,
    val rulingPlanet: String,
    val birthStart: MonthDay,
    val birthEnd: MonthDay,
    val bestMatches: List<String>
)

data class PairingText(
    val shortWhy: String,
    val fullWhy: String,
    val balanceTip: String
)

data class PairingReading(
    val isTopMatch: Boolean,
    val shortWhy: String,
    val fullWhy: String,
    val balanceTip: String
)

data class SignCopy(
    val name: String,
    val planet: String,
    val archetype: String,
    val loveEssence: String,
    val positiveTraits: List<String>,
    val negativeTraits: List<String>,
    val matches: Map<String, PairingText>
)

data class UiStrings(
    val appTitle: String,
    val appSubtitle: String,
    val exploreSign: String,
    val noIdeaHelp: String,
    val helpTitle: String,
    val helpSubtitle: String,
    val birthdayPrompt: String,
    val findMySignBtn: String,
    val birthdayFound: String,
    val bestMatchesTitle: String,
    val bestMatchesLead: String,
    val moreInfo: String,
    val topMatchLabel: String,
    val alsoCurious: String,
    val alsoCuriousSub: String,
    val partnerMatchFor: String,
    val whyGoodMatchTitle: String,
    val loveEssenceTitle: String,
    val balanceTipLabel: String,
    val traitsTitle: String,
    val positiveTraitsLabel: String,
    val negativeTraitsLabel: String,
    val partnerTopMatchesTitle: String,
    val backToMatches: String,
    val explorePartnerOwn: String,
    val backToWheel: String,
    val closeButton: String,
    val settingsTitle: String,
    val languageLabel: String,
    val elements: Map<String, String>,
    val qualities: Map<String, String>,
    val monthsShort: List<String>,
    val monthsLong: List<String>,
    val fallbackSameSign: PairingText,
    val fallbackSameElement: PairingText,
    val fallbackDifferent: PairingText
)

data class ThemeCopy(
    val title: String,
    val label: String,
    val system: String,
    val light: String,
    val dark: String
)

data class ZodiacBundle(
    val languages: List<LanguageOption>,
    val signOrder: List<String>,
    val signs: Map<String, SignDef>,
    val ui: Map<String, UiStrings>,
    val signsByLang: Map<String, Map<String, SignCopy>>
)

sealed class AppRoute {
    data class Home(val sign: String) : AppRoute()
    data class Matches(val sign: String) : AppRoute()
    data class Partner(val sign: String, val partner: String) : AppRoute()
}
