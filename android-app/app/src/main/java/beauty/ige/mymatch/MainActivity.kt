package beauty.ige.mymatch

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.ImageViewCompat
import beauty.ige.mymatch.data.AppRoute
import beauty.ige.mymatch.data.ZodiacRepository
import beauty.ige.mymatch.ui.CompatBarView
import beauty.ige.mymatch.ui.CompatRingView
import beauty.ige.mymatch.ui.Modals
import beauty.ige.mymatch.ui.ZodiacWheelView
import com.google.android.material.snackbar.Snackbar
import java.util.Calendar
import java.util.Locale
import kotlin.math.min

class MainActivity : AppCompatActivity() {

    private lateinit var repo: ZodiacRepository
    private var repoLoaded = false

    private var currentLang = "en"
    private var currentTheme = MyMatchApp.THEME_SYSTEM
    private var wheelSign = "aries"
    private var currentRoute: AppRoute = AppRoute.Home("aries")
    private val backStack = ArrayDeque<AppRoute>()
    private var lastStripScrollX: Int = -1

    private lateinit var rootLayout: LinearLayout
    private lateinit var topBar: LinearLayout
    private lateinit var scrollView: ScrollView
    private lateinit var contentShell: FrameLayout
    private lateinit var footerContainer: LinearLayout
    private var footerBottomInset: Int = 0

    private var activeWheelView: ZodiacWheelView? = null
    private var activeWheelNameTv: TextView? = null
    private var activeWheelMetaTv: TextView? = null
    private var activeWheelCtaTv: TextView? = null

    private val density: Float get() = resources.displayMetrics.density
    private fun dp(v: Int): Int = (v * density).toInt()
    private fun dpF(v: Float): Int = (v * density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        syncSystemBarsAppearance()

        val prefs = getSharedPreferences(MyMatchApp.PREFS_NAME, Context.MODE_PRIVATE)
        currentTheme = prefs.getString(MyMatchApp.KEY_THEME, MyMatchApp.THEME_SYSTEM)
            ?: MyMatchApp.THEME_SYSTEM

        try {
            repo = ZodiacRepository.fromAssets(this)
            repoLoaded = true
        } catch (_: Exception) {
            repoLoaded = false
            buildFatalErrorUi()
            return
        }

        val savedLang = prefs.getString(MyMatchApp.KEY_LANG, null)
        currentLang = when {
            savedLang != null && repo.isValidLanguage(savedLang) -> savedLang
            else -> {
                val sys = Locale.getDefault().language.lowercase()
                if (repo.isValidLanguage(sys)) sys else "en"
            }
        }

        if (savedInstanceState != null) {
            restoreState(savedInstanceState)
        } else {
            val deepLinkRoute = repo.parseDeepLink(intent?.data)
            if (deepLinkRoute != null) {
                currentRoute = deepLinkRoute
                wheelSign = when (deepLinkRoute) {
                    is AppRoute.Home -> deepLinkRoute.sign
                    is AppRoute.Matches -> deepLinkRoute.sign
                    is AppRoute.Partner -> deepLinkRoute.sign
                }
            }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (backStack.isNotEmpty()) {
                    currentRoute = backStack.removeLast()
                    lastStripScrollX = -1
                    renderCurrentView(scrollToTop = true)
                } else if (currentRoute !is AppRoute.Home) {
                    currentRoute = AppRoute.Home(wheelSign)
                    lastStripScrollX = -1
                    renderCurrentView(scrollToTop = true)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        buildScaffold()
        renderCurrentView(scrollToTop = true)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!repoLoaded) return
        val deepLinkRoute = repo.parseDeepLink(intent.data) ?: return
        navigateTo(deepLinkRoute, pushHistory = true)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        syncSystemBarsAppearance()
        if (repoLoaded) {
            renderTopBar()
            renderCurrentView(scrollToTop = false)
            renderFooter()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("wheelSign", wheelSign)
        outState.putInt("stripScrollX", lastStripScrollX)
        outState.putString("routeType", routeType(currentRoute))
        outState.putString("routeSign", routeSign(currentRoute))
        outState.putString("routePartner", (currentRoute as? AppRoute.Partner)?.partner.orEmpty())

        outState.putInt("stackSize", backStack.size)
        backStack.forEachIndexed { idx, r ->
            outState.putString("stack_type_$idx", routeType(r))
            outState.putString("stack_sign_$idx", routeSign(r))
            outState.putString("stack_partner_$idx", (r as? AppRoute.Partner)?.partner.orEmpty())
        }
    }

    private fun restoreState(saved: Bundle) {
        wheelSign = repo.normalizeSign(saved.getString("wheelSign"))
        lastStripScrollX = saved.getInt("stripScrollX", -1)
        currentRoute = rebuildRoute(
            saved.getString("routeType") ?: "home",
            saved.getString("routeSign"),
            saved.getString("routePartner")
        )
        backStack.clear()
        val count = saved.getInt("stackSize", 0)
        for (i in 0 until count) {
            backStack.addLast(
                rebuildRoute(
                    saved.getString("stack_type_$i") ?: "home",
                    saved.getString("stack_sign_$i"),
                    saved.getString("stack_partner_$i")
                )
            )
        }
    }

    private fun routeType(r: AppRoute): String = when (r) {
        is AppRoute.Home -> "home"
        is AppRoute.Matches -> "matches"
        is AppRoute.Partner -> "partner"
    }

    private fun routeSign(r: AppRoute): String = when (r) {
        is AppRoute.Home -> r.sign
        is AppRoute.Matches -> r.sign
        is AppRoute.Partner -> r.sign
    }

    private fun rebuildRoute(type: String, sign: String?, partner: String?): AppRoute {
        val normSign = repo.normalizeSign(sign)
        return when (type) {
            "matches" -> AppRoute.Matches(normSign)
            "partner" -> {
                val p = if (!partner.isNullOrBlank() && repo.isValidSign(partner)) {
                    partner
                } else {
                    repo.getSignDef(normSign).bestMatches.first()
                }
                AppRoute.Partner(normSign, p)
            }
            else -> AppRoute.Home(normSign)
        }
    }

    private fun syncSystemBarsAppearance() {
        val nightMask = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val isDark = nightMask == Configuration.UI_MODE_NIGHT_YES
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = !isDark
        controller.isAppearanceLightNavigationBars = !isDark
    }

    private fun buildFatalErrorUi() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(ContextCompat.getColor(context, R.color.bg_canvas))
            setPadding(dp(32), dp(32), dp(32), dp(32))
        }
        val emblem = ImageView(this).apply {
            setImageResource(R.drawable.ic_ophiuchus_emblem)
            layoutParams = LinearLayout.LayoutParams(dp(72), dp(72)).apply { bottomMargin = dp(16) }
        }
        val tv = TextView(this).apply {
            text = getString(R.string.error_data_load)
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            gravity = Gravity.CENTER
        }
        layout.addView(emblem)
        layout.addView(tv)
        setContentView(layout)
    }

