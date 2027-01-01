package ms.mattschlenkrich.billsprojectionv2.ui.sync

import android.app.Application
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ms.mattschlenkrich.billsprojectionv2.BuildConfig
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.functions.DateFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.NumberFunctions
import ms.mattschlenkrich.billsprojectionv2.dataBase.BillsDatabase
import java.io.File

private const val TAG = "SyncViewModel"

/**
 * ViewModel managing state and user actions for database synchronization, backup querying,
 * local/cloud database restoration, manual state uploading, and database repair.
 *
 * Observes reactive state flows from [SyncStateHolder] and delegates work to [SyncService] or [SyncManager].
 *
 * @param application The [Application] context instance.
 */
class SyncViewModel(application: Application) : AndroidViewModel(application) {

    var driveServiceHelper by mutableStateOf<DriveServiceHelper?>(null)
    var deviceId by mutableLongStateOf(0L)
    var progressMessage by mutableStateOf<String?>(null)
    var lastBackupTime by mutableStateOf<String?>(null)
    var availableBackups by mutableStateOf<List<DriveFileMeta>>(emptyList())
    var localBackups by mutableStateOf<List<File>>(emptyList())
    var docContent by mutableStateOf(
        "Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n\n" +
                application.getString(R.string.sync_help_text),
    )

    private val df = DateFunctions()

    private var applyToAllChoice: ConflictChoice? = null

    var isSyncing by mutableStateOf(false)
    var showConflictDialog by mutableStateOf<ConflictInfo?>(null)
    var showTransactionWarning by mutableStateOf(value = false)
    var syncErrors by mutableStateOf<List<String>>(emptyList())
    private var conflictDeferred: CompletableDeferred<ConflictChoice>? = null

    init {
        viewModelScope.launch {
            SyncStateHolder.isSyncing.collect { syncing ->
                isSyncing = syncing
            }
        }
        viewModelScope.launch {
            SyncStateHolder.progressMessage.collect { msg ->
                progressMessage = msg
            }
        }
        viewModelScope.launch {
            SyncStateHolder.docContent.collect { content ->
                if (content != null) {
                    docContent = content
                }
            }
        }
        viewModelScope.launch {
            SyncStateHolder.syncErrors.collect { errors ->
                if (errors.isNotEmpty()) {
                    syncErrors = errors
                }
            }
        }
        viewModelScope.launch {
            SyncStateHolder.showConflictDialog.collect { info ->
                showConflictDialog = info
            }
        }
        viewModelScope.launch {
            SyncStateHolder.showTransactionWarning.collect { warning ->
                if (warning) {
                    showTransactionWarning = true
                }
            }
        }
    }

    /**
     * Loads the initial document content string, including version metadata,
     * last sync timestamp for this device, and help text instructions.
     */
    fun loadInitialDocContent() {
        viewModelScope.launch(Dispatchers.IO) {
            val lastSyncUtc = try {
                val db = BillsDatabase(getApplication())
                db.getSyncHistoryDao().getLastSyncTime(deviceId)
            } catch (_: Exception) {
                null
            }

            val lastSyncDisplay = if (!lastSyncUtc.isNullOrBlank()) {
                df.getLocalDisplayTime(lastSyncUtc)
            } else {
                try {
                    getApplication<Application>().getString(R.string.text_never)
                } catch (_: Exception) {
                    "Never"
                }
            }

            val lastSyncText = try {
                getApplication<Application>().getString(
                    R.string.label_last_sync_this_device,
                    lastSyncDisplay,
                )
            } catch (_: Exception) {
                "Last sync on this device: $lastSyncDisplay"
            }

            val helpText = try {
                getApplication<Application>().getString(R.string.sync_help_text)
            } catch (_: Exception) {
                ""
            }

            withContext(Dispatchers.Main) {
                docContent =
                    "Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n" +
                            "$lastSyncText\n\n" +
                            helpText
            }
        }
    }

