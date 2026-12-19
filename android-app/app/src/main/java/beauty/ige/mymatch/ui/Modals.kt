package beauty.ige.mymatch.ui

import android.app.Dialog
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import androidx.core.content.ContextCompat
import beauty.ige.mymatch.MyMatchApp
import beauty.ige.mymatch.R
import beauty.ige.mymatch.data.ZodiacRepository
import kotlin.math.min

object Modals {

    fun showSettingsDialog(
        context: Context,
        repo: ZodiacRepository,
        currentLang: String,
        currentTheme: String,
        onThemeSelected: (String) -> Unit,
        onLangSelected: (String) -> Unit
    ): Dialog {
        val density = context.resources.displayMetrics.density
        fun dp(v: Int): Int = (v * density).toInt()

        val ui = repo.getUI(currentLang)
        val tCopy = repo.getThemeCopy(currentLang)
        val isRtl = currentLang == "ar"

        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(context, R.drawable.bg_card)
            setPadding(dp(20), dp(18), dp(20), dp(18))
            layoutDirection = if (isRtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        }

        // Header
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(14))
        }
        val titleView = TextView(context).apply {
            text = tCopy.title
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val closeBtn = ImageButton(context).apply {
            setImageResource(R.drawable.ic_close)
            imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_muted))
            background = ContextCompat.getDrawable(context, R.drawable.bg_circle_btn)
            contentDescription = ui.closeButton
            setPadding(dp(9), dp(9), dp(9), dp(9))
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(40))
            setOnClickListener { dialog.dismiss() }
        }
        header.addView(titleView)
        header.addView(closeBtn)
        panel.addView(header)

        // Scrollable body
        val scroll = ScrollView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }
        val body = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }

        // Theme section label
        body.addView(buildSectionLabel(context, R.drawable.ic_sun, tCopy.label, dp(6)))

        val themeSeg = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            background = ContextCompat.getDrawable(context, R.drawable.bg_subtle_card)
            setPadding(dp(4), dp(4), dp(4), dp(4))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(18) }
        }

        val themeOpts = listOf(
            Triple(MyMatchApp.THEME_SYSTEM, tCopy.system, R.drawable.ic_monitor),
            Triple(MyMatchApp.THEME_LIGHT, tCopy.light, R.drawable.ic_sun),
            Triple(MyMatchApp.THEME_DARK, tCopy.dark, R.drawable.ic_moon)
        )
        for ((optId, optLabel, iconRes) in themeOpts) {
            val active = optId == currentTheme
            val btn = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                isClickable = true
                isFocusable = true
                background = if (active) {
                    ContextCompat.getDrawable(context, R.drawable.bg_tab_active)
                } else {
                    null
                }
                setPadding(dp(8), dp(10), dp(8), dp(10))
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                contentDescription = optLabel
                setOnClickListener {
                    dialog.dismiss()
                    onThemeSelected(optId)
                }
            }
            val icon = ImageView(context).apply {
                setImageResource(iconRes)
                imageTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(
                        context,
                        if (active) R.color.accent else R.color.text_muted
                    )
                )
                layoutParams = LinearLayout.LayoutParams(dp(16), dp(16)).apply {
                    marginEnd = dp(6)
                }
            }
            val label = TextView(context).apply {
                text = optLabel
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                setTypeface(null, if (active) Typeface.BOLD else Typeface.NORMAL)
                setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (active) R.color.accent else R.color.text_muted
                    )
                )
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
            btn.addView(icon)
            btn.addView(label)
            themeSeg.addView(btn)
        }
        body.addView(themeSeg)

        // Language label
        body.addView(buildSectionLabel(context, R.drawable.ic_globe, ui.languageLabel, dp(8)))

        val cols = if (context.resources.configuration.screenWidthDp >= 520) 3 else 2
        val langGrid = GridLayout(context).apply {
            columnCount = cols
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        for (langOpt in repo.languages) {
            val active = langOpt.code == currentLang
            val item = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                isClickable = true
                isFocusable = true
                background = ContextCompat.getDrawable(
                    context,
                    if (active) R.drawable.bg_tab_active else R.drawable.bg_tab_inactive
                )
                setPadding(dp(12), dp(11), dp(12), dp(11))
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                }
                setOnClickListener {
                    dialog.dismiss()
                    onLangSelected(langOpt.code)
                }
            }
            val nameTv = TextView(context).apply {
                text = langOpt.nativeName
                setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (active) R.color.accent else R.color.text_main
                    )
                )
                setTypeface(null, if (active) Typeface.BOLD else Typeface.NORMAL)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            item.addView(nameTv)
            if (active) {
                val chk = ImageView(context).apply {
                    setImageResource(R.drawable.ic_check)
                    imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.accent))
                    layoutParams = LinearLayout.LayoutParams(dp(16), dp(16))
                }
                item.addView(chk)
            }
            langGrid.addView(item)
        }
        body.addView(langGrid)
        scroll.addView(body)
        panel.addView(scroll)

        // Footer Close pill
        val closePill = TextView(context).apply {
            text = ui.closeButton
            gravity = Gravity.CENTER
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTypeface(null, Typeface.BOLD)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            background = ContextCompat.getDrawable(context, R.drawable.bg_pill_outline)
            setPadding(dp(20), dp(12), dp(20), dp(12))
            isClickable = true
            isFocusable = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(14) }
            setOnClickListener { dialog.dismiss() }
        }
        panel.addView(closePill)

        dialog.setContentView(panel)
        val screenWidthPx = context.resources.displayMetrics.widthPixels
        val screenHeightPx = context.resources.displayMetrics.heightPixels
        val targetW = min(dp(520), (screenWidthPx * 0.92f).toInt())
        val maxH = (screenHeightPx * 0.86f).toInt()
        dialog.window?.setLayout(targetW, ViewGroup.LayoutParams.WRAP_CONTENT)
        panel.layoutParams = FrameLayout.LayoutParams(targetW, ViewGroup.LayoutParams.WRAP_CONTENT)
        scroll.layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, min(dp(420), maxH - dp(140)))
        dialog.show()
        return dialog
    }

    fun showHelpDialog(
        context: Context,
        repo: ZodiacRepository,
        currentLang: String,
        onSignPicked: (String) -> Unit
    ): Dialog {
        val density = context.resources.displayMetrics.density
        fun dp(v: Int): Int = (v * density).toInt()

        val ui = repo.getUI(currentLang)
        val isRtl = currentLang == "ar"

        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(context, R.drawable.bg_card)
            setPadding(dp(18), dp(16), dp(18), dp(16))
            layoutDirection = if (isRtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        }

        // Header
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(4))
        }
        val titleTv = TextView(context).apply {
            text = ui.helpTitle
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val closeBtn = ImageButton(context).apply {
            setImageResource(R.drawable.ic_close)
            imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_muted))
            background = ContextCompat.getDrawable(context, R.drawable.bg_circle_btn)
            contentDescription = ui.closeButton
            setPadding(dp(9), dp(9), dp(9), dp(9))
            layoutParams = LinearLayout.LayoutParams(dp(40), dp(40))
            setOnClickListener { dialog.dismiss() }
        }
        header.addView(titleTv)
        header.addView(closeBtn)
        panel.addView(header)

        val subtitleTv = TextView(context).apply {
            text = ui.helpSubtitle
            setTextColor(ContextCompat.getColor(context, R.color.text_muted))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(0, 0, 0, dp(12))
        }
        panel.addView(subtitleTv)

        val scroll = ScrollView(context)
        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }

        // Birthday finder card
        val finderCard = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = ContextCompat.getDrawable(context, R.drawable.bg_subtle_card)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(14) }
        }

        val promptTv = TextView(context).apply {
            text = ui.birthdayPrompt
            setTextColor(ContextCompat.getColor(context, R.color.text_main))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, dp(10))
        }
        finderCard.addView(promptTv)

        val controlsRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val monthSpinner = Spinner(context).apply {
            background = ContextCompat.getDrawable(context, R.drawable.bg_tab_inactive)
            contentDescription = context.getString(R.string.birth_month_label)
            adapter = buildSimpleAdapter(context, ui.monthsLong)
            layoutParams = LinearLayout.LayoutParams(0, dp(44), 1.4f).apply { marginEnd = dp(8) }
        }
        val daySpinner = Spinner(context).apply {
            background = ContextCompat.getDrawable(context, R.drawable.bg_tab_inactive)
            contentDescription = context.getString(R.string.birth_day_label)
            adapter = buildSimpleAdapter(context, (1..31).map { it.toString() })
            layoutParams = LinearLayout.LayoutParams(0, dp(44), 0.9f).apply { marginEnd = dp(8) }
        }
        val findBtn = TextView(context).apply {
            text = ui.findMySignBtn
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            background = ContextCompat.getDrawable(context, R.drawable.bg_gradient_pill)
            setPadding(dp(16), dp(10), dp(16), dp(10))
            isClickable = true
            isFocusable = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                dp(44)
            )
        }
        controlsRow.addView(monthSpinner)
        controlsRow.addView(daySpinner)
        controlsRow.addView(findBtn)
        finderCard.addView(controlsRow)

        val resultContainer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = ContextCompat.getDrawable(context, R.drawable.bg_pill_soft_accent)
            setPadding(dp(12), dp(10), dp(14), dp(10))
            visibility = View.GONE
            isClickable = true
            isFocusable = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(12) }
        }
        val resultIcon = ImageView(context).apply {
            layoutParams = LinearLayout.LayoutParams(dp(28), dp(28)).apply { marginEnd = dp(10) }
        }
        val resultText = TextView(context).apply {
            setTextColor(ContextCompat.getColor(context, R.color.accent))
            setTypeface(null, Typeface.BOLD)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val resultArrow = ImageView(context).apply {
            setImageResource(R.drawable.ic_arrow_right)
            imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.accent))
            layoutParams = LinearLayout.LayoutParams(dp(18), dp(18))
        }
        resultContainer.addView(resultIcon)
        resultContainer.addView(resultText)
        resultContainer.addView(resultArrow)
        finderCard.addView(resultContainer)

        content.addView(finderCard)

        // 12-sign direct selection grid
        val gridCols = if (context.resources.configuration.screenWidthDp >= 560) 4 else 2
        val signsGrid = GridLayout(context).apply {
            columnCount = gridCols
        }
        val cardViews = mutableMapOf<String, View>()

        for (signId in repo.signOrder) {
            val def = repo.getSignDef(signId)
            val copy = repo.getSignCopy(currentLang, signId)
            val range = repo.formatDateRange(currentLang, def.birthStart, def.birthEnd, true)

            val card = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isClickable = true
                isFocusable = true
                background = ContextCompat.getDrawable(context, R.drawable.bg_tab_inactive)
                setPadding(dp(10), dp(12), dp(10), dp(12))
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                }
                setOnClickListener {
                    dialog.dismiss()
                    onSignPicked(signId)
                }
            }
            val icon = ImageView(context).apply {
                setImageResource(ZodiacRepository.signDrawableRes(signId))
                layoutParams = LinearLayout.LayoutParams(dp(44), dp(44)).apply { bottomMargin = dp(6) }
                contentDescription = null
            }
            val nameTv = TextView(context).apply {
                text = copy.name
                setTextColor(ContextCompat.getColor(context, R.color.text_main))
                setTypeface(null, Typeface.BOLD)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
            val rangeTv = TextView(context).apply {
                text = range
                setTextColor(ContextCompat.getColor(context, R.color.text_subtle))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
            card.addView(icon)
            card.addView(nameTv)
            card.addView(rangeTv)
            signsGrid.addView(card)
            cardViews[signId] = card
        }

        findBtn.setOnClickListener {
            val month = monthSpinner.selectedItemPosition + 1
            val day = daySpinner.selectedItemPosition + 1
            val foundId = repo.getSignByBirthday(month, day)
            val foundCopy = repo.getSignCopy(currentLang, foundId)

            for ((id, cardView) in cardViews) {
                cardView.background = ContextCompat.getDrawable(
                    context,
                    if (id == foundId) R.drawable.bg_tab_active else R.drawable.bg_tab_inactive
                )
            }
            resultIcon.setImageResource(ZodiacRepository.signDrawableRes(foundId))
            resultText.text = ui.birthdayFound.replace("{sign}", foundCopy.name)
            resultContainer.visibility = View.VISIBLE
            resultContainer.setOnClickListener {
                dialog.dismiss()
                onSignPicked(foundId)
            }
        }

        content.addView(signsGrid)
        scroll.addView(content)
        panel.addView(scroll)

        dialog.setContentView(panel)
        val screenWidthPx = context.resources.displayMetrics.widthPixels
        val screenHeightPx = context.resources.displayMetrics.heightPixels
        val targetW = min(dp(640), (screenWidthPx * 0.94f).toInt())
        val maxScrollH = (screenHeightPx * 0.85f).toInt() - dp(110)
        dialog.window?.setLayout(targetW, ViewGroup.LayoutParams.WRAP_CONTENT)
        panel.layoutParams = FrameLayout.LayoutParams(targetW, ViewGroup.LayoutParams.WRAP_CONTENT)
        scroll.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            maxScrollH.coerceAtLeast(dp(260))
        )
        dialog.show()
        return dialog
    }

    private fun buildSectionLabel(context: Context, iconRes: Int, labelText: String, bottomMarginPx: Int): View {
        val dp8 = (8 * context.resources.displayMetrics.density).toInt()
        val dp16 = (16 * context.resources.displayMetrics.density).toInt()
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = bottomMarginPx }

            addView(ImageView(context).apply {
                setImageResource(iconRes)
                imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.accent))
                layoutParams = LinearLayout.LayoutParams(dp16, dp16).apply { marginEnd = dp8 }
            })
            addView(TextView(context).apply {
                text = labelText
                setTextColor(ContextCompat.getColor(context, R.color.text_muted))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
                setTypeface(null, Typeface.BOLD)
            })
        }
    }

    private fun buildSimpleAdapter(context: Context, items: List<String>): ArrayAdapter<String> {
        val textColor = ContextCompat.getColor(context, R.color.text_main)
        val bgColor = ContextCompat.getColor(context, R.color.bg_elevated)
        val dp10 = (10 * context.resources.displayMetrics.density).toInt()
        return object : ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, items) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val tv = super.getView(position, convertView, parent) as TextView
                tv.setTextColor(textColor)
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                tv.setPadding(dp10, dp10 / 2, dp10, dp10 / 2)
                return tv
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val tv = super.getDropDownView(position, convertView, parent) as TextView
                tv.setTextColor(textColor)
                tv.setBackgroundColor(bgColor)
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                tv.setPadding(dp10, dp10, dp10, dp10)
                return tv
            }
        }.apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
    }
}
