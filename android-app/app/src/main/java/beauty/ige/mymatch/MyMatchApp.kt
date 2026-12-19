package beauty.ige.mymatch

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

class MyMatchApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val themePref = prefs.getString(KEY_THEME, THEME_SYSTEM) ?: THEME_SYSTEM
        applyNightMode(themePref)
    }

    companion object {
        const val PREFS_NAME = "mymatch_prefs"
        const val KEY_LANG = "sunsigns_lang"
        const val KEY_THEME = "sunsigns_theme"
        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"

        fun applyNightMode(themePref: String) {
            val mode = when (themePref) {
                THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            if (AppCompatDelegate.getDefaultNightMode() != mode) {
                AppCompatDelegate.setDefaultNightMode(mode)
            }
        }
    }
}
