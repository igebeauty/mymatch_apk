package beauty.ige.mymatch.data

import android.content.Context
import android.net.Uri
import beauty.ige.mymatch.R
import org.json.JSONArray
import org.json.JSONObject

class ZodiacRepository(private val bundle: ZodiacBundle) {

    val languages: List<LanguageOption> get() = bundle.languages
    val signOrder: List<String> get() = bundle.signOrder

    fun isValidLanguage(code: String): Boolean =
        bundle.languages.any { it.code == code }

    fun isValidSign(signId: String): Boolean =
        bundle.signs.containsKey(signId)

    fun normalizeSign(signId: String?): String {
        val clean = signId?.trim()?.lowercase().orEmpty()
        return if (bundle.signs.containsKey(clean)) clean else (bundle.signOrder.firstOrNull() ?: "aries")
    }

    fun getSignDef(signId: String): SignDef =
        bundle.signs[signId] ?: bundle.signs.getValue("aries")

    fun getUI(lang: String): UiStrings =
        bundle.ui[lang] ?: bundle.ui.getValue("en")

    fun getSignCopy(lang: String, signId: String): SignCopy {
        val langMap = bundle.signsByLang[lang] ?: bundle.signsByLang["en"].orEmpty()
        return langMap[signId]
            ?: bundle.signsByLang["en"]?.get(signId)
            ?: SignCopy(
                name = signId.replaceFirstChar { it.uppercase() },
                planet = "",
                archetype = "",
                loveEssence = "",
                positiveTraits = emptyList(),
                negativeTraits = emptyList(),
                matches = emptyMap()
            )
    }

    fun getSignByBirthday(month: Int, day: Int): String {
        for (id in bundle.signOrder) {
            val def = bundle.signs[id] ?: continue
            val s = def.birthStart
            val e = def.birthEnd
            if ((month == s.month && day >= s.day) || (month == e.month && day <= e.day)) {
                return def.id
            }
        }
        return "aries"
    }

    fun isComplementaryElement(a: String, b: String): Boolean =
        (a == "fire" && b == "air") ||
            (a == "air" && b == "fire") ||
            (a == "earth" && b == "water") ||
            (a == "water" && b == "earth")

    fun computeMatchPercent(mySignId: String, partnerId: String): Int {
        val myDef = bundle.signs[mySignId] ?: return 75
        val pDef = bundle.signs[partnerId] ?: return 75
        val rank = myDef.bestMatches.indexOf(partnerId)
        val sameEl = myDef.element == pDef.element
        val compEl = isComplementaryElement(myDef.element, pDef.element)

        return when {
            rank == 0 -> if (sameEl) 98 else if (compEl) 96 else 95
            rank == 1 -> if (sameEl) 94 else if (compEl) 93 else 92
            rank == 2 -> if (sameEl) 91 else if (compEl) 90 else 89
            mySignId == partnerId -> 85
            sameEl -> 87
            compEl -> 81
            else -> 74
        }
    }

    fun getPairingReading(lang: String, mySignId: String, partnerSignId: String): PairingReading {
        val ui = getUI(lang)
        val myDef = getSignDef(mySignId)
        val partnerDef = getSignDef(partnerSignId)
        val myCopy = getSignCopy(lang, mySignId)
        val partnerCopy = getSignCopy(lang, partnerSignId)

        val isTopMatch = myDef.bestMatches.contains(partnerSignId)
        val custom = myCopy.matches[partnerSignId]
        if (custom != null) {
            return PairingReading(
                isTopMatch = isTopMatch,
                shortWhy = custom.shortWhy,
                fullWhy = custom.fullWhy,
                balanceTip = custom.balanceTip
            )
        }

        val sameSign = mySignId == partnerSignId
        val sameElement = myDef.element == partnerDef.element
        val myEl = ui.elements[myDef.element] ?: myDef.element
        val partnerEl = ui.elements[partnerDef.element] ?: partnerDef.element

        val tpl = when {
            sameSign -> ui.fallbackSameSign
            sameElement -> ui.fallbackSameElement
            else -> ui.fallbackDifferent
        }

        fun fill(template: String): String =
            template
                .replace("{mySign}", myCopy.name)
                .replace("{partnerSign}", partnerCopy.name)
                .replace("{myEl}", myEl)
                .replace("{partnerEl}", partnerEl)

        return PairingReading(
            isTopMatch = false,
            shortWhy = fill(tpl.shortWhy),
            fullWhy = fill(tpl.fullWhy),
            balanceTip = fill(tpl.balanceTip)
        )
    }

