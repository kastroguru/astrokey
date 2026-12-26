package eu.kastroguru.astrodiary

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import dagger.hilt.android.HiltAndroidApp
import eu.kastroguru.astrodiary.data.AppText
import eu.kastroguru.astrodiary.data.ChosenLanguage
import eu.kastroguru.astrodiary.data.PositionRepair
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class AstroDiaryApp : Application() {

    @Inject lateinit var positionRepair: PositionRepair

    override fun onCreate() {
        super.onCreate()
        ChosenLanguage.restore(this)
        val prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        val current = AppCompatDelegate.getApplicationLocales()
        val hasExplicitLocale = !current.isEmpty &&
                current.toLanguageTags().isNotEmpty() &&
                current.toLanguageTags() != "und"

        AppText.init(this)
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            launch { AppText.preload() }
            positionRepair.runOnce()
        }

        // Existing users who already have a locale set skip the picker on upgrade.
        if (hasExplicitLocale && !prefs.getBoolean("language_picked", false)) {
            prefs.edit().putBoolean("language_picked", true).apply()
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        ChosenLanguage.apply(this)
    }
}
