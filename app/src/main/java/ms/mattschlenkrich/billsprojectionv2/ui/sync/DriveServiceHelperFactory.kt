package ms.mattschlenkrich.billsprojectionv2.ui.sync

import android.accounts.Account
import android.content.Context
import android.util.Log
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.HttpTransport
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.JsonFactory
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.settings.SettingsManager

private const val TAG = "DriveServiceHelperFactory"

/**
 * Factory object responsible for creating authenticated [DriveServiceHelper] instances.
 *
 * Configures OAuth 2.0 credentials scoped to [DriveScopes.DRIVE_APPDATA] for Google Drive integration.
 */
object DriveServiceHelperFactory {
    private val DRIVE_SCOPES = listOf(DriveScopes.DRIVE_APPDATA)
    private val HTTP_TRANSPORT: HttpTransport = NetHttpTransport()
    private val JSON_FACTORY: JsonFactory = GsonFactory.getDefaultInstance()

    /**
     * Constructs a [DriveServiceHelper] for the specified or saved Google account email address.
     *
     * @param context Application [Context] used to load settings and build Google credentials.
     * @param email Optional Google account email address; defaults to stored `driveAccount` setting if null.
     * @return An authenticated [DriveServiceHelper] instance, or `null` if no account email is set or initialization fails.
     */
    fun create(context: Context, email: String? = null): DriveServiceHelper? {
        val accountEmail = email ?: SettingsManager(context).getSettings().driveAccount
        if (accountEmail.isNullOrBlank()) {
            Log.w(TAG, "No Google account email provided or stored in settings.")
            return null
        }
        return try {
            val account = Account(accountEmail, "com.google")
            val credential = GoogleAccountCredential.usingOAuth2(context, DRIVE_SCOPES)
            credential.selectedAccount = account
            val googleDriveService = Drive.Builder(HTTP_TRANSPORT, JSON_FACTORY, credential)
                .setApplicationName(context.getString(R.string.app_name))
                .build()
            DriveServiceHelper(googleDriveService)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create DriveServiceHelper for $accountEmail", e)
            null
        }
    }
}