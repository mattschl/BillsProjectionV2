package ms.mattschlenkrich.billsprojectionv2.ui.sync

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

sealed class SyncResult {
    data class Success(val message: String) : SyncResult()
    data class Error(val message: String, val exception: Exception? = null) : SyncResult()
}

object SyncStateHolder {
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _progressMessage = MutableStateFlow<String?>(null)
    val progressMessage: StateFlow<String?> = _progressMessage.asStateFlow()

    private val _docContent = MutableStateFlow<String?>(null)
    val docContent: StateFlow<String?> = _docContent.asStateFlow()

    private val _syncErrors = MutableStateFlow<List<String>>(emptyList())
    val syncErrors: StateFlow<List<String>> = _syncErrors.asStateFlow()

    private val _showConflictDialog = MutableStateFlow<ConflictInfo?>(null)
    val showConflictDialog: StateFlow<ConflictInfo?> = _showConflictDialog.asStateFlow()

    private val _showTransactionWarning = MutableStateFlow(false)
    val showTransactionWarning: StateFlow<Boolean> = _showTransactionWarning.asStateFlow()

    private val _syncResultEvent = MutableSharedFlow<SyncResult>()
    val syncResultEvent: SharedFlow<SyncResult> = _syncResultEvent.asSharedFlow()

    private var applyToAllChoice: ConflictChoice? = null
    private var conflictDeferred: CompletableDeferred<ConflictChoice>? = null

    fun setSyncing(syncing: Boolean) {
        _isSyncing.value = syncing
        if (syncing) {
            applyToAllChoice = null
            _syncErrors.value = emptyList()
            _showTransactionWarning.value = false
        }
    }

    fun updateProgress(message: String?) {
        _progressMessage.value = message
    }

    fun setDocContent(content: String) {
        _docContent.value = content
    }

    fun addSyncError(error: String) {
        _syncErrors.value = _syncErrors.value + error
    }

    fun setTransactionWarning(show: Boolean) {
        _showTransactionWarning.value = show
    }

    suspend fun emitResult(result: SyncResult) {
        _syncResultEvent.emit(result)
    }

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

    fun onConflictChoice(choice: ConflictChoice, applyToAll: Boolean) {
        if (applyToAll) {
            applyToAllChoice = choice
        }
        conflictDeferred?.complete(choice)
        _showConflictDialog.value = null
    }
}