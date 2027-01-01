package ms.mattschlenkrich.billsprojectionv2.ui.sync

import android.database.sqlite.SQLiteDatabase
import android.util.Log
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.PREDICTION_UPDATE_ID
import ms.mattschlenkrich.billsprojectionv2.common.PUH_DEVICE_ID
import ms.mattschlenkrich.billsprojectionv2.common.PUH_LAST_PREDICTION_DATE
import ms.mattschlenkrich.billsprojectionv2.common.PUH_PREDICTION_LENGTH
import ms.mattschlenkrich.billsprojectionv2.common.PUH_TIME
import ms.mattschlenkrich.billsprojectionv2.common.TABLE_ACCOUNTS
import ms.mattschlenkrich.billsprojectionv2.common.TABLE_ACCOUNT_TYPES
import ms.mattschlenkrich.billsprojectionv2.common.TABLE_BUDGET_ITEMS
import ms.mattschlenkrich.billsprojectionv2.common.TABLE_BUDGET_RULES
import ms.mattschlenkrich.billsprojectionv2.common.TABLE_PREDICTION_UPDATE_HISTORY
import ms.mattschlenkrich.billsprojectionv2.common.TABLE_SYNC_HISTORY
import ms.mattschlenkrich.billsprojectionv2.common.TABLE_TRANSACTION
import ms.mattschlenkrich.billsprojectionv2.common.functions.DateFunctions
import ms.mattschlenkrich.billsprojectionv2.dataBase.BillsDatabase
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.Account
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.AccountType
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetItem.BudgetItem
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetItem.PredictionUpdateHistory
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.budgetRule.BudgetRule
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.sync.SyncHistory
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.transactions.Transactions
import java.time.LocalDate
import kotlin.math.abs

private const val TAG = "DatabaseSyncHelper"

/**
 * Helper class managing database synchronization between local Room database tables
 * and an external SQLite backup database file (e.g. from Google Drive).
 *
 * Provides generic table merge logic ([syncTable]) with timestamp comparison, conflict detection,
 * and specific table synchronizers for Account Types, Accounts, Budget Rules, Transactions, Budget Items,
 * Sync History, and Prediction Update History.
 *
 * @param appDb The active local [BillsDatabase] instance.
 * @param df [DateFunctions] utility instance for date parsing and formatting.
 * @param onConflict Suspend callback invoked when a data conflict arises requiring user resolution.
 * @param onSyncError Callback invoked when a recoverable error occurs during record processing.
 * @param isRestore True if performing a complete database restore; false for incremental synchronization.
 */
