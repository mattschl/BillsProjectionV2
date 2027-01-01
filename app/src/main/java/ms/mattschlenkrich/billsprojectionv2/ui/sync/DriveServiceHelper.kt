package ms.mattschlenkrich.billsprojectionv2.ui.sync

import com.google.api.client.http.FileContent
import com.google.api.services.drive.Drive
import com.google.api.services.drive.model.FileList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Collections
import com.google.api.services.drive.model.File as DriveFile

/**
 * A helper class managing asynchronous read/write and query operations on Google Drive files
 * within the app-specific `appDataFolder` using the Google Drive REST API.
 *
 * @param mDriveService The authenticated Google Drive API [Drive] client instance.
 */
class DriveServiceHelper(private val mDriveService: Drive) {

    /**
     * Uploads a local file to Google Drive's app-specific (`appDataFolder`) hidden storage.
     *
     * @param localFile The local [File] to upload.
     * @param mimeType The MIME content type string (e.g. "application/vnd.sqlite3" or "text/plain").
     * @param driveFileName The destination file name on Google Drive.
     * @return The unique string ID assigned to the created file on Google Drive.
     * @throws IOException If the Drive API returns a null result or an upload error occurs.
     */
    suspend fun uploadFile(
        localFile: File,
        mimeType: String,
        driveFileName: String,
    ): String = withContext(Dispatchers.IO) {
        val metadata = DriveFile()
            .setName(driveFileName)
            .setMimeType(mimeType)
            .setParents(Collections.singletonList("appDataFolder"))

        val mediaContent = FileContent(mimeType, localFile)

        val googleFile = mDriveService.files().create(metadata, mediaContent)
            .set("spaces", "appDataFolder")
            .setFields("id")
            .execute() ?: throw IOException("Null result when uploading file.")

        googleFile.id
    }

    /**
     * Searches for a matching file name within a pre-fetched [FileList].
     *
     * @param fileName The name of the file to find.
     * @param fileList The [FileList] returned from a previous Drive query.
     * @return The file ID if found, or `null` if no match exists in the list.
     */
    fun findFileIdInList(fileName: String, fileList: FileList): String? {
        return fileList.files?.find { it.name == fileName }?.id
    }

    /**
     * Queries Google Drive `appDataFolder` to find a file ID by file name.
     *
     * @param fileName The target file name to search for.
     * @return The file ID if found on Drive, or `null` if no matching file exists.
     */
    suspend fun findFileIdByName(fileName: String): String? =
        withContext(Dispatchers.IO) {
            val query = "name = '$fileName' and 'appDataFolder' in parents and trashed = false"

            val result = mDriveService.files().list()
                .setQ(query)
                .setSpaces("appDataFolder")
                .setFields("files(id, name)")
                .execute()

            val files = result.files
            if (files.isNullOrEmpty()) null else files[0].id
        }

    /**
     * Downloads a file from Google Drive to a local [targetFile].
     * Can optionally use a pre-fetched [fileList] to avoid an extra network lookup.
     *
     * @param fileName The name of the file on Drive to download.
     * @param targetFile The local destination [File] where contents will be saved.
     * @param fileList Optional pre-fetched [FileList] to resolve the file ID locally.
     * @throws IOException If the target file is not found on Drive or download fails.
     */
    suspend fun downloadBinaryFile(fileName: String, targetFile: File, fileList: FileList? = null) =
        withContext(Dispatchers.IO) {
            val fileId = if (fileList != null) {
                findFileIdInList(fileName, fileList)
            } else {
                findFileIdByName(fileName)
            } ?: throw IOException("File not found on Drive: $fileName")

            FileOutputStream(targetFile).use { outputStream ->
                mDriveService.files().get(fileId).executeMediaAndDownloadTo(outputStream)
            }
        }

    /**
     * Deletes a file from Google Drive by its file ID.
     *
     * @param fileId The unique ID of the file to delete.
     * @return `null` upon successful execution.
     */
    suspend fun deleteFile(fileId: String): Void? = withContext(Dispatchers.IO) {
        mDriveService.files().delete(fileId).execute()
    }

    /**
     * Queries Google Drive to return a list of non-trashed files stored in `appDataFolder`.
     * Requests `id`, `name`, `modifiedTime`, and `size` metadata fields for each entry.
     *
     * @return A [FileList] containing metadata for files in the appDataFolder.
     */
    suspend fun queryFiles(): FileList = withContext(Dispatchers.IO) {
        val listRequest = mDriveService.files().list()
            .setSpaces("appDataFolder")
            .setQ("'appDataFolder' in parents and trashed = false")
            .setFields("files(id, name, modifiedTime, size)")

        listRequest.execute()
    }
}