    fun formatMonthDay(lang: String, md: MonthDay, isShort: Boolean): String {
        val ui = getUI(lang)
        val list = if (isShort) ui.monthsShort else ui.monthsLong
        val monthLabel = list.getOrElse(md.month - 1) { md.month.toString() }
        return when (lang) {
            "zh", "ja" -> "$monthLabel${md.day}日"
            "ko" -> "$monthLabel ${md.day}일"
            "de" -> "${md.day}. $monthLabel"
            "fr", "es", "it", "pt", "nl", "ru", "bg", "pl", "tr", "hi", "ar" -> "${md.day} $monthLabel"
            else -> "$monthLabel ${md.day}"
        }
    }

    fun formatDateRange(lang: String, start: MonthDay, end: MonthDay, isShort: Boolean): String =
        "${formatMonthDay(lang, start, isShort)} – ${formatMonthDay(lang, end, isShort)}"

    fun getThemeCopy(lang: String): ThemeCopy =
        THEME_COPY[lang] ?: THEME_COPY.getValue("en")

    fun parseDeepLink(uri: Uri?): AppRoute? {
        if (uri == null) return null
        return parseDeepLinkParams(
            view = uri.getQueryParameter("view"),
            sign = uri.getQueryParameter("sign"),
            partner = uri.getQueryParameter("partner")
        )
    }

    fun parseDeepLinkParams(view: String?, sign: String?, partner: String?): AppRoute? {
        val normView = view?.trim()?.lowercase()
        val rawSign = sign?.trim()?.lowercase()
        val rawPartner = partner?.trim()?.lowercase()
        val validSign = normalizeSign(rawSign)

        return when {
            normView == "partner" && rawPartner != null && isValidSign(rawPartner) ->
                AppRoute.Partner(validSign, rawPartner)
            normView == "matches" ->
                AppRoute.Matches(validSign)
            rawSign != null && isValidSign(rawSign) ->
                AppRoute.Home(validSign)
            else -> null
        }
    }