    private fun buildScaffold() {
        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ContextCompat.getColor(context, R.color.bg_canvas))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(ContextCompat.getColor(context, R.color.bg_glass))
            elevation = dpF(2f).toFloat()
        }

        val divider = View(this).apply {
            setBackgroundColor(ContextCompat.getColor(context, R.color.border_color))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1).coerceAtLeast(1))
        }

        scrollView = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }

        val scrollInner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        contentShell = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        footerContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        scrollInner.addView(contentShell)
        scrollInner.addView(footerContainer)
        scrollView.addView(scrollInner)

        rootLayout.addView(topBar)
        rootLayout.addView(divider)
        rootLayout.addView(scrollView)

        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { _, insets ->
            val sysBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            topBar.setPadding(
                sysBars.left + dp(16),
                sysBars.top + dp(10),
                sysBars.right + dp(16),
                dp(10)
            )
            scrollInner.setPadding(
                sysBars.left,
                0,
                sysBars.right,
                0
            )
            if (footerBottomInset != sysBars.bottom) {
                footerBottomInset = sysBars.bottom
                if (repoLoaded) renderFooter()
            }
            insets
        }

        setContentView(rootLayout)
        applyRtlDirection()
        renderTopBar()
        renderFooter()
    }

    private fun applyRtlDirection() {
        val dir = if (currentLang == "ar") View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        rootLayout.layoutDirection = dir
        topBar.layoutDirection = dir
        scrollView.layoutDirection = dir
    }

    private fun renderTopBar() {
        topBar.removeAllViews()
        val ui = repo.getUI(currentLang)
        val tCopy = repo.getThemeCopy(currentLang)

        val brandRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            isClickable = true
            isFocusable = true
            contentDescription = getString(R.string.cd_brand_home)
            setPadding(dp(4), dp(4), dp(8), dp(4))
            setOnClickListener { navigateTo(AppRoute.Home(wheelSign), pushHistory = currentRoute !is AppRoute.Home) }
        }
        val emblemRes = when (val r = currentRoute) {
            is AppRoute.Home -> R.drawable.ic_ophiuchus_emblem
            is AppRoute.Matches -> ZodiacRepository.signDrawableRes(r.sign)
            is AppRoute.Partner -> ZodiacRepository.signDrawableRes(r.sign)
        }
        val emblem = ImageView(this).apply {
            setImageResource(emblemRes)
            layoutParams = LinearLayout.LayoutParams(dp(34), dp(34)).apply { marginEnd = dp(10) }
            contentDescription = null
        }
        val brandName = TextView(this).apply {
            text = ui.appTitle
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f)
            setTypeface(null, Typeface.BOLD)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        brandRow.addView(emblem)
        brandRow.addView(brandName)

        val spacer = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, 0, 1f)
        }

        val shareBtn = createHeaderCircleButton(R.drawable.ic_share, getString(R.string.share_match)) {
            shareCurrentRoute()
        }
        val helpBtn = createHeaderCircleButton(R.drawable.ic_help, ui.helpTitle) {
            Modals.showHelpDialog(this, repo, currentLang) { pickedSign ->
                wheelSign = pickedSign
                navigateTo(AppRoute.Matches(pickedSign), pushHistory = true)
            }
        }
        val settingsBtn = createHeaderCircleButton(R.drawable.ic_settings, tCopy.title) {
            Modals.showSettingsDialog(
                context = this,
                repo = repo,
                currentLang = currentLang,
                currentTheme = currentTheme,
                onThemeSelected = { nextTheme ->
                    if (nextTheme != currentTheme) {
                        currentTheme = nextTheme
                        getSharedPreferences(MyMatchApp.PREFS_NAME, Context.MODE_PRIVATE)
                            .edit().putString(MyMatchApp.KEY_THEME, nextTheme).apply()
                        MyMatchApp.applyNightMode(nextTheme)
                    }
                },
                onLangSelected = { nextLang ->
                    if (nextLang != currentLang && repo.isValidLanguage(nextLang)) {
                        currentLang = nextLang
                        getSharedPreferences(MyMatchApp.PREFS_NAME, Context.MODE_PRIVATE)
                            .edit().putString(MyMatchApp.KEY_LANG, nextLang).apply()
                        applyRtlDirection()
                        renderTopBar()
                        renderCurrentView(scrollToTop = false)
                        renderFooter()
                    }
                }
            )
        }

        topBar.addView(brandRow)
        topBar.addView(spacer)
        if (currentRoute !is AppRoute.Home) {
            topBar.addView(shareBtn)
        }
        topBar.addView(helpBtn)
        topBar.addView(settingsBtn)
    }

    private fun createHeaderCircleButton(iconRes: Int, cd: String, onClick: () -> Unit): ImageButton {
        return ImageButton(this).apply {
            setImageResource(iconRes)
            imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_main))
            background = ContextCompat.getDrawable(context, R.drawable.bg_circle_btn)
            contentDescription = cd
            setPadding(dp(10), dp(10), dp(10), dp(10))
            layoutParams = LinearLayout.LayoutParams(dp(42), dp(42)).apply { marginStart = dp(8) }
            setOnClickListener { onClick() }
        }
    }

    private fun navigateTo(next: AppRoute, pushHistory: Boolean = true, preserveStripScroll: Boolean = false) {
        if (!preserveStripScroll) {
            lastStripScrollX = -1
        }
        if (pushHistory && currentRoute != next) {
            backStack.addLast(currentRoute)
            if (backStack.size > 24) {
                backStack.removeFirst()
            }
        }
        when (next) {
            is AppRoute.Home -> wheelSign = next.sign
            is AppRoute.Matches -> wheelSign = next.sign
            is AppRoute.Partner -> wheelSign = next.sign
        }
        currentRoute = next
        renderCurrentView(scrollToTop = !preserveStripScroll)
    }

    private fun renderCurrentView(scrollToTop: Boolean) {
        renderTopBar()
        contentShell.removeAllViews()
        activeWheelView = null
        activeWheelNameTv = null
        activeWheelMetaTv = null
        activeWheelCtaTv = null

        val maxContainerWidthPx = dp(980)
        val screenWidthPx = resources.displayMetrics.widthPixels
        val containerWidth = min(screenWidthPx, maxContainerWidthPx)

        val host = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(containerWidth, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL)
            setPadding(dp(16), dp(16), dp(16), dp(8))
        }

        val view = when (val r = currentRoute) {
            is AppRoute.Home -> buildHomeView(r.sign)
            is AppRoute.Matches -> buildMatchesView(r.sign)
            is AppRoute.Partner -> buildPartnerView(r.sign, r.partner)
        }
        host.addView(view)
        contentShell.addView(host)

        if (scrollToTop) {
            scrollView.post { scrollView.scrollTo(0, 0) }
        }
    }

    // -------------------------------------------------------------------------
    // PAGE 1: HOME WHEEL VIEW
    // -------------------------------------------------------------------------
    private fun buildHomeView(initialSign: String): View {
        val ui = repo.getUI(currentLang)
        val widthDp = resources.configuration.screenWidthDp
        val isWide = widthDp >= 680

        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        if (!isWide) {
            wrapper.addView(buildHomeHeader(ui.appTitle, ui.appSubtitle, centered = true))
        }

        val wheelCard = LinearLayout(this).apply {
            orientation = if (isWide) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = ContextCompat.getDrawable(context, R.drawable.bg_card)
            setPadding(dp(20), dp(22), dp(20), dp(22))
            layoutParams = LinearLayout.LayoutParams(
                if (isWide) ViewGroup.LayoutParams.MATCH_PARENT else min(dp(440), ViewGroup.LayoutParams.MATCH_PARENT),
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = if (isWide) dp(8) else dp(12)
                bottomMargin = dp(14)
            }
        }

        // Wheel stage column
        val stageCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = if (isWide) {
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(20) }
            } else {
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            }
        }

        val upBtn = ImageButton(this).apply {
            setImageResource(R.drawable.ic_chevron_up)
            imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_muted))
            background = ContextCompat.getDrawable(context, R.drawable.bg_circle_btn)
            contentDescription = getString(R.string.previous_sign)
            setPadding(dp(9), dp(9), dp(9), dp(9))
            layoutParams = LinearLayout.LayoutParams(dp(42), dp(42))
        }

        val signNamesMap = repo.signOrder.associateWith { repo.getSignCopy(currentLang, it).name }
        val wheelView = ZodiacWheelView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(168), dp(136)).apply {
                topMargin = dp(4)
                bottomMargin = dp(4)
            }
            setSigns(repo.signOrder, signNamesMap, initialSign)
        }
        activeWheelView = wheelView

        val downBtn = ImageButton(this).apply {
            setImageResource(R.drawable.ic_chevron_down)
            imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_muted))
            background = ContextCompat.getDrawable(context, R.drawable.bg_circle_btn)
            contentDescription = getString(R.string.next_sign)
            setPadding(dp(9), dp(9), dp(9), dp(9))
            layoutParams = LinearLayout.LayoutParams(dp(42), dp(42))
        }

        upBtn.setOnClickListener { wheelView.stepBy(1) }
        downBtn.setOnClickListener { wheelView.stepBy(-1) }

        stageCol.addView(upBtn)
        stageCol.addView(wheelView)
        stageCol.addView(downBtn)

        // Readout column
        val readoutCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = if (isWide) Gravity.START else Gravity.CENTER_HORIZONTAL
            layoutParams = if (isWide) {
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.15f)
            } else {
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    topMargin = dp(12)
                }
            }
        }

        if (isWide) {
            readoutCol.addView(buildHomeHeader(ui.appTitle, ui.appSubtitle, centered = false).apply {
                setPadding(0, 0, 0, dp(16))
            })
        }

        val nameTv = TextView(this).apply {
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f)
            setTypeface(null, Typeface.BOLD)
            gravity = if (isWide) Gravity.START else Gravity.CENTER
        }
        val metaTv = TextView(this).apply {
            setTextColor(ContextCompat.getColor(context, R.color.text_muted))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            fontFeatureSettings = "tnum"
            gravity = if (isWide) Gravity.START else Gravity.CENTER
            setPadding(0, dp(4), 0, dp(16))
        }

        val ctaBtn = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = ContextCompat.getDrawable(context, R.drawable.bg_gradient_pill)
            elevation = dpF(4f).toFloat()
            isClickable = true
            isFocusable = true
            setPadding(dp(22), dp(14), dp(22), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener {
                navigateTo(AppRoute.Matches(wheelSign), pushHistory = true)
            }
        }
        val ctaLabel = TextView(this).apply {
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                marginEnd = dp(8)
            }
        }
        val ctaArrow = ImageView(this).apply {
            setImageResource(R.drawable.ic_arrow_right)
            imageTintList = ColorStateList.valueOf(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(dp(18), dp(18))
        }
        ctaBtn.addView(ctaLabel)
        ctaBtn.addView(ctaArrow)

        activeWheelNameTv = nameTv
        activeWheelMetaTv = metaTv
        activeWheelCtaTv = ctaLabel

        readoutCol.addView(nameTv)
        readoutCol.addView(metaTv)
        readoutCol.addView(ctaBtn)

        if (isWide) {
            readoutCol.addView(buildBirthdayHelpButton(ui.noIdeaHelp).apply {
                (layoutParams as LinearLayout.LayoutParams).topMargin = dp(14)
            })
        }

        wheelView.onSelectSign = { selected ->
            wheelSign = selected
            currentRoute = AppRoute.Home(selected)
            updateHomeReadout(selected)
        }
        wheelView.onOpenSign = { selected ->
            wheelSign = selected
            navigateTo(AppRoute.Matches(selected), pushHistory = true)
        }
        updateHomeReadout(initialSign)

        wheelCard.addView(stageCol)
        wheelCard.addView(readoutCol)
        wrapper.addView(wheelCard)

        if (!isWide) {
            wrapper.addView(buildBirthdayHelpButton(ui.noIdeaHelp))
        }

        return wrapper
    }

    private fun buildHomeHeader(title: String, subtitle: String, centered: Boolean): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = if (centered) Gravity.CENTER_HORIZONTAL else Gravity.START
            val titleTv = TextView(context).apply {
                text = title
                setTextColor(ContextCompat.getColor(context, R.color.text_main))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f)
                setTypeface(null, Typeface.BOLD)
                gravity = if (centered) Gravity.CENTER else Gravity.START
            }
            val subTv = TextView(context).apply {
                text = subtitle
                setTextColor(ContextCompat.getColor(context, R.color.text_muted))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                gravity = if (centered) Gravity.CENTER else Gravity.START
                setPadding(0, dp(4), 0, 0)
            }
            addView(titleTv)
            addView(subTv)
        }
    }

    private fun buildBirthdayHelpButton(labelText: String): View {
        val ui = repo.getUI(currentLang)
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = ContextCompat.getDrawable(context, R.drawable.bg_pill_outline)
            isClickable = true
            isFocusable = true
            setPadding(dp(16), dp(11), dp(16), dp(11))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) }

            addView(ImageView(context).apply {
                setImageResource(R.drawable.ic_calendar)
                imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.accent))
                layoutParams = LinearLayout.LayoutParams(dp(18), dp(18)).apply { marginEnd = dp(8) }
            })
            addView(TextView(context).apply {
                text = labelText
                setTextColor(ContextCompat.getColor(context, R.color.text_main))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
                setTypeface(null, Typeface.BOLD)
            })
            setOnClickListener {
                Modals.showHelpDialog(this@MainActivity, repo, currentLang) { pickedSign ->
                    wheelSign = pickedSign
                    navigateTo(AppRoute.Matches(pickedSign), pushHistory = true)
                }
            }
            contentDescription = ui.noIdeaHelp
        }
    }

    private fun updateHomeReadout(signId: String) {
        val ui = repo.getUI(currentLang)
        val def = repo.getSignDef(signId)
        val copy = repo.getSignCopy(currentLang, signId)
        val range = repo.formatDateRange(currentLang, def.birthStart, def.birthEnd, true)
        val elementLabel = ui.elements[def.element] ?: def.element

        activeWheelNameTv?.text = copy.name
        activeWheelMetaTv?.text = "$range  ·  $elementLabel  ·  ${copy.planet}"
        activeWheelCtaTv?.text = ui.exploreSign.replace("{sign}", copy.name)
    }

    // -------------------------------------------------------------------------
    // PAGE 2: MATCHES DISCOVERY VIEW
    // -------------------------------------------------------------------------
    private fun buildMatchesView(signId: String): View {
        val ui = repo.getUI(currentLang)
        val def = repo.getSignDef(signId)
        val copy = repo.getSignCopy(currentLang, signId)
        val birthRange = repo.formatDateRange(currentLang, def.birthStart, def.birthEnd, false)
        val widthDp = resources.configuration.screenWidthDp
        val isWideHero = widthDp >= 580

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        // 1. Horizontal 12-sign switcher strip
        page.addView(buildSignStrip(signId))

        // 2. Profile Hero Card
        val heroCard = LinearLayout(this).apply {
            orientation = if (isWideHero) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            gravity = if (isWideHero) Gravity.CENTER_VERTICAL else Gravity.CENTER_HORIZONTAL
            background = ContextCompat.getDrawable(context, R.drawable.bg_card)
            setPadding(dp(20), dp(20), dp(20), dp(20))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(20) }
        }

        val iconWrap = FrameLayout(this).apply {
            background = ContextCompat.getDrawable(context, R.drawable.bg_icon_halo)
            setPadding(dp(8), dp(8), dp(8), dp(8))
            layoutParams = LinearLayout.LayoutParams(dp(92), dp(92)).apply {
                if (isWideHero) marginEnd = dp(20) else bottomMargin = dp(12)
            }
            addView(ImageView(context).apply {
                setImageResource(ZodiacRepository.signDrawableRes(signId))
                contentDescription = copy.name
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            })
        }

        val heroBody = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = if (isWideHero) Gravity.START else Gravity.CENTER_HORIZONTAL
            layoutParams = if (isWideHero) {
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            } else {
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            }
        }
        val titleTv = TextView(this).apply {
            text = copy.name
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f)
            setTypeface(null, Typeface.BOLD)
            gravity = if (isWideHero) Gravity.START else Gravity.CENTER
        }
        val archetypePill = TextView(this).apply {
            text = copy.archetype
            setTextColor(ContextCompat.getColor(context, R.color.accent))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            setTypeface(null, Typeface.BOLD)
            background = ContextCompat.getDrawable(context, R.drawable.bg_pill_soft_accent)
            setPadding(dp(12), dp(5), dp(12), dp(5))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(6)
                bottomMargin = dp(8)
            }
        }
        val metaTv = TextView(this).apply {
            val el = ui.elements[def.element] ?: def.element
            val qual = ui.qualities[def.quality] ?: def.quality
            text = "$birthRange  ·  $el  ·  ${copy.planet}  ·  $qual"
            setTextColor(ContextCompat.getColor(context, R.color.text_muted))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            fontFeatureSettings = "tnum"
            gravity = if (isWideHero) Gravity.START else Gravity.CENTER
            setPadding(0, 0, 0, dp(10))
        }
        val essenceTv = TextView(this).apply {
            text = copy.loveEssence
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f)
            setLineSpacing(dpF(4f).toFloat(), 1f)
            gravity = if (isWideHero) Gravity.START else Gravity.CENTER
        }
        heroBody.addView(titleTv)
        heroBody.addView(archetypePill)
        heroBody.addView(metaTv)
        heroBody.addView(essenceTv)
        heroCard.addView(iconWrap)
        heroCard.addView(heroBody)
        page.addView(heroCard)

        // 3. Best 3 Matches Heading + Responsive Grid
        page.addView(TextView(this).apply {
            text = ui.bestMatchesTitle
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 21f)
            setTypeface(null, Typeface.BOLD)
            setPadding(dp(4), 0, dp(4), dp(4))
        })
        page.addView(TextView(this).apply {
            text = ui.bestMatchesLead
            setTextColor(ContextCompat.getColor(context, R.color.text_muted))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(dp(4), 0, dp(4), dp(14))
        })

        val matchCols = when {
            widthDp >= 880 -> 3
            widthDp >= 560 -> 2
            else -> 1
        }
        val matchesGrid = GridLayout(this).apply {
            columnCount = matchCols
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(20) }
        }

        def.bestMatches.forEachIndexed { idx, partnerId ->
            matchesGrid.addView(
                buildMatchCard(signId, partnerId, idx, matchCols)
            )
        }
        page.addView(matchesGrid)

        // 4. Curious about another sign? 12-sign explorer card
        val curiousCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(context, R.drawable.bg_card)
            setPadding(dp(18), dp(18), dp(18), dp(18))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(18) }
        }
        curiousCard.addView(TextView(this).apply {
            text = ui.alsoCurious
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            setTypeface(null, Typeface.BOLD)
        })
        curiousCard.addView(TextView(this).apply {
            text = ui.alsoCuriousSub
            setTextColor(ContextCompat.getColor(context, R.color.text_muted))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            setPadding(0, dp(3), 0, dp(14))
        })

        val curiousCols = when {
            widthDp >= 780 -> 6
            widthDp >= 500 -> 4
            else -> 3
        }
        val otherGrid = GridLayout(this).apply { columnCount = curiousCols }
        for (otherId in repo.signOrder) {
            val oCopy = repo.getSignCopy(currentLang, otherId)
            val isTop = def.bestMatches.contains(otherId)
            val cell = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isClickable = true
                isFocusable = true
                background = ContextCompat.getDrawable(
                    context,
                    if (isTop) R.drawable.bg_tab_active else R.drawable.bg_tab_inactive
                )
                setPadding(dp(6), dp(10), dp(6), dp(10))
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                }
                setOnClickListener {
                    navigateTo(AppRoute.Partner(signId, otherId), pushHistory = true)
                }
            }
            cell.addView(ImageView(this).apply {
                setImageResource(ZodiacRepository.signDrawableRes(otherId))
                layoutParams = LinearLayout.LayoutParams(dp(38), dp(38)).apply { bottomMargin = dp(6) }
                contentDescription = null
            })
            cell.addView(TextView(this).apply {
                text = oCopy.name
                setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (isTop) R.color.accent else R.color.text_main
                    )
                )
                setTypeface(null, if (isTop) Typeface.BOLD else Typeface.NORMAL)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            })
            otherGrid.addView(cell)
        }
        curiousCard.addView(otherGrid)
        page.addView(curiousCard)

        // 5. Return to wheel button
        page.addView(buildWheelReturnButton(ui.backToWheel))
        return page
    }

    private fun buildSignStrip(currentSign: String): View {
        val ui = repo.getUI(currentLang)
        val idx = repo.signOrder.indexOf(currentSign).coerceAtLeast(0)
        val prevSign = repo.signOrder[(idx - 1 + repo.signOrder.size) % repo.signOrder.size]
        val nextSign = repo.signOrder[(idx + 1) % repo.signOrder.size]

        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(16) }
        }

        val hScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(6)
                marginEnd = dp(6)
            }
        }
        val stripRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        var activeTabView: View? = null
        for (id in repo.signOrder) {
            val copy = repo.getSignCopy(currentLang, id)
            val active = id == currentSign
            val tab = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                isClickable = true
                isFocusable = true
                background = ContextCompat.getDrawable(
                    context,
                    if (active) R.drawable.bg_tab_active else R.drawable.bg_tab_inactive
                )
                setPadding(dp(10), dp(7), dp(12), dp(7))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { marginEnd = dp(6) }
                setOnClickListener {
                    lastStripScrollX = hScroll.scrollX
                    navigateTo(AppRoute.Matches(id), pushHistory = true, preserveStripScroll = true)
                }
            }
            tab.addView(ImageView(this).apply {
                setImageResource(ZodiacRepository.signDrawableRes(id))
                layoutParams = LinearLayout.LayoutParams(dp(22), dp(22)).apply { marginEnd = dp(6) }
                contentDescription = null
            })
            tab.addView(TextView(this).apply {
                text = copy.name
                setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (active) R.color.accent else R.color.text_main
                    )
                )
                setTypeface(null, if (active) Typeface.BOLD else Typeface.NORMAL)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                maxLines = 1
            })
            if (active) activeTabView = tab
            stripRow.addView(tab)
        }
        hScroll.addView(stripRow)

        val prevBtn = ImageButton(this).apply {
            setImageResource(R.drawable.ic_chevron_left)
            imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_main))
            background = ContextCompat.getDrawable(context, R.drawable.bg_circle_btn)
            contentDescription = repo.getSignCopy(currentLang, prevSign).name
            setPadding(dp(8), dp(8), dp(8), dp(8))
            layoutParams = LinearLayout.LayoutParams(dp(38), dp(38))
            setOnClickListener {
                lastStripScrollX = hScroll.scrollX
                navigateTo(AppRoute.Matches(prevSign), pushHistory = true, preserveStripScroll = true)
            }
        }
        val nextBtn = ImageButton(this).apply {
            setImageResource(R.drawable.ic_chevron_right)
            imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_main))
            background = ContextCompat.getDrawable(context, R.drawable.bg_circle_btn)
            contentDescription = repo.getSignCopy(currentLang, nextSign).name
            setPadding(dp(8), dp(8), dp(8), dp(8))
            layoutParams = LinearLayout.LayoutParams(dp(38), dp(38))
            setOnClickListener {
                lastStripScrollX = hScroll.scrollX
                navigateTo(AppRoute.Matches(nextSign), pushHistory = true, preserveStripScroll = true)
            }
        }

        bar.addView(prevBtn)
        bar.addView(hScroll)
        bar.addView(nextBtn)

        hScroll.post {
            if (lastStripScrollX >= 0) {
                hScroll.scrollTo(lastStripScrollX, 0)
            }
            activeTabView?.let { target ->
                val targetX = (target.left + target.width / 2) - hScroll.width / 2
                if (lastStripScrollX >= 0) {
                    hScroll.smoothScrollTo(targetX.coerceAtLeast(0), 0)
                } else {
                    hScroll.scrollTo(targetX.coerceAtLeast(0), 0)
                }
            }
        }
        bar.contentDescription = ui.bestMatchesTitle
        return bar
    }

    private fun buildMatchCard(mySignId: String, partnerId: String, idx: Int, cols: Int): View {
        val ui = repo.getUI(currentLang)
        val pDef = repo.getSignDef(partnerId)
        val pCopy = repo.getSignCopy(currentLang, partnerId)
        val pRange = repo.formatDateRange(currentLang, pDef.birthStart, pDef.birthEnd, true)
        val reading = repo.getPairingReading(currentLang, mySignId, partnerId)
        val percent = repo.computeMatchPercent(mySignId, partnerId)

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(context, R.drawable.bg_card)
            isClickable = true
            isFocusable = true
            layoutParams = GridLayout.LayoutParams().apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                if (cols > 1) {
                    setMargins(dp(6), dp(6), dp(6), dp(6))
                } else {
                    setMargins(0, dp(6), 0, dp(6))
                }
            }
            setOnClickListener {
                navigateTo(AppRoute.Partner(mySignId, partnerId), pushHistory = true)
            }
        }

        // Visual top band
        val visual = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = ContextCompat.getDrawable(context, R.drawable.bg_match_visual)
            setPadding(dp(16), dp(14), dp(16), dp(16))
        }
        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) }
        }
        topRow.addView(TextView(this).apply {
            text = "0${idx + 1}. ${ui.topMatchLabel}"
            setTextColor(ContextCompat.getColor(context, R.color.accent))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            setTypeface(null, Typeface.BOLD)
            fontFeatureSettings = "tnum"
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        topRow.addView(CompatRingView(this).apply {
            setPercent(percent)
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
        })

        val halo = FrameLayout(this).apply {
            background = ContextCompat.getDrawable(
                context,
                if (idx == 0) R.drawable.bg_icon_halo_accent else R.drawable.bg_icon_halo
            )
            setPadding(dp(8), dp(8), dp(8), dp(8))
            layoutParams = LinearLayout.LayoutParams(dp(78), dp(78))
            addView(ImageView(context).apply {
                setImageResource(ZodiacRepository.signDrawableRes(partnerId))
                contentDescription = pCopy.name
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            })
        }
        visual.addView(topRow)
        visual.addView(halo)

        // Card body
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(18))
        }
        val nameRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        nameRow.addView(TextView(this).apply {
            text = pCopy.name
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        nameRow.addView(TextView(this).apply {
            text = ui.elements[pDef.element] ?: pDef.element
            setTextColor(ContextCompat.getColor(context, R.color.accent))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            setTypeface(null, Typeface.BOLD)
        })

        val datesTv = TextView(this).apply {
            text = "$pRange  ·  ${pCopy.planet}"
            setTextColor(ContextCompat.getColor(context, R.color.text_subtle))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            fontFeatureSettings = "tnum"
            setPadding(0, dp(3), 0, dp(10))
        }
        val shortWhyTv = TextView(this).apply {
            text = reading.shortWhy
            setTextColor(ContextCompat.getColor(context, R.color.text_muted))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setLineSpacing(dpF(3f).toFloat(), 1f)
            setPadding(0, 0, 0, dp(14))
        }
        val bar = CompatBarView(this).apply {
            setPercent(percent)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(6)).apply {
                bottomMargin = dp(14)
            }
        }
        val isPrimary = idx == 0
        val btnContentColor = if (isPrimary) {
            Color.WHITE
        } else {
            ContextCompat.getColor(this, R.color.text_main)
        }
        val moreBtn = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            minimumHeight = dp(44)
            background = ContextCompat.getDrawable(
                context,
                if (isPrimary) R.drawable.bg_gradient_pill else R.drawable.bg_pill_subtle
            )
            if (isPrimary) {
                elevation = dpF(3f).toFloat()
            }
            isClickable = true
            isFocusable = true
            setPadding(dp(18), dp(11), dp(18), dp(11))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setOnClickListener {
                navigateTo(AppRoute.Partner(mySignId, partnerId), pushHistory = true)
            }
            addView(TextView(context).apply {
                text = ui.moreInfo
                setTextColor(btnContentColor)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                setTypeface(null, Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { marginEnd = dp(8) }
            })
            addView(ImageView(context).apply {
                setImageResource(R.drawable.ic_arrow_right)
                imageTintList = ColorStateList.valueOf(btnContentColor)
                layoutParams = LinearLayout.LayoutParams(dp(16), dp(16))
            })
        }

        body.addView(nameRow)
        body.addView(datesTv)
        body.addView(shortWhyTv)
        body.addView(bar)
        body.addView(moreBtn)

        card.addView(visual)
        card.addView(body)
        return card
    }

    // -------------------------------------------------------------------------
    // PAGE 3: PARTNER DETAIL VIEW
    // -------------------------------------------------------------------------
    private fun buildPartnerView(mySignId: String, partnerId: String): View {
        val ui = repo.getUI(currentLang)
        val myCopy = repo.getSignCopy(currentLang, mySignId)
        val pDef = repo.getSignDef(partnerId)
        val pCopy = repo.getSignCopy(currentLang, partnerId)
        val reading = repo.getPairingReading(currentLang, mySignId, partnerId)
        val birthRange = repo.formatDateRange(currentLang, pDef.birthStart, pDef.birthEnd, false)
        val pairPercent = repo.computeMatchPercent(mySignId, partnerId)
        val isWide = resources.configuration.screenWidthDp >= 720

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        // 1. Pair Orbital Hero Card
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = ContextCompat.getDrawable(context, R.drawable.bg_card)
            setPadding(dp(20), dp(22), dp(20), dp(22))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(18) }
        }

        val orbitalRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(14) }
        }
        val selfOrbit = FrameLayout(this).apply {
            background = ContextCompat.getDrawable(context, R.drawable.bg_icon_halo)
            setPadding(dp(6), dp(6), dp(6), dp(6))
            isClickable = true
            isFocusable = true
            contentDescription = ui.backToMatches.replace("{sign}", myCopy.name)
            layoutParams = LinearLayout.LayoutParams(dp(58), dp(58))
            setOnClickListener { navigateTo(AppRoute.Matches(mySignId), pushHistory = true) }
            addView(ImageView(context).apply {
                setImageResource(ZodiacRepository.signDrawableRes(mySignId))
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            })
        }
        val lineLeft = View(this).apply {
            setBackgroundColor(ContextCompat.getColor(context, R.color.accent_border))
            layoutParams = LinearLayout.LayoutParams(dp(26), dp(2))
        }
        val scorePill = TextView(this).apply {
            text = "$pairPercent%"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            setTypeface(null, Typeface.BOLD)
            fontFeatureSettings = "tnum"
            background = ContextCompat.getDrawable(context, R.drawable.bg_gradient_pill)
            setPadding(dp(14), dp(7), dp(14), dp(7))
        }
        val lineRight = View(this).apply {
            setBackgroundColor(ContextCompat.getColor(context, R.color.accent_border))
            layoutParams = LinearLayout.LayoutParams(dp(26), dp(2))
        }
        val partnerOrbit = FrameLayout(this).apply {
            background = ContextCompat.getDrawable(context, R.drawable.bg_icon_halo_accent)
            setPadding(dp(7), dp(7), dp(7), dp(7))
            layoutParams = LinearLayout.LayoutParams(dp(72), dp(72))
            addView(ImageView(context).apply {
                setImageResource(ZodiacRepository.signDrawableRes(partnerId))
                contentDescription = pCopy.name
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            })
        }
        orbitalRow.addView(selfOrbit)
        orbitalRow.addView(lineLeft)
        orbitalRow.addView(scorePill)
        orbitalRow.addView(lineRight)
        orbitalRow.addView(partnerOrbit)

        hero.addView(orbitalRow)
        hero.addView(TextView(this).apply {
            text = pCopy.name
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        })
        hero.addView(TextView(this).apply {
            text = ui.partnerMatchFor.replace("{sign}", myCopy.name)
            setTextColor(ContextCompat.getColor(context, R.color.accent))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            setTypeface(null, Typeface.BOLD)
            background = ContextCompat.getDrawable(context, R.drawable.bg_pill_soft_accent)
            setPadding(dp(12), dp(5), dp(12), dp(5))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(6)
                bottomMargin = dp(8)
            }
        })
        hero.addView(TextView(this).apply {
            val el = ui.elements[pDef.element] ?: pDef.element
            val qual = ui.qualities[pDef.quality] ?: pDef.quality
            text = "$birthRange  ·  $el  ·  ${pCopy.planet}  ·  $qual"
            setTextColor(ContextCompat.getColor(context, R.color.text_muted))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            fontFeatureSettings = "tnum"
            gravity = Gravity.CENTER
        })
        page.addView(hero)

        // 2. Detail 2-column grid (or single vertical stack on compact phones)
        val gridContainer = LinearLayout(this).apply {
            orientation = if (isWide) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        val mainCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = if (isWide) {
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.08f).apply { marginEnd = dp(16) }
            } else {
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            }
        }
        val sideCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = if (isWide) {
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            } else {
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            }
        }

        // Why Great Match + Harmony Note card
        val whyCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(context, R.drawable.bg_card)
            setPadding(dp(20), dp(18), dp(20), dp(20))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(16) }
        }
        whyCard.addView(TextView(this).apply {
            text = ui.whyGoodMatchTitle
                .replace("{mySign}", myCopy.name)
                .replace("{partnerSign}", pCopy.name)
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, dp(10))
        })
        whyCard.addView(TextView(this).apply {
            text = reading.fullWhy
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            setLineSpacing(dpF(4f).toFloat(), 1f)
            setPadding(0, 0, 0, dp(14))
        })
        val noteBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(context, R.drawable.bg_subtle_card)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            addView(TextView(context).apply {
                text = ui.balanceTipLabel
                setTextColor(ContextCompat.getColor(context, R.color.accent))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                setTypeface(null, Typeface.BOLD)
                setPadding(0, 0, 0, dp(4))
            })
            addView(TextView(context).apply {
                text = reading.balanceTip
                setTextColor(ContextCompat.getColor(context, R.color.text_muted))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                setLineSpacing(dpF(3f).toFloat(), 1f)
            })
        }
        whyCard.addView(noteBox)
        mainCol.addView(whyCard)

        // How Partner Loves card
        val loveCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(context, R.drawable.bg_card)
            setPadding(dp(20), dp(18), dp(20), dp(20))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(16) }
        }
        loveCard.addView(TextView(this).apply {
            text = ui.loveEssenceTitle.replace("{partnerSign}", pCopy.name)
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, dp(6))
        })
        loveCard.addView(TextView(this).apply {
            text = pCopy.archetype
            setTextColor(ContextCompat.getColor(context, R.color.accent))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, dp(8))
        })
        loveCard.addView(TextView(this).apply {
            text = pCopy.loveEssence
            setTextColor(ContextCompat.getColor(context, R.color.text_muted))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f)
            setLineSpacing(dpF(4f).toFloat(), 1f)
        })
        mainCol.addView(loveCard)

        // Two Sides / Traits card
        val traitsCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(context, R.drawable.bg_card)
            setPadding(dp(20), dp(18), dp(20), dp(20))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(16) }
        }
        traitsCard.addView(TextView(this).apply {
            text = ui.traitsTitle.replace("{partnerSign}", pCopy.name)
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, dp(12))
        })
        traitsCard.addView(buildTraitGroup(ui.positiveTraitsLabel, pCopy.positiveTraits, isPositive = true))
        traitsCard.addView(buildTraitGroup(ui.negativeTraitsLabel, pCopy.negativeTraits, isPositive = false).apply {
            setPadding(0, dp(12), 0, 0)
        })
        sideCol.addView(traitsCard)

        // Partner's 3 Best Matches card
        val top3Card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(context, R.drawable.bg_card)
            setPadding(dp(18), dp(18), dp(18), dp(18))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(16) }
        }
        top3Card.addView(TextView(this).apply {
            text = ui.partnerTopMatchesTitle.replace("{partnerSign}", pCopy.name)
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, dp(12))
        })
        val top3Row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        pDef.bestMatches.forEachIndexed { index, thirdId ->
            val tCopy = repo.getSignCopy(currentLang, thirdId)
            val tPct = repo.computeMatchPercent(partnerId, thirdId)
            val btn = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isClickable = true
                isFocusable = true
                background = ContextCompat.getDrawable(context, R.drawable.bg_tab_inactive)
                setPadding(dp(8), dp(12), dp(8), dp(12))
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                    if (index < pDef.bestMatches.lastIndex) {
                        marginEnd = dp(8)
                    }
                }
                setOnClickListener {
                    navigateTo(AppRoute.Partner(partnerId, thirdId), pushHistory = true)
                }
            }
            val haloWrap = FrameLayout(this).apply {
                background = ContextCompat.getDrawable(context, R.drawable.bg_icon_halo)
                setPadding(dp(6), dp(6), dp(6), dp(6))
                layoutParams = LinearLayout.LayoutParams(dp(44), dp(44)).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                    bottomMargin = dp(6)
                }
                addView(ImageView(context).apply {
                    setImageResource(ZodiacRepository.signDrawableRes(thirdId))
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.CENTER
                    )
                    contentDescription = null
                })
            }
            btn.addView(haloWrap)
            btn.addView(TextView(this).apply {
                text = tCopy.name
                setTextColor(ContextCompat.getColor(context, R.color.text_main))
                setTypeface(null, Typeface.BOLD)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                gravity = Gravity.CENTER
                textAlignment = View.TEXT_ALIGNMENT_CENTER
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            })
            btn.addView(TextView(this).apply {
                text = "$tPct%"
                setTextColor(ContextCompat.getColor(context, R.color.accent))
                setTypeface(null, Typeface.BOLD)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
                fontFeatureSettings = "tnum"
                gravity = Gravity.CENTER
                textAlignment = View.TEXT_ALIGNMENT_CENTER
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(2) }
            })
            top3Row.addView(btn)
        }
        top3Card.addView(top3Row)
        sideCol.addView(top3Card)

        // Action Buttons Stack
        val explorePartnerBtn = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = ContextCompat.getDrawable(context, R.drawable.bg_gradient_pill)
            isClickable = true
            isFocusable = true
            setPadding(dp(18), dp(14), dp(18), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
            addView(TextView(context).apply {
                text = ui.explorePartnerOwn.replace("{partner}", pCopy.name)
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f)
                setTypeface(null, Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { marginEnd = dp(8) }
            })
            addView(ImageView(context).apply {
                setImageResource(R.drawable.ic_arrow_right)
                imageTintList = ColorStateList.valueOf(Color.WHITE)
                layoutParams = LinearLayout.LayoutParams(dp(18), dp(18))
            })
            setOnClickListener {
                navigateTo(AppRoute.Matches(partnerId), pushHistory = true)
            }
        }
        sideCol.addView(explorePartnerBtn)

        val navRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        val backMatchesBtn = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = ContextCompat.getDrawable(context, R.drawable.bg_pill_outline)
            isClickable = true
            isFocusable = true
            setPadding(dp(12), dp(12), dp(12), dp(12))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                marginEnd = dp(8)
            }
            addView(ImageView(context).apply {
                setImageResource(R.drawable.ic_arrow_back)
                imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_main))
                layoutParams = LinearLayout.LayoutParams(dp(16), dp(16)).apply { marginEnd = dp(6) }
            })
            addView(TextView(context).apply {
                text = ui.backToMatches.replace("{sign}", myCopy.name)
                setTextColor(ContextCompat.getColor(context, R.color.text_main))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                setTypeface(null, Typeface.BOLD)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            })
            setOnClickListener {
                navigateTo(AppRoute.Matches(mySignId), pushHistory = true)
            }
        }
        val wheelBtn = buildWheelReturnButton(ui.backToWheel).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        }
        navRow.addView(backMatchesBtn)
        navRow.addView(wheelBtn)
        sideCol.addView(navRow)

        gridContainer.addView(mainCol)
        gridContainer.addView(sideCol)
        page.addView(gridContainer)

        return page
    }

    private fun buildTraitGroup(heading: String, items: List<String>, isPositive: Boolean): View {
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.addView(TextView(this).apply {
            text = heading
            setTextColor(ContextCompat.getColor(context, if (isPositive) R.color.pos_text else R.color.neg_text))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, dp(8))
        })

        for (item in items) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(4), 0, dp(4))
            }
            val badge = FrameLayout(this).apply {
                background = ContextCompat.getDrawable(
                    context,
                    if (isPositive) R.drawable.bg_badge_pos else R.drawable.bg_badge_neg
                )
                layoutParams = LinearLayout.LayoutParams(dp(22), dp(22)).apply { marginEnd = dp(10) }
                addView(ImageView(context).apply {
                    setImageResource(if (isPositive) R.drawable.ic_plus else R.drawable.ic_minus)
                    imageTintList = ColorStateList.valueOf(
                        ContextCompat.getColor(context, if (isPositive) R.color.pos_text else R.color.neg_text)
                    )
                    layoutParams = FrameLayout.LayoutParams(dp(13), dp(13), Gravity.CENTER)
                })
            }
            val tv = TextView(this).apply {
                text = item
                setTextColor(ContextCompat.getColor(context, R.color.text_main))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            }
            row.addView(badge)
            row.addView(tv)
            col.addView(row)
        }
        return col
    }

    private fun buildWheelReturnButton(labelText: String): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = ContextCompat.getDrawable(context, R.drawable.bg_pill_outline)
            isClickable = true
            isFocusable = true
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { gravity = Gravity.CENTER_HORIZONTAL }

            addView(ImageView(context).apply {
                setImageResource(R.drawable.ic_wheel)
                imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_main))
                layoutParams = LinearLayout.LayoutParams(dp(16), dp(16)).apply { marginEnd = dp(8) }
            })
            addView(TextView(context).apply {
                text = labelText
                setTextColor(ContextCompat.getColor(context, R.color.text_main))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
                setTypeface(null, Typeface.BOLD)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            })
            setOnClickListener {
                navigateTo(AppRoute.Home(wheelSign), pushHistory = true)
            }
        }
    }

    // -------------------------------------------------------------------------
    // FOOTER, SHARE & EXTERNAL BROWSER INTENTS
    // -------------------------------------------------------------------------
    private fun renderFooter() {
        footerContainer.removeAllViews()
        footerContainer.setBackgroundColor(ContextCompat.getColor(this, R.color.bg_elevated))

        val nightMask = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val isDark = nightMask == Configuration.UI_MODE_NIGHT_YES
        val year = Calendar.getInstance().get(Calendar.YEAR)

        val topDivider = View(this).apply {
            setBackgroundColor(ContextCompat.getColor(context, R.color.border_color))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(1).coerceAtLeast(1)
            )
        }
        footerContainer.addView(topDivider)

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(dp(16), dp(16), dp(16), dp(16) + footerBottomInset)
        }
        row.addView(TextView(this).apply {
            text = getString(R.string.footer_copyright, year)
            setTextColor(ContextCompat.getColor(context, R.color.text_subtle))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
        })
        row.addView(TextView(this).apply {
            text = "|"
            setTextColor(ContextCompat.getColor(context, R.color.text_subtle))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = dp(12)
                marginEnd = dp(12)
            }
        })

        val linksRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        linksRow.addView(buildSocialBtn(R.drawable.ic_social_x, getString(R.string.cd_x), "https://x.com/beauty_ige", isDark, isLast = false))
        linksRow.addView(buildSocialBtn(R.drawable.ic_social_bsky, getString(R.string.cd_bluesky), "https://bsky.app/profile/ige.bsky.social", isDark, isLast = false))
        linksRow.addView(buildSocialBtn(R.drawable.ic_social_link, getString(R.string.cd_website), "https://ige.beauty", isDark, isLast = true))

        row.addView(linksRow)
        footerContainer.addView(row)
    }

    private fun buildSocialBtn(iconRes: Int, cd: String, url: String, isDark: Boolean, isLast: Boolean): View {
        val rippleTyped = TypedValue()
        val hasRipple = theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, rippleTyped, true)
        val iconColor = if (isDark) Color.WHITE else Color.BLACK

        return ImageButton(this).apply {
            setImageResource(iconRes)
            scaleType = ImageView.ScaleType.FIT_CENTER
            ImageViewCompat.setImageTintMode(this, PorterDuff.Mode.SRC_IN)
            ImageViewCompat.setImageTintList(this, ColorStateList.valueOf(iconColor))
            if (hasRipple && rippleTyped.resourceId != 0) {
                setBackgroundResource(rippleTyped.resourceId)
            } else {
                background = ColorDrawable(Color.TRANSPARENT)
            }
            contentDescription = cd
            setPadding(dp(7), dp(7), dp(7), dp(7))
            layoutParams = LinearLayout.LayoutParams(dp(32), dp(32)).apply {
                if (!isLast) marginEnd = dp(8)
            }
            setOnClickListener { openExternalUrl(url) }
        }
    }

    private fun openExternalUrl(url: String) {
        if (!isNetworkAvailable()) {
            Snackbar.make(rootLayout, R.string.offline_external_link_notice, Snackbar.LENGTH_LONG).show()
            return
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Snackbar.make(rootLayout, R.string.no_browser_notice, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun shareCurrentRoute() {
        val ui = repo.getUI(currentLang)
        val shareText = when (val r = currentRoute) {
            is AppRoute.Home -> getString(R.string.share_home_template)
            is AppRoute.Matches -> {
                val def = repo.getSignDef(r.sign)
                val copy = repo.getSignCopy(currentLang, r.sign)
                val top3 = def.bestMatches.joinToString(", ") {
                    val pCopy = repo.getSignCopy(currentLang, it)
                    "${pCopy.name} (${repo.computeMatchPercent(r.sign, it)}%)"
                }
                getString(
                    R.string.share_matches_template,
                    copy.name,
                    copy.archetype,
                    repo.formatDateRange(currentLang, def.birthStart, def.birthEnd, true),
                    top3,
                    r.sign
                )
            }
            is AppRoute.Partner -> {
                val myCopy = repo.getSignCopy(currentLang, r.sign)
                val pCopy = repo.getSignCopy(currentLang, r.partner)
                val pct = repo.computeMatchPercent(r.sign, r.partner)
                val reading = repo.getPairingReading(currentLang, r.sign, r.partner)
                getString(
                    R.string.share_partner_template,
                    myCopy.name,
                    pCopy.name,
                    pct,
                    reading.shortWhy,
                    ui.balanceTipLabel,
                    reading.balanceTip,
                    r.sign,
                    r.partner
                )
            }
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(sendIntent, getString(R.string.share_chooser_title)))
    }
}
