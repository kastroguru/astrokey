package eu.kastroguru.astrodiary

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import dagger.hilt.android.HiltAndroidApp
import eu.kastroguru.astrodiary.data.ChironRepair
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class AstroDiaryApp : Application() {

    @Inject lateinit var chironRepair: ChironRepair

    override fun onCreate() {
        super.onCreate()
        val prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        val current = AppCompatDelegate.getApplicationLocales()
        val hasExplicitLocale = !current.isEmpty &&
                current.toLanguageTags().isNotEmpty() &&
                current.toLanguageTags() != "und"

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch { chironRepair.runOnce() }

        // Existing users who already have a locale set skip the picker on upgrade.
        if (hasExplicitLocale && !prefs.getBoolean("language_picked", false)) {
            prefs.edit().putBoolean("language_picked", true).apply()
        }
    }
}