    companion object {
        fun signDrawableRes(signId: String): Int = when (signId) {
            "aries" -> R.drawable.sign_aries
            "taurus" -> R.drawable.sign_taurus
            "gemini" -> R.drawable.sign_gemini
            "cancer" -> R.drawable.sign_cancer
            "leo" -> R.drawable.sign_leo
            "virgo" -> R.drawable.sign_virgo
            "libra" -> R.drawable.sign_libra
            "scorpio" -> R.drawable.sign_scorpio
            "sagittarius" -> R.drawable.sign_sagittarius
            "capricorn" -> R.drawable.sign_capricorn
            "aquarius" -> R.drawable.sign_aquarius
            "pisces" -> R.drawable.sign_pisces
            "ophiuchus" -> R.drawable.sign_ophiuchus
            else -> R.drawable.sign_aries
        }

        fun fromAssets(context: Context): ZodiacRepository {
            val jsonText = context.assets.open("data/zodiac_bundle.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            return fromJsonString(jsonText)
        }

        fun fromJsonString(jsonText: String): ZodiacRepository {
            val root = JSONObject(jsonText)

            val langArr = root.getJSONArray("languages")
            val languages = buildList {
                for (i in 0 until langArr.length()) {
                    val obj = langArr.getJSONObject(i)
                    add(LanguageOption(obj.getString("code"), obj.getString("nativeName")))
                }
            }

            val signOrder = jsonArrayToList(root.getJSONArray("signOrder"))

            val signsObj = root.getJSONObject("signs")
            val signs = mutableMapOf<String, SignDef>()
            for (id in signOrder) {
                val obj = signsObj.getJSONObject(id)
                val bs = obj.getJSONObject("birthStart")
                val be = obj.getJSONObject("birthEnd")
                signs[id] = SignDef(
                    id = obj.getString("id"),
                    element = obj.getString("element"),
                    quality = obj.getString("quality"),
                    rulingPlanet = obj.getString("rulingPlanet"),
                    birthStart = MonthDay(bs.getInt("month"), bs.getInt("day")),
                    birthEnd = MonthDay(be.getInt("month"), be.getInt("day")),
                    bestMatches = jsonArrayToList(obj.getJSONArray("bestMatches"))
                )
            }

            val uiObj = root.getJSONObject("ui")
            val uiMap = mutableMapOf<String, UiStrings>()
            val uiKeys = uiObj.keys()
            while (uiKeys.hasNext()) {
                val code = uiKeys.next()
                uiMap[code] = parseUiStrings(uiObj.getJSONObject(code))
            }

            val sblObj = root.getJSONObject("signsByLang")
            val signsByLang = mutableMapOf<String, Map<String, SignCopy>>()
            val langKeys = sblObj.keys()
            while (langKeys.hasNext()) {
                val code = langKeys.next()
                val perSignObj = sblObj.getJSONObject(code)
                val perSignMap = mutableMapOf<String, SignCopy>()
                val signKeys = perSignObj.keys()
                while (signKeys.hasNext()) {
                    val signId = signKeys.next()
                    perSignMap[signId] = parseSignCopy(perSignObj.getJSONObject(signId))
                }
                signsByLang[code] = perSignMap
            }

            return ZodiacRepository(
                ZodiacBundle(
                    languages = languages,
                    signOrder = signOrder,
                    signs = signs,
                    ui = uiMap,
                    signsByLang = signsByLang
                )
            )
        }

        private fun parseUiStrings(obj: JSONObject): UiStrings =
            UiStrings(
                appTitle = obj.getString("appTitle"),
                appSubtitle = obj.getString("appSubtitle"),
                exploreSign = obj.getString("exploreSign"),
                noIdeaHelp = obj.getString("noIdeaHelp"),
                helpTitle = obj.getString("helpTitle"),
                helpSubtitle = obj.getString("helpSubtitle"),
                birthdayPrompt = obj.getString("birthdayPrompt"),
                findMySignBtn = obj.getString("findMySignBtn"),
                birthdayFound = obj.getString("birthdayFound"),
                bestMatchesTitle = obj.getString("bestMatchesTitle"),
                bestMatchesLead = obj.getString("bestMatchesLead"),
                moreInfo = obj.getString("moreInfo"),
                topMatchLabel = obj.getString("topMatchLabel"),
                alsoCurious = obj.getString("alsoCurious"),
                alsoCuriousSub = obj.getString("alsoCuriousSub"),
                partnerMatchFor = obj.getString("partnerMatchFor"),
                whyGoodMatchTitle = obj.getString("whyGoodMatchTitle"),
                loveEssenceTitle = obj.getString("loveEssenceTitle"),
                balanceTipLabel = obj.getString("balanceTipLabel"),
                traitsTitle = obj.getString("traitsTitle"),
                positiveTraitsLabel = obj.getString("positiveTraitsLabel"),
                negativeTraitsLabel = obj.getString("negativeTraitsLabel"),
                partnerTopMatchesTitle = obj.getString("partnerTopMatchesTitle"),
                backToMatches = obj.getString("backToMatches"),
                explorePartnerOwn = obj.getString("explorePartnerOwn"),
                backToWheel = obj.getString("backToWheel"),
                closeButton = obj.getString("closeButton"),
                settingsTitle = obj.getString("settingsTitle"),
                languageLabel = obj.getString("languageLabel"),
                elements = jsonObjectToStringMap(obj.getJSONObject("elements")),
                qualities = jsonObjectToStringMap(obj.getJSONObject("qualities")),
                monthsShort = jsonArrayToList(obj.getJSONArray("monthsShort")),
                monthsLong = jsonArrayToList(obj.getJSONArray("monthsLong")),
                fallbackSameSign = parsePairingText(obj.getJSONObject("fallbackSameSign")),
                fallbackSameElement = parsePairingText(obj.getJSONObject("fallbackSameElement")),
                fallbackDifferent = parsePairingText(obj.getJSONObject("fallbackDifferent"))
            )

        private fun parseSignCopy(obj: JSONObject): SignCopy {
            val matchesObj = obj.optJSONObject("matches")
            val matches = mutableMapOf<String, PairingText>()
            if (matchesObj != null) {
                val keys = matchesObj.keys()
                while (keys.hasNext()) {
                    val partnerId = keys.next()
                    matches[partnerId] = parsePairingText(matchesObj.getJSONObject(partnerId))
                }
            }
            return SignCopy(
                name = obj.getString("name"),
                planet = obj.getString("planet"),
                archetype = obj.getString("archetype"),
                loveEssence = obj.getString("loveEssence"),
                positiveTraits = jsonArrayToList(obj.getJSONArray("positiveTraits")),
                negativeTraits = jsonArrayToList(obj.getJSONArray("negativeTraits")),
                matches = matches
            )
        }

        private fun parsePairingText(obj: JSONObject): PairingText =
            PairingText(
                shortWhy = obj.getString("shortWhy"),
                fullWhy = obj.getString("fullWhy"),
                balanceTip = obj.getString("balanceTip")
            )

        private fun jsonArrayToList(arr: JSONArray): List<String> =
            buildList {
                for (i in 0 until arr.length()) {
                    add(arr.getString(i))
                }
            }

        private fun jsonObjectToStringMap(obj: JSONObject): Map<String, String> =
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    put(k, obj.getString(k))
                }
            }

