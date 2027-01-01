package ms.mattschlenkrich.billsprojectionv2.ui.main

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavHostController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.functions.DateFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalDateFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalVisualsFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.NumberFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.VisualsFunctions
import ms.mattschlenkrich.billsprojectionv2.common.projections.UpdateBudgetPredictions
import ms.mattschlenkrich.billsprojectionv2.common.settings.SettingsManager
import ms.mattschlenkrich.billsprojectionv2.common.theme.BillsProjectionTheme
import ms.mattschlenkrich.billsprojectionv2.common.viewmodel.MainViewModel
import ms.mattschlenkrich.billsprojectionv2.dataBase.BillsDatabase
import ms.mattschlenkrich.billsprojectionv2.dataBase.viewModel.AccountUpdateViewModel
import ms.mattschlenkrich.billsprojectionv2.dataBase.viewModel.AccountViewModel
import ms.mattschlenkrich.billsprojectionv2.dataBase.viewModel.BudgetItemViewModel
import ms.mattschlenkrich.billsprojectionv2.dataBase.viewModel.BudgetRuleViewModel
import ms.mattschlenkrich.billsprojectionv2.dataBase.viewModel.TransactionViewModel
import ms.mattschlenkrich.billsprojectionv2.dataBase.viewModel.ViewModelHelper
import ms.mattschlenkrich.billsprojectionv2.ui.auth.LoginScreen
import ms.mattschlenkrich.billsprojectionv2.ui.navigation.Screen
import ms.mattschlenkrich.billsprojectionv2.ui.sync.SyncActivity
import ms.mattschlenkrich.billsprojectionv2.ui.sync.SyncService
import java.time.LocalDate

private const val TAG = "MainActivity"

/**
 * Main entry point activity for Bills Projection V2.
 *
 * Manages core application lifecycle, ViewModel instantiation, password authentication,
 * edge-to-edge layout, top menu bar proxying, budget prediction updates, and main UI host setup.
 */
class MainActivity : AppCompatActivity() {

    /** ViewModel managing main UI actions and shared state. */
    lateinit var mainViewModel: MainViewModel

    /** ViewModel handling account data operations. */
    lateinit var accountViewModel: AccountViewModel

    /** ViewModel managing budget rules and recurring item logic. */
    lateinit var budgetRuleViewModel: BudgetRuleViewModel

    /** ViewModel handling transaction records and history operations. */
    lateinit var transactionViewModel: TransactionViewModel

    /** ViewModel managing individual budget items and projections. */
    lateinit var budgetItemViewModel: BudgetItemViewModel

    /** ViewModel handling account balance recalculations and updates. */
    lateinit var accountUpdateViewModel: AccountUpdateViewModel

    /** Reactive state holder for the top app bar state. */
    val topMenuBarState = mutableStateOf(TopBarState())

    /**
     * Interface proxy allowing screens/composables to update the top app bar properties dynamically.
     */
    interface MenuHostProxy {
        /** Gets or sets the current title displayed in the top bar. */
        var title: String

        /**
         * Sets the top bar title using a string resource identifier.
         *
         * @param titleResId String resource ID for the title.
         */
        fun setTitle(titleResId: Int)
    }

    /**
     * Concrete implementation of [MenuHostProxy] that updates [topMenuBarState].
     */
    inner class TopMenuBarProxy : MenuHostProxy {
        override var title: String
            get() = topMenuBarState.value.title
            set(value) {
                topMenuBarState.value = topMenuBarState.value.copy(title = value)
            }

        override fun setTitle(titleResId: Int) {
            title = getString(titleResId)
        }
    }

    /** Lazily initialized top menu bar proxy instance. */
    val topMenuBar: MenuHostProxy by lazy { TopMenuBarProxy() }

    /**
     * Data class holding UI state for the top app bar.
     *
     * @property title Current title string displayed in the top bar.
     */
    data class TopBarState(val title: String = "")

    /** State indicating whether a budget update task is currently in progress. */
    var isUpdating = mutableStateOf(value = false)

    /** State indicating whether the user has successfully authenticated. */
    private var isAuthenticated = mutableStateOf(value = false)

    /**
     * Initializes the activity, enables edge-to-edge layout, verifies password protection,
     * configures ViewModel instances, and sets up the root Compose UI content.
     *
     * @param savedInstanceState Saved state bundle from a previous activity instance, if available.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        setTheme(R.style.Theme_BillsProjectionV2)
        super.onCreate(savedInstanceState)

        handleNotificationIntent(intent)

        setupViewModels()

        val settingsManager = SettingsManager(this)
        val settings = settingsManager.getSettings()
        val isFirstRun = settings.isFirstRun
        if (isFirstRun) {
            settingsManager.saveSettings(settings.copy(isFirstRun = false))
        }

        isAuthenticated.value = (!settings.usePasswordProtection) || (settings.passwordHash == null)

        lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_STOP) {
                    val s = SettingsManager(this).getSettings()
                    if ((s.usePasswordProtection) && (s.passwordHash != null)) {
                        isAuthenticated.value = false
                    }
                }
            },
        )

        setContent {
            val s = remember { SettingsManager(this).getSettings() }
            val fontScale = when (s.fontSize) {
                "small" -> 0.8f
                "large" -> 1.2f
                "extra_large" -> 1.5f
                else -> 1.0f
            }
            BillsProjectionTheme(fontScale = fontScale) {
                CompositionLocalProvider(
                    LocalNumberFunctions provides NumberFunctions(),
                    LocalDateFunctions provides DateFunctions(),
                    LocalVisualsFunctions provides VisualsFunctions(),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        if (isAuthenticated.value) {
                            MainScreen(
                                activity = this@MainActivity,
                                isFirstRun = isFirstRun
                            )
                        } else {
                            LoginScreen(
                                passwordHash = s.passwordHash ?: "",
                                onAuthenticated = { isAuthenticated.value = true },
                            ) { newHash ->
                                val currentSettings = settingsManager.getSettings()
                                settingsManager.saveSettings(currentSettings.copy(passwordHash = newHash))
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Initializes all ViewModels required by the application.
     *
     * @param clearExisting If `true`, resets the database instance prior to setting up ViewModels.
     */
    fun setupViewModels(clearExisting: Boolean = false) {
        if (clearExisting) {
            BillsDatabase.resetInstance()
        }
        mainViewModel = ViewModelHelper.setupMainViewModel(this)
        accountViewModel = ViewModelHelper.setupAccountViewModel(this)
        budgetRuleViewModel = ViewModelHelper.setupBudgetRuleViewModel(this)
        transactionViewModel = ViewModelHelper.setupTransactionViewModel(this)
        budgetItemViewModel = ViewModelHelper.setupBudgetItemViewModel(this)
        accountUpdateViewModel = ViewModelHelper.setupAccountUpdateViewModel(
            this, transactionViewModel, accountViewModel,
        )
    }

