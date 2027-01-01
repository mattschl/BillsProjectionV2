package ms.mattschlenkrich.billsprojectionv2.ui.sync

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withTimeoutOrNull
import ms.mattschlenkrich.billsprojectionv2.ui.sync.SyncStateHolder.applyToAllChoice
import ms.mattschlenkrich.billsprojectionv2.ui.sync.compose.SyncScreen
import kotlin.time.Duration.Companion.milliseconds

/**
 * Sealed class representing the result of a database synchronization, upload, or restore operation.
 */
sealed class SyncResult {
    /**
     * Successful operation result.
     *
     * @property message Descriptive success message.
     */
    data class Success(val message: String) : SyncResult()

    /**
     * Failed operation result.
     *
     * @property message Error message describing the failure.
     * @property exception Optional underlying exception thrown during the operation.
     */
    data class Error(val message: String, val exception: Exception? = null) : SyncResult()
}

/**
 * Singleton state holder coordinating reactive state flows between [SyncService], [SyncViewModel], and [SyncScreen].
 *
 * Exposes observable [StateFlow] and [SharedFlow] instances for sync status, progress messages,
 * report text, conflict dialog prompts, transaction warnings, sync errors, and operation completion events.
 */
object SyncStateHolder {
    private val _isSyncing = MutableStateFlow(false)

    /** Observable state indicating whether a sync operation is actively running. */
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _progressMessage = MutableStateFlow<String?>(null)

    /** Observable state containing the current progress message string, or null if idle. */
    val progressMessage: StateFlow<String?> = _progressMessage.asStateFlow()

    private val _docContent = MutableStateFlow<String?>(null)

    /** Observable state holding the latest formatted sync report document content. */
    val docContent: StateFlow<String?> = _docContent.asStateFlow()

    private val _syncErrors = MutableStateFlow<List<String>>(emptyList())

    /** Observable state containing a list of non-fatal sync error message strings. */
    val syncErrors: StateFlow<List<String>> = _syncErrors.asStateFlow()

    private val _showConflictDialog = MutableStateFlow<ConflictInfo?>(null)

    /** Observable state holding conflict metadata for displaying the UI conflict resolution dialog. */
    val showConflictDialog: StateFlow<ConflictInfo?> = _showConflictDialog.asStateFlow()

    private val _showTransactionWarning = MutableStateFlow(false)

    /** Observable state indicating if newly synchronized transactions require a user warning. */
    val showTransactionWarning: StateFlow<Boolean> = _showTransactionWarning.asStateFlow()

    private val _syncResultEvent = MutableSharedFlow<SyncResult>()

    /** Shared flow emitting one-time [SyncResult] completion events. */
    val syncResultEvent: SharedFlow<SyncResult> = _syncResultEvent.asSharedFlow()

    private var applyToAllChoice: ConflictChoice? = null
    private var conflictDeferred: CompletableDeferred<ConflictChoice>? = null

    /**
     * Sets the active sync execution state and resets per-sync error and conflict states.
     *
     * @param syncing True if a sync task is starting; false when finished.
     */
    fun setSyncing(syncing: Boolean) {
        _isSyncing.value = syncing
        if (syncing) {
            applyToAllChoice = null
            _syncErrors.value = emptyList()
            _showTransactionWarning.value = false
        }
    }

    /**
     * Updates the current sync progress message text.
     *
     * @param message Descriptive progress message, or null to clear.
     */
    fun updateProgress(message: String?) {
        _progressMessage.value = message
    }

    /**
     * Updates the formatted document content string.
     *
     * @param content Report summary content string.
     */
    fun setDocContent(content: String) {
        _docContent.value = content
    }

    /**
     * Appends a non-fatal error message string to the sync errors list.
     *
     * @param error Error message string to append.
     */
    fun addSyncError(error: String) {
        _syncErrors.value += error
    }

    /**
     * Sets whether the transaction merge warning dialog should be shown.
     *
     * @param show True to display the transaction warning dialog.
     */
    fun setTransactionWarning(show: Boolean) {
        _showTransactionWarning.value = show
    }

    /**
     * Emits a one-time [SyncResult] event.
     *
     * @param result The [SyncResult] event to emit.
     */
    suspend fun emitResult(result: SyncResult) {
        _syncResultEvent.emit(result)
    }

    /**
     * Suspends execution to request user resolution for a data conflict via [ConflictInfo].
     *
     * Automatically returns [applyToAllChoice] if previously selected, or falls back to [ConflictChoice.KEEP_DRIVE]
     * if the user does not respond within the 30-second timeout window.
     *
     * @param info Metadata detailing the conflicting records.
     * @return The selected or fallback [ConflictChoice].
     */
    suspend fun handleConflict(info: ConflictInfo): ConflictChoice {
        applyToAllChoice?.let { return it }
        val deferred = CompletableDeferred<ConflictChoice>()
        conflictDeferred = deferred
        _showConflictDialog.value = info

        val choice = withTimeoutOrNull(30_000.milliseconds) {
            deferred.await()
        } ?: ConflictChoice.KEEP_DRIVE

        _showConflictDialog.value = null
        return choice
    }

    /**
     * Called by the UI when the user selects a [ConflictChoice] in the conflict resolution dialog.
     *
     * @param choice The [ConflictChoice] selected by the user.
     * @param applyToAll If true, caches [choice] for all subsequent conflicts during the current sync.
     */
    fun onConflictChoice(choice: ConflictChoice, applyToAll: Boolean) {
        if (applyToAll) {
            applyToAllChoice = choice
        }
        conflictDeferred?.complete(choice)
        _showConflictDialog.value = null
    }
}