    /**
     * Handles the user's conflict choice selection from the conflict resolution dialog.
     *
     * @param choice The selected [ConflictChoice].
     * @param applyToAll If true, applies [choice] to all remaining conflicts during the current sync.
     */
    fun onConflictChoice(choice: ConflictChoice, applyToAll: Boolean) {
        if (applyToAll) {
            applyToAllChoice = choice
        }
        conflictDeferred?.complete(choice)
        SyncStateHolder.onConflictChoice(choice, applyToAll)
        showConflictDialog = null
    }

    /**
     * Disconnects the current Drive service helper and resets backup timestamp state.
     */
    fun disconnect() {
        driveServiceHelper = null
        lastBackupTime = null
    }

    /**
     * Queries local database stats and Google Drive file entries, updating [docContent] with the generated report.
     */
    fun queryDriveFiles() {
        progressMessage = "Querying local & cloud..."
        viewModelScope.launch {
            try {
                val helper = driveServiceHelper ?: return@launch
                val fileList = helper.queryFiles()
                val files = fileList.files ?: emptyList()

                val report = StringBuilder()

                // Add Local DB Stats
                report.append("--- Local Database Statistics ---\n")
                withContext(Dispatchers.IO) {
                    try {
                        val dbName = "bills2.db"
                        val dbPath = getApplication<Application>().getDatabasePath(dbName)
                        report.append("Path: ${dbPath.absolutePath}\n")
                        report.append("Size: ${dbPath.length()} bytes\n")

                        if (dbPath.exists()) {
                            val db = BillsDatabase(getApplication())
                            val accountCount = db.getAccountDao().getAllAccountsSync().size
                            val transCount = db.getTransactionDao().getAllTransactionsSync().size
                            val budgetCount = db.getBudgetItemDao().getAllBudgetItemsSync().size
                            report.append("- Accounts: $accountCount\n")
                            report.append("- Transactions: $transCount\n")
                            report.append("- Scheduled Items: $budgetCount\n")
                        } else {
                            report.append("- Database file does not exist!\n")
                        }
                    } catch (e: Exception) {
                        report.append("- Error reading local DB: ${e.message}\n")
                    }
                }
                report.append("\n--- Cloud Backups ---\n")

                if (files.isEmpty()) {
                    report.append("No files found on Drive.")
                } else {
                    val backups = files.asSequence()
                        .filter { it.name.startsWith("bills2_") && it.name.endsWith(".db") }
                        .sortedByDescending { it.name }
                        .toList()

                    if (backups.isNotEmpty()) {
                        val newest = backups.first()
                        val tsPart = newest.name.substringAfter("bills2_").substringBefore(".db")
                        df.parseFileTimestamp(tsPart)?.let { date ->
                            val sqliteTs = df.getDateTimeStringFromDate(date)
                            lastBackupTime = df.getLocalDisplayTime(sqliteTs)
                        }
                    }

                    files.asSequence()
                        .filter {
                            (it.name.startsWith("bills2_") && it.name.endsWith(".db")) ||
                                    it.name.endsWith("-wal") ||
                                    it.name.endsWith("-shm")
                        }
                        .sortedByDescending { it.name }
                        .forEach { file ->
                            report.append("- ${file.name} (${file.size} bytes)\n")
                        }
                }
                docContent = report.toString()
            } catch (e: Exception) {
                Log.e(TAG, "Query failed", e)
                docContent = "Query failed: ${e.message}"
            } finally {
                progressMessage = null
            }
        }
    }

