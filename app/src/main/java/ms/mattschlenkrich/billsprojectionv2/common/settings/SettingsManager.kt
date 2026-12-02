package ms.mattschlenkrich.billsprojectionv2.common.settings

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import ms.mattschlenkrich.billsprojectionv2.common.functions.NumberFunctions
import java.io.File

private const val TAG = "SettingsManager"

class SettingsManager(context: Context) {
    private val appContext = context.applicationContext ?: context
    private val fileName = "settings.json"
    private val backupFileName = "settings.json.bak"
    private val gson = Gson()

    companion object {
        @Volatile
        private var cachedSettings: AppSettings? = null
        private val lock = Any()
    }

    fun getSettings(): AppSettings {
        synchronized(lock) {
            cachedSettings?.let { return it }

            if (appContext.javaClass.name.contains("BridgeContext")) {
                val previewSettings = AppSettings(deviceId = 1L)
                cachedSettings = previewSettings
                return previewSettings
            }

            val settingsFromFile = readSettingsFromDisk()
            if (settingsFromFile != null) {
                cachedSettings = settingsFromFile
                return settingsFromFile
            }

            val newSettings = AppSettings(deviceId = NumberFunctions().generateId())
            saveSettingsInternal(newSettings)
            cachedSettings = newSettings
            return newSettings
        }
    }

    fun saveSettings(settings: AppSettings) {
        synchronized(lock) {
            cachedSettings = settings
            if (appContext.javaClass.name.contains("BridgeContext")) {
                return
            }
            saveSettingsInternal(settings)
        }
    }

    private fun readSettingsFromDisk(): AppSettings? {
        val targetFile = File(appContext.filesDir, fileName)
        val backupFile = File(appContext.filesDir, backupFileName)

        var settings = tryReadFromFile(targetFile)

        if (settings == null && backupFile.exists()) {
            Log.w(
                TAG,
                "Main settings.json failed or missing, attempting restore from settings.json.bak"
            )
            settings = tryReadFromFile(backupFile)
            if (settings != null) {
                try {
                    backupFile.copyTo(targetFile, overwrite = true)
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to restore targetFile from backupFile", e)
                }
            }
        }

        if (settings != null) {
            var updated = settings
            var needsSave = false

            if (updated.fontSize == null) {
                updated = updated.copy(fontSize = "medium")
                needsSave = true
            }
            if (updated.themeMode == null) {
                updated = updated.copy(themeMode = "system")
                needsSave = true
            }
            if (updated.columnPreference == null) {
                updated = updated.copy(columnPreference = "medium")
                needsSave = true
            }
            if (updated.listDensityPreference == null) {
                updated = updated.copy(listDensityPreference = "medium")
                needsSave = true
            }

            if (needsSave) {
                saveSettingsInternal(updated)
            }
            return updated
        }
        return null
    }

    private fun tryReadFromFile(file: File): AppSettings? {
        if (!file.exists() || file.length() == 0L) return null
        return try {
            val jsonText = file.readText(Charsets.UTF_8)
            gson.fromJson(jsonText, AppSettings::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse settings from ${file.name}", e)
            null
        }
    }

    private fun saveSettingsInternal(settings: AppSettings) {
        val json = gson.toJson(settings)
        val targetFile = File(appContext.filesDir, fileName)
        val backupFile = File(appContext.filesDir, backupFileName)
        val tempFile = File(appContext.filesDir, "$fileName.tmp")

        try {
            if (targetFile.exists() && targetFile.length() > 0) {
                try {
                    targetFile.copyTo(backupFile, overwrite = true)
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to copy settings to backup file", e)
                }
            }

            tempFile.writeText(json, Charsets.UTF_8)

            if (tempFile.exists() && tempFile.length() > 0) {
                if (targetFile.exists()) {
                    targetFile.delete()
                }
                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save settings", e)
            try {
                targetFile.writeText(json, Charsets.UTF_8)
            } catch (_: Exception) {
            }
        }
    }
}