        private val THEME_COPY = mapOf(
            "en" to ThemeCopy("Settings", "Appearance", "System", "Light", "Dark"),
            "nl" to ThemeCopy("Instellingen", "Weergave", "Systeem", "Licht", "Donker"),
            "fr" to ThemeCopy("Paramètres", "Apparence", "Système", "Clair", "Sombre"),
            "es" to ThemeCopy("Ajustes", "Apariencia", "Sistema", "Claro", "Oscuro"),
            "de" to ThemeCopy("Einstellungen", "Erscheinungsbild", "System", "Hell", "Dunkel"),
            "it" to ThemeCopy("Impostazioni", "Aspetto", "Sistema", "Chiaro", "Scuro"),
            "pt" to ThemeCopy("Definições", "Aparência", "Sistema", "Claro", "Escuro"),
            "ru" to ThemeCopy("Настройки", "Оформление", "Система", "Светлая", "Тёмная"),
            "bg" to ThemeCopy("Настройки", "Външен вид", "Система", "Светъл", "Тъмен"),
            "pl" to ThemeCopy("Ustawienia", "Wygląd", "System", "Jasny", "Ciemny"),
            "tr" to ThemeCopy("Ayarlar", "Görünüm", "Sistem", "Açık", "Koyu"),
            "zh" to ThemeCopy("设置", "外观", "系统", "浅色", "深色"),
            "hi" to ThemeCopy("सेटिंग्स", "थीम", "सिस्टम", "लाइट", "डार्क"),
            "ar" to ThemeCopy("الإعدادات", "المظهر", "النظام", "فاتح", "داكن"),
            "ja" to ThemeCopy("設定", "外観", "システム", "ライト", "ダーク"),
            "ko" to ThemeCopy("설정", "테마", "시스템", "라이트", "다크")
        )
    }
}