    /**
     * Fetches the timestamp of the latest database backup file stored on Google Drive.
     */
    fun fetchLastBackupTime() {
        val helper = driveServiceHelper ?: return
        viewModelScope.launch {
            try {
                val fileList = helper.queryFiles()
                val lastBackup = fileList.files?.asSequence()
                    ?.filter { it.name.startsWith("bills2_") && it.name.endsWith(".db") }
                    ?.maxByOrNull { it.name }

                lastBackup?.let { file ->
                    val tsPart = file.name.substringAfter("bills2_").substringBefore(".db")
                    df.parseFileTimestamp(tsPart)?.let { date ->
                        val sqliteTs = df.getDateTimeStringFromDate(date)
                        lastBackupTime = df.getLocalDisplayTime(sqliteTs)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to fetch last backup time", e)
            }
        }
    }

    /**
     * Initiates database synchronization via [SyncService] (falling back to in-process execution if needed).
     *
     * @param onSuccess Callback invoked when synchronization completes successfully.
     * @param onError Callback invoked when synchronization encounters an error.
     */
    fun sync(onSuccess: () -> Unit, onError: (String, Exception, (() -> Unit)) -> Unit) {
        progressMessage = "Synchronizing..."
        applyToAllChoice = null
        syncErrors = emptyList()

        viewModelScope.launch {
            val resultJob = launch {
                SyncStateHolder.syncResultEvent.collect { result ->
                    when (result) {
                        is SyncResult.Success -> onSuccess()
                        is SyncResult.Error -> onError(
                            result.message,
                            result.exception ?: Exception(result.message)
                        ) { sync(onSuccess, onError) }
                    }
                }
            }

            val startedService = try {
                SyncService.startSync(getApplication())
                true
            } catch (e: Exception) {
                Log.w(
                    TAG,
                    "Could not start SyncService, falling back to in-process sync: ${e.message}"
                )
                false
            }

            if (!startedService) {
                val helper = driveServiceHelper ?: return@launch
                val manager = SyncManager(
                    application = getApplication(),
                    deviceId = deviceId,
                    driveServiceHelper = helper,
                    df = df,
                    nf = NumberFunctions(),
                    onProgressUpdate = { progressMessage = it; SyncStateHolder.updateProgress(it) },
                    onConflict = { info -> showConflictDialogWrapper(info) },
                    onTransactionWarning = { showTransactionWarning = true },
                    onSyncError = { error -> syncErrors += error },
                )

                try {
                    val result = manager.performSync()
                    docContent = result.second
                    if (result.first == "Success") {
                        onSuccess()
                    } else if (result.first == "Busy") {
                        Toast.makeText(
                            getApplication(),
                            R.string.msg_sync_in_progress,
                            Toast.LENGTH_LONG,
                        ).show()
                    }
                } catch (e: Exception) {
                    onError("Sync failed", e) { sync(onSuccess, onError) }
                } finally {
                    progressMessage = null
                    resultJob.cancel()
                }
            }
        }
    }

    /**
     * Queries Google Drive and local backup directories for available backup files.
     */
    fun fetchAvailableBackups() {
        val helper = driveServiceHelper ?: return
        progressMessage = "Listing backups..."
        viewModelScope.launch {
            try {
                val manager = SyncManager(
                    application = getApplication(),
                    deviceId = deviceId,
                    driveServiceHelper = helper,
                    df = df,
                    nf = NumberFunctions(),
                    onProgressUpdate = { progressMessage = it },
                    onConflict = { ConflictChoice.KEEP_DRIVE },
                    onTransactionWarning = { },
                    onSyncError = { }
                )
                availableBackups = manager.getAvailableBackups()
                localBackups = manager.getLocalBackups()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to fetch backups", e)
            } finally {
                progressMessage = null
            }
        }
    }

    /**
     * Restores local database records from a specified local backup [File].
     *
     * @param file The local backup [File] to restore.
     * @param onSuccess Callback invoked when local restoration succeeds.
     * @param onError Callback invoked when local restoration fails.
     */
    fun restoreLocal(file: File, onSuccess: () -> Unit, onError: (String, Exception) -> Unit) {
        progressMessage = "Restoring from local file..."
        val helper = driveServiceHelper ?: return

        val manager = SyncManager(
            application = getApplication(),
            deviceId = deviceId,
            driveServiceHelper = helper,
            df = df,
            nf = NumberFunctions(),
            onProgressUpdate = { progressMessage = it },
            onConflict = { ConflictChoice.KEEP_DRIVE },
            onTransactionWarning = { },
            onSyncError = { }
        )

        viewModelScope.launch {
            try {
                val result = manager.restoreLocal(file)
                docContent = result
                if (result.startsWith("Successfully")) {
                    onSuccess()
                }
            } catch (e: Exception) {
                onError("Restore failed", e)
            } finally {
                progressMessage = null
            }
        }
    }

    /**
     * Triggers local SQLite database metadata and structure repair.
     *
     * @param onSuccess Callback invoked when database repair completes successfully.
     */
    fun repairDatabase(onSuccess: () -> Unit) {
        val helper = driveServiceHelper ?: return
        progressMessage = "Repairing..."
        viewModelScope.launch {
            try {
                val manager = SyncManager(
                    application = getApplication(),
                    deviceId = deviceId,
                    driveServiceHelper = helper,
                    df = df,
                    nf = NumberFunctions(),
                    onProgressUpdate = { progressMessage = it },
                    onConflict = { ConflictChoice.KEEP_DRIVE },
                    onTransactionWarning = { },
                    onSyncError = { }
                )
                val result = manager.repairLocalDatabase()
                docContent = result
                if (result.contains("successfully")) {
                    onSuccess()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Repair error", e)
            } finally {
                progressMessage = null
            }
        }
    }

    /**
     * Deletes a specified cloud backup file from Google Drive.
     *
     * @param file The [DriveFileMeta] metadata of the cloud backup to delete.
     * @param onError Callback invoked when file deletion fails.
     */
    fun deleteBackup(file: DriveFileMeta, onError: (String, Exception) -> Unit) {
        val helper = driveServiceHelper ?: return
        progressMessage = "Deleting backup..."
        viewModelScope.launch {
            try {
                val manager = SyncManager(
                    application = getApplication(),
                    deviceId = deviceId,
                    driveServiceHelper = helper,
                    df = df,
                    nf = NumberFunctions(),
                    onProgressUpdate = { progressMessage = it },
                    onConflict = { ConflictChoice.KEEP_DRIVE },
                    onTransactionWarning = { },
                    onSyncError = { }
                )
                val result = manager.deleteBackup(file)
                docContent = result
                // Refresh list
                availableBackups = manager.getAvailableBackups()
            } catch (e: Exception) {
                onError("Delete failed", e)
            } finally {
                progressMessage = null
            }
        }
    }

    /**
     * Purges all cloud backups from Google Drive except those in [exceptFileNames].
     *
     * @param exceptFileNames List of cloud backup file names to keep.
     * @param onError Callback invoked when purging fails.
     */
    fun deleteOtherBackups(exceptFileNames: List<String>, onError: (String, Exception) -> Unit) {
        val helper = driveServiceHelper ?: return
        progressMessage = "Deleting other backups..."
        viewModelScope.launch {
            try {
                val manager = SyncManager(
                    application = getApplication(),
                    deviceId = deviceId,
                    driveServiceHelper = helper,
                    df = df,
                    nf = NumberFunctions(),
                    onProgressUpdate = { progressMessage = it },
                    onConflict = { ConflictChoice.KEEP_DRIVE },
                    onTransactionWarning = { },
                    onSyncError = { }
                )
                val others = availableBackups.filter { !exceptFileNames.contains(it.name) }
                others.forEach { manager.deleteBackup(it) }
                docContent = "Deleted ${others.size} other backups."
                availableBackups = manager.getAvailableBackups()
            } catch (e: Exception) {
                onError("Failed to delete some backups", e)
            } finally {
                progressMessage = null
            }
        }
    }

    /**
     * Restores database records from a specified Google Drive backup file name.
     *
     * @param fileName Name of the cloud backup file to restore.
     * @param onSuccess Callback invoked when restoration succeeds.
     * @param onError Callback invoked when restoration fails.
     */
    fun restore(fileName: String, onSuccess: () -> Unit, onError: (String, Exception) -> Unit) {
        progressMessage = "Restoring from Drive..."
        viewModelScope.launch {
            val resultJob = launch {
                SyncStateHolder.syncResultEvent.collect { result ->
                    when (result) {
                        is SyncResult.Success -> onSuccess()
                        is SyncResult.Error -> onError(
                            result.message,
                            result.exception ?: Exception(result.message)
                        )
                    }
                }
            }

            val startedService = try {
                SyncService.startRestore(getApplication(), fileName)
                true
            } catch (e: Exception) {
                Log.w(TAG, "Could not start SyncService for restore, falling back: ${e.message}")
                false
            }

            if (!startedService) {
                val helper = driveServiceHelper ?: return@launch
                val manager = SyncManager(
                    application = getApplication(),
                    deviceId = deviceId,
                    driveServiceHelper = helper,
                    df = df,
                    nf = NumberFunctions(),
                    onProgressUpdate = { progressMessage = it },
                    onConflict = { ConflictChoice.KEEP_DRIVE },
                    onTransactionWarning = { },
                    onSyncError = { }
                )

                try {
                    val result = manager.restoreSpecific(fileName)
                    docContent = result
                    if (result.startsWith("Successfully")) {
                        onSuccess()
                    }
                } catch (e: Exception) {
                    onError("Restore failed", e)
                } finally {
                    progressMessage = null
                    resultJob.cancel()
                }
            }
        }
    }

    /**
     * Downloads a list of specified cloud backup file names to the local backup directory.
     *
     * @param fileNames List of cloud backup file names to download.
     * @param onError Callback invoked when download fails.
     */
    fun downloadBackups(fileNames: List<String>, onError: (String, Exception) -> Unit) {
        val helper = driveServiceHelper ?: return
        progressMessage = "Downloading backups..."
        viewModelScope.launch {
            try {
                val manager = SyncManager(
                    application = getApplication(),
                    deviceId = deviceId,
                    driveServiceHelper = helper,
                    df = df,
                    nf = NumberFunctions(),
                    onProgressUpdate = { progressMessage = it },
                    onConflict = { ConflictChoice.KEEP_DRIVE },
                    onTransactionWarning = { },
                    onSyncError = { }
                )
                val results = StringBuilder("Download results:\n")
                fileNames.forEach { name ->
                    try {
                        val res = manager.downloadBackup(name)
                        results.append("- $res\n")
                    } catch (e: Exception) {
                        results.append("- Failed to download $name: ${e.message}\n")
                    }
                }
                docContent = results.toString()
            } catch (e: Exception) {
                onError("Failed to download backups", e)
            } finally {
                progressMessage = null
            }
        }
    }

    /**
     * Forces an immediate manual upload of current local database state to Google Drive.
     *
     * @param onSuccess Callback invoked with the success message string upon completion.
     * @param onError Callback invoked when manual upload fails.
     */
    fun uploadNow(onSuccess: (String) -> Unit, onError: (String, Exception) -> Unit) {
        progressMessage = "Uploading current database..."
        viewModelScope.launch {
            val resultJob = launch {
                SyncStateHolder.syncResultEvent.collect { result ->
                    when (result) {
                        is SyncResult.Success -> onSuccess(result.message)
                        is SyncResult.Error -> onError(
                            result.message,
                            result.exception ?: Exception(result.message)
                        )
                    }
                }
            }

            val startedService = try {
                SyncService.startUpload(getApplication())
                true
            } catch (e: Exception) {
                Log.w(TAG, "Could not start SyncService for upload, falling back: ${e.message}")
                false
            }

            if (!startedService) {
                val helper = driveServiceHelper ?: return@launch
                val manager = SyncManager(
                    application = getApplication(),
                    deviceId = deviceId,
                    driveServiceHelper = helper,
                    df = df,
                    nf = NumberFunctions(),
                    onProgressUpdate = { progressMessage = it },
                    onConflict = { ConflictChoice.KEEP_DRIVE },
                    onTransactionWarning = { },
                    onSyncError = { }
                )

                try {
                    val result = manager.manualUpload()
                    docContent = result
                    onSuccess(result)
                } catch (e: Exception) {
                    onError("Upload failed", e)
                } finally {
                    progressMessage = null
                    resultJob.cancel()
                }
            }
        }
    }

    private suspend fun showConflictDialogWrapper(info: ConflictInfo): ConflictChoice {
        applyToAllChoice?.let { return it }
        val deferred = CompletableDeferred<ConflictChoice>()
        conflictDeferred = deferred
        showConflictDialog = info
        return deferred.await()
    }
}