class DatabaseSyncHelper(
    private val appDb: BillsDatabase,
    private val df: DateFunctions,
    private val onConflict: suspend (ConflictInfo) -> ConflictChoice,
    private val onSyncError: (String) -> Unit,
    private val isRestore: Boolean = false,
) {

    /**
     * Safely reads a string value from an SQLite [cursor] column without throwing exceptions on null or missing columns.
     *
     * @param cursor The active database cursor.
     * @param columnName The name of the column to extract.
     * @return The string value of the column, or an empty string if null or missing.
     */
    private fun getStringSafe(cursor: android.database.Cursor, columnName: String): String {
        return try {
            val index = cursor.getColumnIndexOrThrow(columnName)
            if (cursor.isNull(index)) "" else cursor.getString(index)
        } catch (_: Exception) {
            ""
        }
    }

    /**
     * Generic table synchronization routine comparing external [backupDb] table records with local database state.
     *
     * Iterates over external cursor records, maps them to model items, compares timestamps against existing local records,
     * resolves naming/duplicate conflicts via [onConflict], and performs inserts or updates.
     *
     * @param T The model item data type.
     * @param backupDb External SQLite database container being synced from.
     * @param tableName Name of the database table to synchronize.
     * @param mapCursorToItem Function mapping SQLite cursor columns to model item [T].
     * @param getExistingLocalMap Optional lambda returning a map of existing local items for bulk lookup performance.
     * @param getItemKey Lambda extracting unique key for item matching.
     * @param getExistingById Lambda attempting to find an existing local item by primary ID.
     * @param getExistingByName Optional lambda attempting to find an existing local item by name.
     * @param getUpdateTime Lambda extracting update timestamp string from item [T].
     * @param getName Optional lambda extracting display name from item [T].
     * @param getId Optional lambda extracting primary ID from item [T].
     * @param insert Suspend lambda executing local database insertion.
     * @param update Suspend lambda executing local database update.
     * @param rename Optional suspend lambda renaming existing local items on conflict.
     * @param copyWithName Optional lambda creating a copy of item [T] with an updated name.
     * @return A [Pair] containing count of (inserts, updates).
     */
    suspend fun <T> syncTable(
        backupDb: SQLiteDatabase,
        tableName: String,
        mapCursorToItem: (android.database.Cursor) -> T,
        getExistingLocalMap: (suspend () -> Map<String, T>)? = null,
        getItemKey: (T) -> String,
        getExistingById: suspend (T) -> T?,
        getExistingByName: (suspend (T) -> T?)? = null,
        getUpdateTime: (T) -> String,
        getName: ((T) -> String)? = null,
        getId: ((T) -> Long)? = null,
        insert: suspend (T) -> Unit,
        update: suspend (T) -> Unit,
        rename: (suspend (Long, String, String) -> Unit)? = null,
        copyWithName: ((T, String) -> T)? = null,
    ): Pair<Int, Int> {
        var inserts = 0
        var updates = 0
        val localMap = getExistingLocalMap?.invoke() ?: emptyMap()

        Log.d(TAG, "Syncing table: $tableName")

        backupDb.query(tableName, null, null, null, null, null, null).use { cursor ->
            while (cursor.moveToNext()) {
                val backupItem = try {
                    mapCursorToItem(cursor)
                } catch (e: Exception) {
                    Log.e(TAG, "Error mapping cursor to item in $tableName", e)
                    onSyncError("Skipped a record in $tableName due to data error: ${e.message}")
                    continue
                }
                val existingById =
                    localMap[getItemKey(backupItem)] ?: getExistingById(backupItem)
                val backupTime = getUpdateTime(backupItem)

                if (existingById == null) {
                    val existingByName =
                        if (isRestore) null else getExistingByName?.invoke(backupItem)
                    if ((existingByName != null) && (getName != null) && (getId != null) && (rename != null)) {
                        val localName = getName(existingByName)
                        val localId = getId(existingByName)
                        val localTime = getUpdateTime(existingByName)

                        val choice = onConflict(
                            ConflictInfo(
                                tableName,
                                localName,
                                localId,
                                localTime,
                                getId(backupItem),
                                backupTime,
                            ),
                        )

                        when (choice) {
                            ConflictChoice.KEEP_LOCAL -> {
                                val newBackupName =
                                    "${getName(backupItem)}_DRIVE_${getId(backupItem)}"
                                val renamedItem =
                                    copyWithName?.invoke(backupItem, newBackupName)
                                        ?: backupItem
                                insert(renamedItem)
                                inserts++
                            }

                            ConflictChoice.KEEP_DRIVE -> {
                                val newLocalName = "${localName}_LOCAL_$localId"
                                rename(localId, newLocalName, df.getCurrentTimeAsString())
                                insert(backupItem)
                                inserts++
                            }
                        }
                    } else {
                        insert(backupItem)
                        inserts++
                    }
                } else {
                    val localTime = getUpdateTime(existingById)
                    if (isRestore || (backupTime > localTime)) {
                        update(backupItem)
                        updates++
                    }
                }
            }
        }
        try {
            appDb.openHelper.writableDatabase.query("PRAGMA checkpoint(FULL)").close()
        } catch (_: Exception) {
            Log.e(TAG, "Checkpoint failed for $tableName")
        }
        return Pair(inserts, updates)
    }

    /**
     * Synchronizes account types ([TABLE_ACCOUNT_TYPES]) from external database to local database.
     *
     * @param backupDb External backup SQLite database.
     * @return A [Pair] containing (inserts, updates) count.
     */
    suspend fun syncAccountTypes(backupDb: SQLiteDatabase): Pair<Int, Int> {
        return syncTable(
            backupDb = backupDb,
            tableName = TABLE_ACCOUNT_TYPES,
            mapCursorToItem = { cursor ->
                AccountType(
                    typeId = cursor.getLong(cursor.getColumnIndexOrThrow("typeId")),
                    accountType = getStringSafe(cursor, "accountType"),
                    keepTotals = cursor.getInt(cursor.getColumnIndexOrThrow("keepTotals")) != 0,
                    isAsset = cursor.getInt(cursor.getColumnIndexOrThrow("isAsset")) != 0,
                    tallyOwing = cursor.getInt(cursor.getColumnIndexOrThrow("tallyOwing")) != 0,
                    keepMileage = cursor.getInt(cursor.getColumnIndexOrThrow("keepMileage")) != 0,
                    allowPending = cursor.getInt(cursor.getColumnIndexOrThrow("allowPending")) != 0,
                    displayAsAsset = cursor.getInt(cursor.getColumnIndexOrThrow("displayAsAsset")) != 0,
                    acctIsDeleted = cursor.getInt(cursor.getColumnIndexOrThrow("acctIsDeleted")) != 0,
                    acctUpdateTime = getStringSafe(cursor, "acctUpdateTime")
                )
            },
            getItemKey = { it.typeId.toString() },
            getExistingById = {
                appDb.getAccountTypesDao().findAccountType(it.typeId).firstOrNull()
            },
            getExistingByName = {
                appDb.getAccountTypesDao().findAccountTypeByName(it.accountType)
            },
            getUpdateTime = { it.acctUpdateTime },
            getName = { it.accountType },
            getId = { it.typeId },
            insert = { appDb.getAccountTypesDao().insertAccountType(it) },
            update = { appDb.getAccountTypesDao().updateAccountType(it) },
            rename = { id, name, time ->
                appDb.getAccountTypesDao().renameAccountType(id, name, time)
            },
        ) { item, name -> item.copy(accountType = name) }
    }

    /**
     * Synchronizes accounts ([TABLE_ACCOUNTS]) from external database to local database.
     *
     * @param backupDb External backup SQLite database.
     * @return A [Pair] containing (inserts, updates) count.
     */
    suspend fun syncAccounts(backupDb: SQLiteDatabase): Pair<Int, Int> {
        return syncTable(
            backupDb = backupDb,
            tableName = TABLE_ACCOUNTS,
            mapCursorToItem = { cursor ->
                Account(
                    accountId = cursor.getLong(cursor.getColumnIndexOrThrow("accountId")),
                    accountName = getStringSafe(cursor, "accountName"),
                    accountNumber = getStringSafe(cursor, "accountNumber"),
                    accountTypeId = cursor.getLong(cursor.getColumnIndexOrThrow("accountTypeId")),
                    accBudgetedAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("accBudgetedAmount")),
                    accountBalance = cursor.getDouble(cursor.getColumnIndexOrThrow("accountBalance")),
                    accountOwing = cursor.getDouble(cursor.getColumnIndexOrThrow("accountOwing")),
                    accountCreditLimit = cursor.getDouble(cursor.getColumnIndexOrThrow("accountCreditLimit")),
                    accIsDeleted = cursor.getInt(cursor.getColumnIndexOrThrow("accIsDeleted")) != 0,
                    accUpdateTime = getStringSafe(cursor, "accUpdateTime")
                )
            },
            getItemKey = { it.accountId.toString() },
            getExistingById = { appDb.getAccountDao().findAccount(it.accountId).firstOrNull() },
            getExistingByName = { appDb.getAccountDao().findAccountByName(it.accountName) },
            getUpdateTime = { it.accUpdateTime },
            getName = { it.accountName },
            getId = { it.accountId },
            insert = { appDb.getAccountDao().insertAccount(it) },
            update = { appDb.getAccountDao().updateAccount(it) },
            rename = { id, name, time ->
                appDb.getAccountDao().renameAccount(id, name, time)
            },
        ) { item, name -> item.copy(accountName = name) }
    }

    /**
     * Synchronizes budget rules ([TABLE_BUDGET_RULES]) from external database to local database.
     *
     * @param backupDb External backup SQLite database.
     * @return A [Pair] containing (inserts, updates) count.
     */
    suspend fun syncBudgetRules(backupDb: SQLiteDatabase): Pair<Int, Int> {
        return syncTable(
            backupDb = backupDb,
            tableName = TABLE_BUDGET_RULES,
            mapCursorToItem = { cursor ->
                BudgetRule(
                    ruleId = cursor.getLong(cursor.getColumnIndexOrThrow("ruleId")),
                    budgetRuleName = getStringSafe(cursor, "budgetRuleName"),
                    budToAccountId = cursor.getLong(cursor.getColumnIndexOrThrow("budToAccountId")),
                    budFromAccountId = cursor.getLong(cursor.getColumnIndexOrThrow("budFromAccountId")),
                    budgetAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("budgetAmount")),
                    budFixedAmount = cursor.getInt(cursor.getColumnIndexOrThrow("budFixedAmount")) != 0,
                    budIsPayDay = cursor.getInt(cursor.getColumnIndexOrThrow("budIsPayDay")) != 0,
                    budIsAutoPay = cursor.getInt(cursor.getColumnIndexOrThrow("budIsAutoPay")) != 0,
                    budStartDate = getStringSafe(cursor, "budStartDate"),
                    budEndDate = if (cursor.isNull(cursor.getColumnIndexOrThrow("budEndDate"))) null else cursor.getString(
                        cursor.getColumnIndexOrThrow("budEndDate")
                    ),
                    budDayOfWeekId = cursor.getInt(cursor.getColumnIndexOrThrow("budDayOfWeekId")),
                    budFrequencyTypeId = cursor.getInt(cursor.getColumnIndexOrThrow("budFrequencyTypeId")),
                    budFrequencyCount = cursor.getInt(cursor.getColumnIndexOrThrow("budFrequencyCount")),
                    budLeadDays = cursor.getInt(cursor.getColumnIndexOrThrow("budLeadDays")),
                    budIsDeleted = cursor.getInt(cursor.getColumnIndexOrThrow("budIsDeleted")) != 0,
                    budUpdateTime = getStringSafe(cursor, "budUpdateTime")
                )
            },
            getItemKey = { it.ruleId.toString() },
            getExistingById = { appDb.getBudgetRuleDao().getBudgetRule(it.ruleId) },
            getExistingByName = {
                appDb.getBudgetRuleDao().findBudgetRuleByName(it.budgetRuleName)
            },
            getUpdateTime = { it.budUpdateTime },
            getName = { it.budgetRuleName },
            getId = { it.ruleId },
            insert = { appDb.getBudgetRuleDao().insertBudgetRule(it) },
            update = { appDb.getBudgetRuleDao().updateBudgetRule(it) },
            rename = { id, name, time ->
                appDb.getBudgetRuleDao().renameBudgetRule(id, name, time)
            },
        ) { item, name -> item.copy(budgetRuleName = name) }
    }

    /**
     * Synchronizes transaction records ([TABLE_TRANSACTION]) from external database to local database.
     * Checks for duplicate transactions occurring within a 2-day window and triggers conflict callbacks.
     *
     * @param backupDb External backup SQLite database.
     * @return A [Pair] containing (inserts, updates) count.
     */
    suspend fun syncTransactions(backupDb: SQLiteDatabase): Pair<Int, Int> {
        return syncTable(
            backupDb = backupDb,
            tableName = TABLE_TRANSACTION,
            mapCursorToItem = { cursor ->
                Transactions(
                    transId = cursor.getLong(cursor.getColumnIndexOrThrow("transId")),
                    transDate = getStringSafe(cursor, "transDate"),
                    transName = getStringSafe(cursor, "transName"),
                    transNote = getStringSafe(cursor, "transNote"),
                    transRuleId = cursor.getLong(cursor.getColumnIndexOrThrow("transRuleId")),
                    transToAccountId = cursor.getLong(cursor.getColumnIndexOrThrow("transToAccountId")),
                    transToAccountPending = cursor.getInt(cursor.getColumnIndexOrThrow("transToAccountPending")) != 0,
                    transFromAccountId = cursor.getLong(cursor.getColumnIndexOrThrow("transFromAccountId")),
                    transFromAccountPending = cursor.getInt(cursor.getColumnIndexOrThrow("transFromAccountPending")) != 0,
                    transAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("transAmount")),
                    transIsDeleted = cursor.getInt(cursor.getColumnIndexOrThrow("transIsDeleted")) != 0,
                    transUpdateTime = getStringSafe(cursor, "transUpdateTime")
                )
            },
            getExistingLocalMap = {
                appDb.getTransactionDao().getAllTransactionsSync()
                    .associateBy { it.transId.toString() }
            },
            getItemKey = { it.transId.toString() },
            getExistingById = { appDb.getTransactionDao().getTransaction(it.transId) },
            getExistingByName = { backupItem ->
                val backupDate = try {
                    LocalDate.parse(backupItem.transDate)
                } catch (_: Exception) {
                    null
                }
                if (backupDate == null) null
                else appDb.getTransactionDao().getAllTransactionsSync().find { localItem ->
                    val localDate = try {
                        LocalDate.parse(localItem.transDate)
                    } catch (_: Exception) {
                        null
                    }
                    if (localDate == null) false
                    else {
                        val daysDiff =
                            java.time.temporal.ChronoUnit.DAYS.between(backupDate, localDate)

                        (localItem.transId != backupItem.transId) &&
                                (abs(daysDiff) <= 2) &&
                                (localItem.transAmount == backupItem.transAmount) &&
                                (localItem.transToAccountId == backupItem.transToAccountId) &&
                                (localItem.transFromAccountId == backupItem.transFromAccountId) &&
                                (!localItem.transIsDeleted)
                    }
                }
            },
            getUpdateTime = { it.transUpdateTime },
            getName = { it.transName },
            getId = { it.transId },
            insert = { backupItem ->
                val backupDate = try {
                    LocalDate.parse(backupItem.transDate)
                } catch (_: Exception) {
                    null
                }
                val existingDuplicate = if (backupDate == null) null
                else appDb.getTransactionDao().getAllTransactionsSync().find { localItem ->
                    val localDate = try {
                        LocalDate.parse(localItem.transDate)
                    } catch (_: Exception) {
                        null
                    }
                    if (localDate == null) false
                    else {
                        val daysDiff =
                            java.time.temporal.ChronoUnit.DAYS.between(backupDate, localDate)

                        (localItem.transId != backupItem.transId) &&
                                (abs(daysDiff) <= 2) &&
                                (localItem.transAmount == backupItem.transAmount) &&
                                (localItem.transToAccountId == backupItem.transToAccountId) &&
                                (localItem.transFromAccountId == backupItem.transFromAccountId) &&
                                (!localItem.transIsDeleted)
                    }
                }

                if (existingDuplicate != null) {
                    val choice = onConflict(
                        ConflictInfo(
                            "Transactions",
                            backupItem.transName,
                            existingDuplicate.transId,
                            existingDuplicate.transUpdateTime,
                            backupItem.transId,
                            backupItem.transUpdateTime,
                            R.string.msg_duplicate_transaction
                        )
                    )
                    if (choice == ConflictChoice.KEEP_DRIVE) {
                        appDb.getTransactionDao().deleteTransaction(
                            existingDuplicate.transId, df.getCurrentTimeAsString()
                        )
                        appDb.getTransactionDao().insertTransaction(backupItem)
                    }
                } else {
                    appDb.getTransactionDao().insertTransaction(backupItem)
                }
            },
            update = { backupItem ->
                appDb.getTransactionDao().updateTransaction(backupItem)
            }
        )
    }

    /**
     * Synchronizes budget item projections ([TABLE_BUDGET_ITEMS]) from external database to local database.
     *
     * @param backupDb External backup SQLite database.
     * @return A [Pair] containing (inserts, updates) count.
     */
    suspend fun syncBudgetItems(backupDb: SQLiteDatabase): Pair<Int, Int> {
        return syncTable(
            backupDb = backupDb,
            tableName = TABLE_BUDGET_ITEMS,
            mapCursorToItem = { cursor ->
                BudgetItem(
                    biRuleId = cursor.getLong(cursor.getColumnIndexOrThrow("biRuleId")),
                    biProjectedDate = getStringSafe(cursor, "biProjectedDate"),
                    biActualDate = getStringSafe(cursor, "biActualDate"),
                    biPayDay = getStringSafe(cursor, "biPayDay"),
                    biBudgetName = getStringSafe(cursor, "biBudgetName"),
                    biIsPayDayItem = cursor.getInt(cursor.getColumnIndexOrThrow("biIsPayDayItem")) != 0,
                    biToAccountId = cursor.getLong(cursor.getColumnIndexOrThrow("biToAccountId")),
                    biFromAccountId = cursor.getLong(cursor.getColumnIndexOrThrow("biFromAccountId")),
                    biProjectedAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("biProjectedAmount")),
                    biIsPending = cursor.getInt(cursor.getColumnIndexOrThrow("biIsPending")) != 0,
                    biIsFixed = cursor.getInt(cursor.getColumnIndexOrThrow("biIsFixed")) != 0,
                    biIsAutomatic = cursor.getInt(cursor.getColumnIndexOrThrow("biIsAutomatic")) != 0,
                    biManuallyEntered = cursor.getInt(cursor.getColumnIndexOrThrow("biManuallyEntered")) != 0,
                    biIsCompleted = cursor.getInt(cursor.getColumnIndexOrThrow("biIsCompleted")) != 0,
                    biIsCancelled = cursor.getInt(cursor.getColumnIndexOrThrow("biIsCancelled")) != 0,
                    biIsDeleted = cursor.getInt(cursor.getColumnIndexOrThrow("biIsDeleted")) != 0,
                    biUpdateTime = getStringSafe(cursor, "biUpdateTime"),
                    biLocked = cursor.getInt(cursor.getColumnIndexOrThrow("biLocked")) != 0
                )
            },
            getExistingLocalMap = {
                appDb.getBudgetItemDao().getAllBudgetItemsSync()
                    .associateBy { "${it.biRuleId}_${it.biProjectedDate}" }
            },
            getItemKey = { "${it.biRuleId}_${it.biProjectedDate}" },
            getExistingById = {
                appDb.getBudgetItemDao().getBudgetItem(it.biRuleId, it.biProjectedDate)
            },
            getUpdateTime = { it.biUpdateTime },
            insert = { appDb.getBudgetItemDao().insertBudgetItem(it) },
            update = { appDb.getBudgetItemDao().updateBudgetItem(it) }
        )
    }

    /**
     * Synchronizes sync history logs ([TABLE_SYNC_HISTORY]) from external database to local database.
     *
     * @param backupDb External backup SQLite database.
     * @return A [Pair] containing (inserts, updates) count.
     */
    suspend fun syncSyncHistory(backupDb: SQLiteDatabase): Pair<Int, Int> {
        return syncTable(
            backupDb = backupDb,
            tableName = TABLE_SYNC_HISTORY,
            mapCursorToItem = { cursor ->
                SyncHistory(
                    syncId = cursor.getLong(cursor.getColumnIndexOrThrow("syncId")),
                    syncTime = getStringSafe(cursor, "syncTime"),
                    syncSourceName = getStringSafe(cursor, "syncSourceName"),
                    syncDeviceId = cursor.getLong(cursor.getColumnIndexOrThrow("syncDeviceId")),
                    syncStatus = getStringSafe(cursor, "syncStatus"),
                    syncRecordsProcessed = getStringSafe(cursor, "syncRecordsProcessed")
                )
            },
            getItemKey = { it.syncId.toString() },
            getExistingById = { appDb.getSyncHistoryDao().getSyncHistory(it.syncId) },
            getUpdateTime = { it.syncTime },
            insert = {
                appDb.getSyncHistoryDao().insertSyncHistory(it)
            },
            update = {
                appDb.getSyncHistoryDao().updateSyncHistory(it)
            }
        )
    }

    /**
     * Synchronizes prediction update history logs ([TABLE_PREDICTION_UPDATE_HISTORY]) from external database to local database.
     *
     * @param backupDb External backup SQLite database.
     * @return A [Pair] containing (inserts, updates) count.
     */
    suspend fun syncPredictionUpdateHistory(backupDb: SQLiteDatabase): Pair<Int, Int> {
        return syncTable(
            backupDb = backupDb,
            tableName = TABLE_PREDICTION_UPDATE_HISTORY,
            mapCursorToItem = { cursor ->
                PredictionUpdateHistory(
                    predictionUpdateId = cursor.getLong(
                        cursor.getColumnIndexOrThrow(
                            PREDICTION_UPDATE_ID
                        )
                    ),
                    puhTime = getStringSafe(cursor, PUH_TIME),
                    puhLastPredictionDate = getStringSafe(cursor, PUH_LAST_PREDICTION_DATE),
                    puhPredictionLength = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                            PUH_PREDICTION_LENGTH
                        )
                    ),
                    puhDeviceId = cursor.getLong(cursor.getColumnIndexOrThrow(PUH_DEVICE_ID)),
                )
            },
            getItemKey = { it.predictionUpdateId.toString() },
            getExistingById = {
                appDb.getBudgetItemDao().getPredictionUpdateHistory(it.predictionUpdateId)
            },
            getUpdateTime = { it.puhTime },
            insert = {
                appDb.getBudgetItemDao().insertPredictionUpdateHistory(it)
            },
            update = {
                appDb.getBudgetItemDao().updatePredictionUpdateHistory(it)
            }
        )
    }
}