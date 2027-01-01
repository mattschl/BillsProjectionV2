package ms.mattschlenkrich.billsprojectionv2.ui.sync

import android.accounts.Account
import android.accounts.AccountManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.googleapis.extensions.android.gms.auth.UserRecoverableAuthIOException
import com.google.api.client.http.HttpTransport
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.JsonFactory
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.WAIT_250
import ms.mattschlenkrich.billsprojectionv2.common.functions.DateFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalDateFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalNumberFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.LocalVisualsFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.NumberFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.VisualsFunctions
import ms.mattschlenkrich.billsprojectionv2.common.settings.SettingsManager
import ms.mattschlenkrich.billsprojectionv2.common.theme.BillsProjectionTheme
import ms.mattschlenkrich.billsprojectionv2.ui.main.MainActivity
import ms.mattschlenkrich.billsprojectionv2.ui.sync.compose.SyncScreen
import java.security.SecureRandom
import kotlin.time.Duration.Companion.milliseconds

private const val TAG: String = "SyncActivity"

/**
 * Host activity for Google Drive database synchronization, backup management, and data restoration.
 *
 * Manages Google account sign-in options (Credential Manager and legacy account picker),
 * OAuth permission recovery, notification permission requests, Drive service initialization,
 * and hosts the Compose [SyncScreen] layout.
 */
class SyncActivity : ComponentActivity() {

    private val viewModel: SyncViewModel by viewModels()
    private var mCurrentAccount: Account? = null
    private var pendingAction: (() -> Unit)? = null

