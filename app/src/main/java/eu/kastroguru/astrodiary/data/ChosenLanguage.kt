package eu.kastroguru.astrodiary.data

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

/**
 * The language chosen in the app. Android 13 and later keeps it and gives it to the whole app. Below that
 * AppCompat gives it to the screens only, and only until the app is closed. Keeping it, and giving it to
 * dates, numbers and whatever reads a text outside a screen, happens here.
 */
object ChosenLanguage {

    private const val KEY = "language"

    private fun prefs(context: Context) = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    /** Changes the language; the screen that is open is rebuilt in it. */
    fun choose(context: Context, language: AppLanguage) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            prefs(context).edit().putString(KEY, language.tag).apply()
            apply(context.applicationContext)
        }
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.tag))
    }

    /** When the process starts, before anything reads a text. */
    fun restore(app: Application) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return
        val tag = prefs(app).getString(KEY, null) ?: return
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
        apply(app)
    }

    /** The phone was updated after the choice, or the data came from an older one: from here on Android keeps it. */
    fun handOver(activity: Activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val tag = prefs(activity).getString(KEY, null) ?: return
        prefs(activity).edit().remove(KEY).apply()
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
    }

    /** Android puts the language of the phone back whenever its configuration changes: dark mode, rotation, font size. */
    fun apply(app: Context) {
        val tag = prefs(app).getString(KEY, null) ?: return
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val resources = app.resources
        val inLanguage = Configuration(resources.configuration).apply { setLocale(locale) }
        @Suppress("DEPRECATION") // its replacement makes a new context, and the application has only this one
        resources.updateConfiguration(inLanguage, resources.displayMetrics)
    }
}
