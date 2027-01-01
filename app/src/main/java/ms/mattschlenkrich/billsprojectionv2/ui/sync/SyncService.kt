package ms.mattschlenkrich.billsprojectionv2.ui.sync

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.functions.DateFunctions
import ms.mattschlenkrich.billsprojectionv2.common.functions.NumberFunctions
import ms.mattschlenkrich.billsprojectionv2.common.settings.SettingsManager
import ms.mattschlenkrich.billsprojectionv2.ui.main.MainActivity

private const val TAG = "SyncService"
private const val CHANNEL_ID = "sync_channel"
private const val NOTIFICATION_ID = 1001

/**
 * Android foreground service responsible for performing database synchronization,
 * manual database state uploads, and cloud backup restorations in a background coroutine scope.
 *
 * Displays ongoing status notifications during execution and posts completion notifications upon completion.
 */
class SyncService : Service() {

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_SYNC
        startForegroundServiceNotification()

        when (action) {
            ACTION_SYNC -> performSync()
            ACTION_UPLOAD -> performUpload()
            ACTION_RESTORE -> {
                val fileName = intent?.getStringExtra(EXTRA_FILE_NAME)
                if (fileName != null) performRestore(fileName)
                else stopSelf()
            }

            else -> stopSelf()
        }

        return START_NOT_STICKY
    }

    private fun startForegroundServiceNotification() {
        val notification = buildNotification("Initializing sync...")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        serviceScope.launch {
            SyncStateHolder.progressMessage.collectLatest { msg ->
                if ((msg != null) && SyncStateHolder.isSyncing.value) {
                    val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
                    nm.notify(NOTIFICATION_ID, buildNotification(msg))
                }
            }
        }
    }

    private fun cancelOngoingNotification() {
        stopForeground(STOP_FOREGROUND_REMOVE)
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(NOTIFICATION_ID)
    }

    private fun performSync() {
        if (SyncStateHolder.isSyncing.value) {
            Log.d(TAG, "Sync already in progress, skipping duplicate request.")
            return
        }

        serviceScope.launch(Dispatchers.IO) {
            SyncStateHolder.setSyncing(true)
            SyncStateHolder.updateProgress("Connecting to Google Drive...")

            val helper = DriveServiceHelperFactory.create(applicationContext)
            if (helper == null) {
                val errMsg = "Sync failed: No Google Drive account connected."
                SyncStateHolder.updateProgress(null)
                SyncStateHolder.setSyncing(false)
                SyncStateHolder.emitResult(SyncResult.Error(errMsg))
                showCompletionNotification("Sync Failed", errMsg)
                cancelOngoingNotification()
                stopSelf()
                return@launch
            }

            val df = DateFunctions()
            val nf = NumberFunctions()
            val settings = SettingsManager(applicationContext).getSettings()
            val manager = SyncManager(
                application = application,
                deviceId = settings.deviceId,
                driveServiceHelper = helper,
                df = df,
                nf = nf,
                onProgressUpdate = { msg -> SyncStateHolder.updateProgress(msg) },
                onConflict = { info -> SyncStateHolder.handleConflict(info) },
                onTransactionWarning = { SyncStateHolder.setTransactionWarning(true) },
                onSyncError = { err -> SyncStateHolder.addSyncError(err) }
            )

            try {
                val result = manager.performSync()
                SyncStateHolder.setDocContent(result.second)
                if (result.first == "Success") {
                    SyncStateHolder.emitResult(SyncResult.Success("Sync completed successfully!"))
                    showCompletionNotification("Sync Complete", "Your data has been synchronized.")
                } else {
                    SyncStateHolder.emitResult(SyncResult.Error(result.second))
                    showCompletionNotification("Sync Warning", result.second)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Sync failed in service", e)
                val errMsg = e.message ?: "Unknown sync error"
                SyncStateHolder.emitResult(SyncResult.Error(errMsg, e))
                showCompletionNotification("Sync Failed", errMsg)
            } finally {
                SyncStateHolder.updateProgress(null)
                SyncStateHolder.setSyncing(false)
                cancelOngoingNotification()
                stopSelf()
            }
        }
    }

    private fun performUpload() {
        serviceScope.launch(Dispatchers.IO) {
            SyncStateHolder.setSyncing(true)
            SyncStateHolder.updateProgress("Preparing database upload...")

            val helper = DriveServiceHelperFactory.create(applicationContext)
            if (helper == null) {
                SyncStateHolder.setSyncing(false)
                SyncStateHolder.updateProgress(null)
                cancelOngoingNotification()
                stopSelf()
                return@launch
            }

            val df = DateFunctions()
            val nf = NumberFunctions()
            val settings = SettingsManager(applicationContext).getSettings()
            val manager = SyncManager(
                application = application,
                deviceId = settings.deviceId,
                driveServiceHelper = helper,
                df = df,
                nf = nf,
                onProgressUpdate = { msg -> SyncStateHolder.updateProgress(msg) },
                onConflict = { ConflictChoice.KEEP_DRIVE },
                onTransactionWarning = { },
                onSyncError = { }
            )

            try {
                val result = manager.manualUpload()
                SyncStateHolder.setDocContent(result)
                SyncStateHolder.emitResult(SyncResult.Success(result))
                showCompletionNotification(
                    "Upload Complete",
                    "Database backup uploaded successfully."
                )
            } catch (e: Exception) {
                Log.e(TAG, "Upload failed in service", e)
                val errMsg = e.message ?: "Upload failed"
                SyncStateHolder.emitResult(SyncResult.Error(errMsg, e))
                showCompletionNotification("Upload Failed", errMsg)
            } finally {
                SyncStateHolder.updateProgress(null)
                SyncStateHolder.setSyncing(false)
                cancelOngoingNotification()
                stopSelf()
            }
        }
    }

    private fun performRestore(fileName: String) {
        serviceScope.launch(Dispatchers.IO) {
            SyncStateHolder.setSyncing(true)
            SyncStateHolder.updateProgress("Downloading backup for restore...")

            val helper = DriveServiceHelperFactory.create(applicationContext)
            if (helper == null) {
                SyncStateHolder.setSyncing(false)
                SyncStateHolder.updateProgress(null)
                cancelOngoingNotification()
                stopSelf()
                return@launch
            }

            val df = DateFunctions()
            val nf = NumberFunctions()
            val settings = SettingsManager(applicationContext).getSettings()
            val manager = SyncManager(
                application = application,
                deviceId = settings.deviceId,
                driveServiceHelper = helper,
                df = df,
                nf = nf,
                onProgressUpdate = { msg -> SyncStateHolder.updateProgress(msg) },
                onConflict = { ConflictChoice.KEEP_DRIVE },
                onTransactionWarning = { },
                onSyncError = { }
            )

            try {
                val result = manager.restoreSpecific(fileName)
                SyncStateHolder.setDocContent(result)
                SyncStateHolder.emitResult(SyncResult.Success(result))
                showCompletionNotification("Restore Complete", "Data successfully restored.")
            } catch (e: Exception) {
                Log.e(TAG, "Restore failed in service", e)
                val errMsg = e.message ?: "Restore failed"
                SyncStateHolder.emitResult(SyncResult.Error(errMsg, e))
                showCompletionNotification("Restore Failed", errMsg)
            } finally {
                SyncStateHolder.updateProgress(null)
                SyncStateHolder.setSyncing(false)
                cancelOngoingNotification()
                stopSelf()
            }
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Data Sync",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows status while synchronizing data with Google Drive"
        }
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(channel)
    }

    private fun buildNotification(text: String): Notification {
        val intent = Intent(this, SyncActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Syncing Data...")
            .setContentText(text)
            .setSmallIcon(R.mipmap.ic_bills_projection_round)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun showCompletionNotification(title: String, text: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_CANCEL_NOTIFICATIONS, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(R.mipmap.ic_bills_projection_round)
            .setOngoing(false)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID + 1, notification)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
    }

    companion object {
        /** Intent action string to initiate background synchronization. */
        const val ACTION_SYNC = "ms.mattschlenkrich.billsprojectionv2.ACTION_SYNC"

        /** Intent action string to initiate background database upload. */
        const val ACTION_UPLOAD = "ms.mattschlenkrich.billsprojectionv2.ACTION_UPLOAD"

        /** Intent action string to initiate background cloud backup restoration. */
        const val ACTION_RESTORE = "ms.mattschlenkrich.billsprojectionv2.ACTION_RESTORE"

        /** Extra key for backup file name parameter. */
        const val EXTRA_FILE_NAME = "extra_file_name"

        /** Extra key indicating that pending notifications should be cancelled. */
        const val EXTRA_CANCEL_NOTIFICATIONS = "extra_cancel_notifications"

        /**
         * Cancels ongoing and completion notifications posted by [SyncService].
         *
         * @param context Application context.
         */
        fun cancelNotifications(context: Context) {
            val nm = context.getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            nm.cancel(NOTIFICATION_ID)
            nm.cancel(NOTIFICATION_ID + 1)
        }

        /**
         * Helper method to start [SyncService] in the foreground for full database synchronization.
         *
         * @param context Application context.
         */
        fun startSync(context: Context) {
            val intent = Intent(context, SyncService::class.java).apply {
                action = ACTION_SYNC
            }
            startServiceIntent(context, intent)
        }

        /**
         * Helper method to start [SyncService] in the foreground for manual database state upload.
         *
         * @param context Application context.
         */
        fun startUpload(context: Context) {
            val intent = Intent(context, SyncService::class.java).apply {
                action = ACTION_UPLOAD
            }
            startServiceIntent(context, intent)
        }

        /**
         * Helper method to start [SyncService] in the foreground for restoring a specific cloud backup.
         *
         * @param context Application context.
         * @param fileName The name of the cloud backup file to restore.
         */
        fun startRestore(context: Context, fileName: String) {
            val intent = Intent(context, SyncService::class.java).apply {
                action = ACTION_RESTORE
                putExtra(EXTRA_FILE_NAME, fileName)
            }
            startServiceIntent(context, intent)
        }

        private fun startServiceIntent(context: Context, intent: Intent) {
            context.startForegroundService(intent)
        }
    }
}