    private lateinit var credentialManager: CredentialManager

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Log.w(TAG, "Notification permission denied.")
        }
    }

    /**
     * Checks and requests notification permissions on Android 13+ (API 33).
     */
    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    /**
     * Initializes the activity, sets up Credential Manager, requests notification permissions,
     * attempts automatic Drive service connection if an account is saved, and renders [SyncScreen].
     *
     * @param savedInstanceState Saved activity instance bundle, if available.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        checkNotificationPermission()

        credentialManager = CredentialManager.create(this)

        val settings = SettingsManager(this).getSettings()
        viewModel.deviceId = settings.deviceId
        viewModel.loadInitialDocContent()

        lifecycleScope.launch {
            delay(WAIT_250.milliseconds) // Small delay to ensure Credential Manager is ready
            settings.driveAccount?.let {
                initializeDriveService(it)
            }
        }

        setContent {
            val settings = remember { SettingsManager(this).getSettings() }
            val fontScale = when (settings.fontSize) {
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
                        SyncScreen(
                            viewModel = viewModel,
                            onBack = {
                                if (!viewModel.isSyncing && viewModel.progressMessage == null && !SyncStateHolder.isSyncing.value) {
                                    setResult(RESULT_OK)
                                    finish()
                                }
                            },
                            onConnect = { signInWithCredentialManager() },
                            onConnectLegacy = { signInWithAccountPicker() },
                            onDisconnect = { disconnectAccount() },
                            onSync = {
                                viewModel.sync(
                                    onSuccess = {
                                        Toast.makeText(
                                            this,
                                            "Sync successful! Restarting to refresh data...",
                                            Toast.LENGTH_LONG,
                                        ).show()
                                        val intent = Intent(this, MainActivity::class.java)
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                        startActivity(intent)
                                        finish()
                                    },
                                ) { msg, e, retry ->
                                    handleError(msg, e, retry)
                                }
                            },
                            onRestore = { fileName ->
                                viewModel.restore(
                                    fileName = fileName,
                                    onSuccess = {
                                        Toast.makeText(
                                            this,
                                            "Restore successful! Restarting...",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        val intent = Intent(this, MainActivity::class.java)
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                        startActivity(intent)
                                        finish()
                                    }
                                ) { msg, e ->
                                    handleError(msg, e) { }
                                }
                            },
                            onRestoreLocal = { file ->
                                viewModel.restoreLocal(
                                    file = file,
                                    onSuccess = {
                                        Toast.makeText(
                                            this,
                                            "Local restore successful! Restarting...",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        val intent = Intent(this, MainActivity::class.java)
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                        startActivity(intent)
                                        finish()
                                    }
                                ) { msg, e ->
                                    handleError(msg, e) { }
                                }
                            },
                            onRepairLocal = {
                                viewModel.repairDatabase(
                                    onSuccess = {
                                        Toast.makeText(
                                            this,
                                            "Local database repaired! Restarting...",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        val intent = Intent(this, MainActivity::class.java)
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                        startActivity(intent)
                                        finish()
                                    }
                                )
                            },
                            onUploadNow = {
                                viewModel.uploadNow(
                                    onSuccess = { msg ->
                                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                                    },
                                    onError = { msg, e ->
                                        handleError(msg, e) { }
                                    }
                                )
                            },
                            onDeleteBackup = { meta ->
                                viewModel.deleteBackup(
                                    file = meta,
                                    onError = { msg, e ->
                                        handleError(msg, e) { }
                                    }
                                )
                            },
                            onDeleteOtherBackups = { exceptList ->
                                viewModel.deleteOtherBackups(
                                    exceptFileNames = exceptList,
                                    onError = { msg, e ->
                                        handleError(msg, e) { }
                                    }
                                )
                            },
                            onDownloadBackups = { list ->
                                viewModel.downloadBackups(
                                    fileNames = list,
                                    onError = { msg, e ->
                                        handleError(msg, e) { }
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    /**
     * Clears the current Google Drive account settings, disconnects the ViewModel, and resets state.
     */
    private fun disconnectAccount() {
        val settingsManager = SettingsManager(this)
        val settings = settingsManager.getSettings()
        settingsManager.saveSettings(settings.copy(driveAccount = null))
        viewModel.disconnect()
        mCurrentAccount = null
        Toast.makeText(this, "Disconnected from Google account", Toast.LENGTH_SHORT).show()
    }

    /**
     * Logs errors and handles user-recoverable OAuth permission requests by prompting for authorization.
     *
     * @param message Descriptive error message string.
     * @param e Exception thrown during the sync operation.
     * @param action Pending action callback to retry upon successful auth recovery.
     */
    private fun handleError(message: String, e: Exception, action: (() -> Unit)) {
        Log.e(TAG, message, e)
        if (e is UserRecoverableAuthIOException) {
            pendingAction = action
            recoverAuthLauncher.launch(e.intent)
        } else {
            val errMsg = if (e.message?.contains("verification process") == true) {
                "Access Blocked: Add your email as a 'Test User' in Google Cloud Console."
            } else {
                "$message: ${e.message}"
            }
            Toast.makeText(this, errMsg, Toast.LENGTH_LONG).show()
        }
    }

    private val recoverAuthLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            mCurrentAccount?.name?.let {
                viewModel.driveServiceHelper = null
                initializeDriveService(it)
                pendingAction?.invoke()
            }
        }
    }

    private val legacySignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val accountName = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
            accountName?.let { initializeDriveService(it) }
        }
    }

    /**
     * Initiates Google ID token sign-in using AndroidX Credential Manager.
     */
    private fun signInWithCredentialManager() {
        lifecycleScope.launch {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(filterByAuthorizedAccounts = false)
                .setServerClientId(getString(R.string.default_web_client_id))
                .setAutoSelectEnabled(autoSelectEnabled = false)
                .setNonce(generateNonce())
                .build()

            val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()

            try {
                val result = credentialManager.getCredential(this@SyncActivity, request)
                val googleIdTokenCredential =
                    GoogleIdTokenCredential.createFrom(result.credential.data)
                val email = googleIdTokenCredential.email ?: ""
                if (email.isNotBlank()) {
                    initializeDriveService(email)
                } else {
                    Log.e(TAG, "No email found in credential")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Sign-in error", e)
            } catch (noCred: NoCredentialException) {
                Log.e(TAG, "No credentials ", noCred)
            }

        }
    }

    /**
     * Launches the legacy [AccountManager] system account chooser dialog.
     */
    private fun signInWithAccountPicker() {
        val intent = AccountManager.newChooseAccountIntent(
            null, null, arrayOf("com.google"), null, null, null, null
        )
        legacySignInLauncher.launch(intent)
    }

    /**
     * Initializes the [DriveServiceHelper] with the authenticated [email] address and persists settings.
     *
     * @param email Google account email address.
     */
    private fun initializeDriveService(email: String) {
        val account = Account(email, "com.google")
        try {
            val credential = GoogleAccountCredential.usingOAuth2(this, DRIVE_SCOPES)
            credential.selectedAccount = account
            val googleDriveService = Drive.Builder(HTTP_TRANSPORT, JSON_FACTORY, credential)
                .setApplicationName(getString(R.string.app_name))
                .build()
            viewModel.driveServiceHelper = DriveServiceHelper(googleDriveService)
            mCurrentAccount = account

            // Save the successful account
            val settingsManager = SettingsManager(this)
            val settings = settingsManager.getSettings()
            if (settings.driveAccount != email) {
                settingsManager.saveSettings(settings.copy(driveAccount = email))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Drive init failed", e)
        }
    }

    /**
     * Generates a 16-byte random URL-safe base64 nonce string for Credential Manager ID token requests.
     */
    private fun generateNonce() = Base64.encodeToString(
        ByteArray(16).apply { SecureRandom().nextBytes(this) },
        Base64.URL_SAFE
    )

    companion object {
        private val DRIVE_SCOPES = listOf(DriveScopes.DRIVE_APPDATA)
        private val HTTP_TRANSPORT: HttpTransport = NetHttpTransport()
        private val JSON_FACTORY: JsonFactory = GsonFactory.getDefaultInstance()
    }
}