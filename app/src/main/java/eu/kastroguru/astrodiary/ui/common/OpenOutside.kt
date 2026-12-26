package eu.kastroguru.astrodiary.ui.common

import android.content.ActivityNotFoundException
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import eu.kastroguru.astrodiary.R

/** Opens something of another app (browser, file or photo picker). Not every phone has one, and without this the app would close. */
fun Fragment.openOutside(open: () -> Unit) {
    try {
        open()
    } catch (_: ActivityNotFoundException) {
        view?.let { Snackbar.make(it, R.string.no_app_for_this, Snackbar.LENGTH_LONG).show() }
    }
}
