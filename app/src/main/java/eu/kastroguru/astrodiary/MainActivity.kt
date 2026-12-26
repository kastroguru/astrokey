package eu.kastroguru.astrodiary

import android.content.Context
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import eu.kastroguru.astrodiary.ui.export.Exportable
import eu.kastroguru.astrodiary.ui.export.ExportSheet
import eu.kastroguru.astrodiary.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import eu.kastroguru.astrodiary.data.ChosenLanguage
import eu.kastroguru.astrodiary.data.ReadingMode
import eu.kastroguru.astrodiary.data.ReadingModeStore
import eu.kastroguru.astrodiary.ui.help.Glossary
import eu.kastroguru.astrodiary.ui.help.ScreenHelp
import eu.kastroguru.astrodiary.ui.legal.LegalFragment
import eu.kastroguru.astrodiary.widget.PlanetsNowWidget

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject lateinit var readingModeStore: ReadingModeStore

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private val exportSheet = ExportSheet(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ChosenLanguage.handOver(this)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Android 15 (targetSdk 35) enforces edge-to-edge: the system bars become transparent and
        // content draws behind them. Pad the toolbar by the status-bar inset (its lavender background
        // then fills the strip) and the bottom nav by the navigation-bar inset, so neither slips under
        // a system bar. No-op on older devices, where the system already insets the content.
        WindowInsetsControllerCompat(window, binding.root).apply {
            isAppearanceLightStatusBars = true       // dark status icons on the pale strip
            isAppearanceLightNavigationBars = true
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.toolbar) { v, insets ->
            v.updatePadding(top = insets.getInsets(WindowInsetsCompat.Type.systemBars()).top)
            insets
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNavigation) { v, insets ->
            v.updatePadding(bottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        val languagePicked = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
            .getBoolean("language_picked", false)

        val graph = navController.navInflater.inflate(R.navigation.nav_graph)
        graph.setStartDestination(
            when {
                !languagePicked -> R.id.languagePickerFragment
                !readingModeStore.isChosen -> R.id.readingModePickerFragment
                else -> R.id.nowFragment   // the app always opens on the current sky
            }
        )
        // The only setGraph: the layout names no graph, so this one restores the screen the person was
        // on when the activity is recreated (rotation, dark mode, a new language, a killed process).
        navController.setGraph(graph, null)
        // …except on the first-run pickers: choosing a language recreates the activity on purpose, and
        // then the next step is the one computed above.
        val restored = navController.currentDestination?.id
        if (restored in PICKERS && restored != graph.startDestinationId) {
            navController.navigate(graph.startDestinationId, null, navOptions {
                popUpTo(navController.graph.id) { inclusive = true }
            })
        }

        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.birthDataListFragment,
                R.id.eventListFragment,
                R.id.nowFragment,
                R.id.transitFragment,
                R.id.transitReadingFragment,
                R.id.humanDesignFragment
            )
        )

        setupActionBarWithNavController(navController, appBarConfiguration)
        binding.bottomNavigation.setupWithNavController(navController)

        // The transits tab leads somewhere different in plain mode: today's contacts in words, with
        // no date controls, because moving the date means nothing to someone who does not read charts.
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val screen = firstScreens(item.itemId).first()
            if (screen == item.itemId) {
                NavigationUI.onNavDestinationSelected(item, navController)
            } else {
                // Opened as a tab, exactly as NavigationUI opens the others. A plain navigate()
                // put it on top of the current tab, which then kept showing it when tapped.
                navController.navigate(screen, null, navOptions {
                    launchSingleTop = true
                    restoreState = true
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                })
            }
            true   // also when the tab comes back with another screen open on its first one, which NavigationUI denies
        }
        // A second tap leads back to the first screen of the tab, but not out of a form: the text would be lost.
        binding.bottomNavigation.setOnItemReselectedListener { item ->
            val screens = firstScreens(item.itemId)
            val current = navController.currentDestination?.id
            if (current != screens.first() && current !in FORMS) screens.any { navController.popBackStack(it, false) }
        }

        navController.addOnDestinationChangedListener { _, destination, arguments ->
            val isPickerScreen = destination.id in PICKERS
            // Past the first questions Now is home, as at every later start. With a question as home, the
            // tabs of the first session piled up under Back.
            if (!isPickerScreen) graph.setStartDestination(R.id.nowFragment)
            binding.toolbar.visibility = if (isPickerScreen) View.GONE else View.VISIBLE
            binding.bottomNavigation.visibility = if (isPickerScreen) View.GONE else View.VISIBLE

            // The "?" belongs to the screen, not to the activity: look its explanation up here so
            // every destination gets one without having to remember anything in the fragment.
            // The wheel button belongs to the reading screen: that is the one place where the chart
            // is deliberately not on screen.
            val birthId = arguments?.getLong("birthDataId")?.takeIf { it != 0L }
            val eventId = arguments?.getLong("eventId")?.takeIf { it != 0L }
            when (destination.id) {
                R.id.chartReadingFragment -> {
                    chartToggleIcon = R.drawable.ic_chart_wheel
                    chartToggleAction = birthId?.let {
                        { switchTo(R.id.chartFragment, bundleOf("birthDataId" to it)) }
                    }
                }
                R.id.transitReadingFragment -> {
                    chartToggleIcon = R.drawable.ic_chart_wheel
                    chartToggleAction = { switchTo(R.id.transitFragment) }
                    binding.bottomNavigation.menu.findItem(R.id.transitFragment)?.isChecked = true
                }
                R.id.chartFragment, R.id.planetTableFragment, R.id.birthDataDetailFragment -> {
                    chartToggleIcon = R.drawable.ic_chart_wheel_off
                    chartToggleAction = birthId?.let {
                        { switchTo(R.id.chartReadingFragment, bundleOf("birthDataId" to it)) }
                    }
                }
                R.id.transitFragment -> {
                    chartToggleIcon = R.drawable.ic_chart_wheel_off
                    chartToggleAction = { switchTo(R.id.transitReadingFragment) }
                }
                // Events have the same pair: the entry as it reads, and the chart behind it.
                R.id.eventDetailFragment -> {
                    chartToggleIcon = R.drawable.ic_chart_wheel
                    chartToggleAction = eventId?.let {
                        { switchTo(R.id.eventChartFragment, bundleOf("eventId" to it)) }
                    }
                }
                R.id.eventChartFragment, R.id.eventPlanetTableFragment -> {
                    chartToggleIcon = R.drawable.ic_chart_wheel_off
                    chartToggleAction = eventId?.let {
                        { switchTo(R.id.eventDetailFragment, bundleOf("eventId" to it)) }
                    }
                }
                else -> {
                    chartToggleIcon = null
                    chartToggleAction = null
                }
            }

            // The forms are labelled "Add …" in the graph, and NavigationUI writes that label over
            // any title a fragment sets, so an edit must be named here, after it has done so.
            val editing = (destination.id == R.id.birthDataFormFragment && birthId != null) ||
                (destination.id == R.id.eventFormFragment && eventId != null)
            if (editing) supportActionBar?.title = getString(R.string.edit_birth_data)

            helpTextRes = ScreenHelp.forDestination(destination.id)
            helpScreenTitle = destination.label?.toString().orEmpty()
            invalidateOptionsMenu()
        }
    }

    /** What a tab opens with. The transits have two such screens, and the reading mode says which comes first. */
    private fun firstScreens(tab: Int): List<Int> = when {
        tab != R.id.transitFragment -> listOf(tab)
        readingModeStore.current == ReadingMode.PLAIN -> listOf(R.id.transitReadingFragment, R.id.transitFragment)
        else -> listOf(R.id.transitFragment, R.id.transitReadingFragment)
    }

    /** Between a chart and its words: back to the other one if it is open underneath, or Back would walk through every switch. */
    private fun switchTo(screen: Int, args: Bundle? = null) {
        if (!navController.popBackStack(screen, false)) navController.navigate(screen, args)
    }

    /** Explanation of the screen currently on top, or null for screens without a title. */
    private var helpTextRes: Int? = null
    /**
     * The chart button is a two-way switch, not a one-way door: a wheel on the plain screens (tap to
     * see the chart) and a struck-through wheel on the astrologer's screens (tap to leave it).
     */
    private var chartToggleIcon: Int? = null
    private var chartToggleAction: (() -> Unit)? = null
    private var helpScreenTitle: String = ""

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.action_share)?.isVisible = navController.currentDestination?.id in SHAREABLE
        menu.findItem(R.id.action_help)?.isVisible = helpTextRes != null
        menu.findItem(R.id.action_chart)?.apply {
            isVisible = chartToggleAction != null
            chartToggleIcon?.let { setIcon(it) }
            setTitle(if (chartToggleIcon == R.drawable.ic_chart_wheel_off) R.string.show_reading else R.string.show_chart)
        }
        return super.onPrepareOptionsMenu(menu)
    }

    private fun showScreenHelp() {
        val textRes = helpTextRes ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(helpScreenTitle.ifBlank { getString(R.string.help_title) })
            .setMessage(textRes)
            .setNeutralButton(R.string.glossary) { _, _ -> Glossary.show(this) }
            .setPositiveButton(R.string.help_got_it, null)
            .show()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_chart) {
            chartToggleAction?.invoke()
            return true
        }
        if (item.itemId == R.id.action_share) {
            val screen = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
                ?.childFragmentManager?.primaryNavigationFragment as? Exportable
            val doc = screen?.export()
            if (doc != null) exportSheet.show(doc)
            else Toast.makeText(this, R.string.export_not_ready, Toast.LENGTH_SHORT).show()
            return true
        }
        if (item.itemId == R.id.action_help) {
            showScreenHelp()
            return true
        }
        if (item.itemId == R.id.action_burger) {
            val anchor = binding.toolbar.findViewById<View>(R.id.action_burger) ?: binding.toolbar
            val popup = PopupMenu(this, anchor)
            popup.menuInflater.inflate(R.menu.menu_overflow, popup.menu)
            popup.setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.action_settings -> navController.navigate(R.id.settingsFragment)
                    R.id.action_terms    -> navController.navigate(
                        R.id.legalFragment,
                        bundleOf(LegalFragment.ARG_TYPE to LegalFragment.TYPE_TERMS)
                    )
                    R.id.action_privacy  -> navController.navigate(
                        R.id.legalFragment,
                        bundleOf(LegalFragment.ARG_TYPE to LegalFragment.TYPE_PRIVACY)
                    )
                    R.id.action_gdpr     -> navController.navigate(
                        R.id.legalFragment,
                        bundleOf(LegalFragment.ARG_TYPE to LegalFragment.TYPE_GDPR)
                    )
                }
                true
            }
            popup.show()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    /** The home screen comes next: its widget shows the hour, place and language of now. */
    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) PlanetsNowWidget.renew(this)
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }

    private companion object {
        val PICKERS = setOf(R.id.languagePickerFragment, R.id.readingModePickerFragment)
        val FORMS = setOf(R.id.birthDataFormFragment, R.id.eventFormFragment)

        /** Destinations whose fragment is [Exportable]. */
        val SHAREABLE = setOf(R.id.humanDesignFragment, R.id.chartFragment, R.id.chartReadingFragment,
            R.id.transitFragment, R.id.transitReadingFragment, R.id.nowFragment,
            R.id.eventChartFragment, R.id.synastryFragment)
    }
}
