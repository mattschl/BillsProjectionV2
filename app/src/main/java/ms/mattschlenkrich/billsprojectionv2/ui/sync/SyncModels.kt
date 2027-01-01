package ms.mattschlenkrich.billsprojectionv2.ui.sync

/**
 * Data class representing metadata for a record sync conflict between local and Google Drive data.
 *
 * @property tableName The name of the database table where the conflict occurred.
 * @property name Display name of the conflicting item or record.
 * @property localId Primary key ID of the local database record.
 * @property localTime Update timestamp string of the local record.
 * @property driveId Primary key ID of the Google Drive backup record.
 * @property driveTime Update timestamp string of the Google Drive record.
 * @property messageResId Optional string resource ID for custom conflict description messages.
 */
data class ConflictInfo(
    val tableName: String,
    val name: String,
    val localId: Long,
    val localTime: String,
    val driveId: Long,
    val driveTime: String,
    val messageResId: Int? = null,
)

/**
 * Enum defining the resolution options for database sync conflicts.
 */
enum class ConflictChoice {
    /** Retain the local device record and adjust the Drive record name. */
    KEEP_LOCAL,

    /** Overwrite the local record with the record from Google Drive. */
    KEEP_DRIVE,
}

/**
 * Data class holding basic metadata for a Google Drive backup file.
 *
 * @property id The unique file ID on Google Drive.
 * @property name The name of the file on Google Drive.
 */
data class DriveFileMeta(
    val id: String,
    val name: String,
)