    /**
     * Processes menu item selections and performs the corresponding navigation or action.
     *
     * @param actionId Resource ID of the selected menu action (e.g. `R.id.action_update_predictions`).
     * @param navController Navigation controller used for navigating between screens.
     */
    fun handleMenuAction(actionId: Int, navController: NavHostController) {
        when (actionId) {
            R.id.action_update_predictions -> updateBudget()
            R.id.action_view_summary -> navController.navigate(Screen.BudgetList.route)
            R.id.action_delete_predictions -> chooseDeleteFuturePredictions()
            R.id.action_settings -> navController.navigate(Screen.Settings.route)
            R.id.action_help -> navController.navigate(Screen.Help.route)
            R.id.action_privacy_policy -> {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = getString(R.string.https_www_mschlenkrich_ca_privacy_policy).toUri()
                }
                startActivity(intent)
            }
        }
    }

    /**
     * Displays a confirmation dialog before deleting future budget predictions.
     */
    private fun chooseDeleteFuturePredictions() {
        AlertDialog.Builder(this).apply {
            setTitle(getString(R.string.title_warning_confirm_delete))
            setMessage(
                getString(R.string.msg_warning_drastic_change)
            )
            setPositiveButton(getString(R.string.action_confirm)) { _, _ ->
                deleteFuturePredictions()
            }
            setNegativeButton(getString(R.string.action_cancel)) { _, _ -> }
            show()
        }
    }

    /**
     * Prompts the user with a date picker dialog to select a projection end date and initiates
     * the budget predictions update calculation.
     */
    fun updateBudget() {
        val defaultDate = LocalDate.now().plusMonths(3)
        val picker = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val selectedDate = LocalDate.of(year, month + 1, dayOfMonth).toString()
                performBudgetUpdate(selectedDate)
            },
            defaultDate.year,
            defaultDate.monthValue - 1,
            defaultDate.dayOfMonth
        )
        picker.setTitle(getString(R.string.title_choose_projection_date))
        picker.show()
    }

    /**
     * Performs budget predictions calculation asynchronously in the IO scope up to [stopDate].
     *
     * @param stopDate ISO date string (YYYY-MM-DD) indicating the end date for predictions.
     */
    private fun performBudgetUpdate(stopDate: String) {
        isUpdating.value = true
        val updateBudgetPredictions = UpdateBudgetPredictions(this)
        CoroutineScope(Dispatchers.IO).launch {
            updateBudgetPredictions.updatePredictions(stopDate)
            isUpdating.value = false
            doTheUpdate(getString(R.string.msg_budget_updated))
        }
    }

    /**
     * Displays an alert dialog showing update results and prompts the user to perform a Google Drive
     * sync if a Drive account is configured.
     *
     * @param msg Result message to display in the dialog.
     */
    private fun doTheUpdate(msg: String) {
        runOnUiThread {
            val settings = SettingsManager(this).getSettings()
            if (!settings.driveAccount.isNullOrEmpty()) {
                AlertDialog.Builder(this).apply {
                    setTitle(getString(R.string.title_update_results))
                    setMessage("$msg\n\n${getString(R.string.prompt_sync_after_update)}")
                    setPositiveButton(getString(R.string.title_sync)) { _, _ ->
                        startActivity(Intent(this@MainActivity, SyncActivity::class.java))
                    }
                    setNegativeButton(getString(R.string.action_cancel), null)
                    show()
                }
            } else {
                AlertDialog.Builder(this).apply {
                    setTitle(getString(R.string.title_update_results))
                    setMessage(msg)
                    setPositiveButton(getString(R.string.action_ok)) { _, _ -> }
                    show()
                }
            }
        }
    }

    /**
     * Removes future budget predictions from the database asynchronously.
     */
    private fun deleteFuturePredictions() {
        val updateBudgetPredictions =
            UpdateBudgetPredictions(this)
        lifecycleScope.launch {
            updateBudgetPredictions.killPredictions()
        }
    }

    /**
     * Called when the activity resumes into the foreground.
     */
    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume called")
    }

    /**
     * Called when a new intent is delivered to this existing activity instance.
     *
     * @param intent The new intent delivered to the activity.
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    /**
     * Processes intent extras to cancel any pending notifications managed by [SyncService].
     *
     * @param intent Intent passed to the activity.
     */
    private fun handleNotificationIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(SyncService.EXTRA_CANCEL_NOTIFICATIONS, false) == true) {
            SyncService.cancelNotifications(this)
        }
    }
}