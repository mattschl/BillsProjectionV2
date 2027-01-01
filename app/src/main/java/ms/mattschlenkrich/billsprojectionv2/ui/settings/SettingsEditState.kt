package ms.mattschlenkrich.billsprojectionv2.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ms.mattschlenkrich.billsprojectionv2.common.ALL_ITEMS
import ms.mattschlenkrich.billsprojectionv2.common.settings.AppSettings

/**
 * State holder class managing UI state for editing application settings.
 *
 * Encapsulates state for font size scaling, dark/light theme mode, password security configurations,
 * default account filters, automated sync reminders, budget prediction warning thresholds,
 * column layout preferences, and list density preferences.
 *
 * @param initialSettings The initial [AppSettings] values used to populate the edit state.
 */
class SettingsEditState(initialSettings: AppSettings) {
    /** Font size scale preference key (e.g., "small", "medium", "large", "extra_large"). */
    var fontSize by mutableStateOf(initialSettings.fontSize ?: "medium")

    /** Theme mode preference key ("system", "light", or "dark"). */
    var themeMode by mutableStateOf(initialSettings.themeMode ?: "system")

    /** Whether password protection is enabled for app startup. */
    var usePasswordProtection by mutableStateOf(initialSettings.usePasswordProtection)

    /** Indicates whether a password hash has been configured. */
    var isPasswordSet by mutableStateOf(initialSettings.passwordHash != null)

    /** Default account name or filter selected for main views. */
    var defaultAccount by mutableStateOf(initialSettings.defaultAccount ?: ALL_ITEMS)

    /** Number of days after last sync before showing a sync warning reminder. */
    var syncWarningDays by mutableIntStateOf(initialSettings.syncWarningDays)

    /** Number of weeks remaining before prediction expiration to trigger a budget update warning. */
    var budgetUpdateWarningWeeks by mutableIntStateOf(initialSettings.budgetUpdateWarningWeeks)

    /** Column layout preference key ("narrow", "medium", or "wide"). */
    var columnPreference by mutableStateOf(initialSettings.columnPreference ?: "medium")

    /** List item density preference key ("compact", "medium", or "spacious"). */
    var listDensityPreference by mutableStateOf(initialSettings.listDensityPreference ?: "medium")

    /**
     * Updates all state properties from an updated [AppSettings] instance.
     *
     * @param settings The updated [AppSettings] instance to synchronize state from.
     */
    fun updateFrom(settings: AppSettings) {
        fontSize = settings.fontSize ?: "medium"
        themeMode = settings.themeMode ?: "system"
        usePasswordProtection = settings.usePasswordProtection
        isPasswordSet = settings.passwordHash != null
        defaultAccount = settings.defaultAccount ?: ALL_ITEMS
        syncWarningDays = settings.syncWarningDays
        budgetUpdateWarningWeeks = settings.budgetUpdateWarningWeeks
        columnPreference = settings.columnPreference ?: "medium"
        listDensityPreference = settings.listDensityPreference ?: "medium"
    }
}

/**
 * Creates and remembers an instance of [SettingsEditState] preserved across recompositions.
 *
 * @param initialSettings Initial [AppSettings] instance used to initialize the state.
 * @return A remembered [SettingsEditState] instance.
 */
@Composable
fun rememberSettingsEditState(initialSettings: AppSettings): SettingsEditState {
    return remember { SettingsEditState(initialSettings) }
}