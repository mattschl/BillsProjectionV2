package ms.mattschlenkrich.billsprojectionv2.common.functions

import ms.mattschlenkrich.billsprojectionv2.common.DATE_CHECK
import ms.mattschlenkrich.billsprojectionv2.common.DATE_FORMAT_DISPLAY
import ms.mattschlenkrich.billsprojectionv2.common.DATE_FORMAT_DISPLAY_WITH_YEAR
import ms.mattschlenkrich.billsprojectionv2.common.DATE_FORMAT_SQL
import ms.mattschlenkrich.billsprojectionv2.common.TIME_FORMAT_SQL
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

//private const val TAG = "DateFunctions"

@Suppress("unused")
class DateFunctions {
    private val utcTimeZone = TimeZone.getTimeZone("UTC")
    private val localTimeZone = TimeZone.getDefault()
    private val dateFormat = SimpleDateFormat(DATE_FORMAT_SQL, Locale.CANADA).apply {
        timeZone = localTimeZone
    }
    private val timeFormatter = SimpleDateFormat(TIME_FORMAT_SQL, Locale.CANADA).apply {
        timeZone = utcTimeZone
    }
    private val dateChecker = SimpleDateFormat(DATE_CHECK, Locale.CANADA).apply {
        timeZone = localTimeZone
    }
    private val displayDateString = SimpleDateFormat(DATE_FORMAT_DISPLAY, Locale.CANADA).apply {
        timeZone = localTimeZone
    }
    private val displayDateWithYear =
        SimpleDateFormat(DATE_FORMAT_DISPLAY_WITH_YEAR, Locale.CANADA).apply {
            timeZone = localTimeZone
        }
    private val fileTimestampFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CANADA).apply {
        timeZone = utcTimeZone
    }

    fun getCurrentTimeAsString(): String {
        return timeFormatter.format(Calendar.getInstance(utcTimeZone).time)
    }

    fun getDateTimeStringFromDate(date: Date): String {
        return timeFormatter.format(date)
    }

    fun getCurrentDateAsString(): String {
        return dateFormat.format(Calendar.getInstance(localTimeZone).time)
    }

    fun convertDateToString(date: LocalDate): String {
        return date.toString()
    }

    fun convertStringToDate(dateString: String): LocalDate? {
        return try {
            LocalDate.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }

    fun isValidDate(dateString: String, allowZero: Boolean = false): Boolean {
        val trimmed = dateString.trim()
        if (allowZero && (trimmed == "0" || trimmed == "0000-00-00" || trimmed.isBlank())) {
            return true
        }
        if (trimmed.length != 10) return false
        return try {
            val parsed = LocalDate.parse(trimmed)
            parsed.toString() == trimmed
        } catch (_: Exception) {
            false
        }
    }

    fun getDisplayDate(date: String): String {
        return try {
            if (date.isBlank()) ""
            else {
                val parsed = dateChecker.parse(date)
                if (parsed != null) displayDateString.format(parsed) else ""
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun getDisplayDateWithYear(date: String): String {
        return try {
            if (date.isBlank()) ""
            else {
                val parsed = dateChecker.parse(date)
                if (parsed != null) displayDateWithYear.format(parsed) else ""
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun getDisplayDateInComingYear(date: String): String {
        return try {
            if (date.isBlank() || date.trim() == "0" || date.trim() == "0000-00-00") ""
            else {
                var mDate = LocalDate.parse(date)
                while (mDate.toString() < getCurrentDateAsString()) {
                    mDate = mDate.plusYears(1)
                }
                getDisplayDateWithYear(mDate.toString())
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun getDisplayDateInComingYear(date: String, count: Long): String {
        return try {
            if (date.isBlank() || date.trim() == "0" || date.trim() == "0000-00-00") ""
            else {
                val mDate = LocalDate.parse(date)
                getDisplayDateWithYear(mDate.plusYears(count).toString())
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun getNextMonthlyDate(startDate: String, interval: Int): String {
        return try {
            if (startDate.isBlank() || startDate.trim() == "0" || startDate.trim() == "0000-00-00") ""
            else {
                var mDate = LocalDate.parse(startDate)
                while (mDate.toString() < getCurrentDateAsString()) {
                    mDate = mDate.plusMonths(interval.toLong())
                }
                getDisplayDateWithYear(mDate.toString())
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun getNextWeeklyDate(startDate: String, interval: Int): String {
        return try {
            if (startDate.isBlank() || startDate.trim() == "0" || startDate.trim() == "0000-00-00") ""
            else {
                var mDate = LocalDate.parse(startDate)
                while (mDate.toString() < getCurrentDateAsString()) {
                    mDate = mDate.plusWeeks(interval.toLong())
                }
                getDisplayDateWithYear(mDate.toString())
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun getDateStringFromDate(date: Date): String {
        return dateFormat.format(date)
    }

    fun getCurrentFileTimestamp(): String {
        return fileTimestampFormat.format(Calendar.getInstance(utcTimeZone).time)
    }

    fun getTimeThreeWeeksAgo(): String {
        val calendar = Calendar.getInstance(utcTimeZone)
        calendar.add(Calendar.WEEK_OF_YEAR, -3)
        return timeFormatter.format(calendar.time)
    }

    fun getFileTimestampFromDate(date: Date): String {
        return fileTimestampFormat.format(date)
    }

    fun parseFileTimestamp(timestamp: String): Date? {
        return try {
            fileTimestampFormat.parse(timestamp)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Legacy function to ensure that dates previously stored in local time
     * are correctly interpreted and converted to UTC for the new sync logic.
     */
    fun getUtcFromLegacyLocal(localTimestamp: String): String {
        if (localTimestamp.isBlank()) return localTimestamp
        return try {
            val cleanTs = localTimestamp.trim()
            val patterns = listOf(
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd'T'HH:mm:ss",
                "yyyy-LL-dd HH:mm:ss"
            )
            for (pattern in patterns) {
                try {
                    val localSdf = SimpleDateFormat(pattern, Locale.getDefault()).apply {
                        timeZone = TimeZone.getDefault()
                    }
                    val date = localSdf.parse(cleanTs)
                    if (date != null) {
                        return timeFormatter.format(date)
                    }
                } catch (_: Exception) {
                }
            }
            localTimestamp
        } catch (_: Exception) {
            localTimestamp
        }
    }

    /**
     * Converts a UTC timestamp from the database to a local time string for UI display.
     */
    fun getLocalDisplayTime(utcTimestamp: String): String {
        if (utcTimestamp.isBlank()) return utcTimestamp
        return try {
            val date = parseUtcTimestamp(utcTimestamp)
            if (date != null) {
                val localFormatter =
                    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).apply {
                        timeZone = TimeZone.getDefault()
                    }
                localFormatter.format(date)
            } else {
                utcTimestamp
            }
        } catch (_: Exception) {
            utcTimestamp
        }
    }

    fun parseUtcTimestamp(timestamp: String): Date? {
        val cleanTs = timestamp.trim()
        val patterns = listOf(
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-LL-dd HH:mm:ss",
            "yyyyMMdd_HHmmss"
        )
        for (pattern in patterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = utcTimeZone
                }
                val parsed = sdf.parse(cleanTs)
                if (parsed != null) return parsed
            } catch (_: Exception) {
            }
        }
        return null
    }

    fun getMonthsBetween(startDate: String, endDate: String): Int {
        return try {
            val start = startDate.split("-")
            val end = endDate.split("-")
            if ((start.size < 3) || (end.size < 3)) 0
            else {
                val years = end[0].toInt() - start[0].toInt()
                var months = end[1].toInt() - start[1].toInt()
                months -= if (end[2].toInt() <= start[2].toInt()) 1 else 0
                months + (years * 12)
            }
        } catch (e: Exception) {
            0
        }
    }

    fun getFirstOfMonth(date: String): String {
        return try {
            if (date.length < 10) date
            else date.dropLast(2) + "01"
        } catch (e: Exception) {
            date
        }
    }

    private fun getLastOfMonth(date: String): String {
        return try {
            val first = getFirstOfMonth(date)
            if (first.isBlank()) ""
            else {
                val mDate = LocalDate.parse(first)
                mDate.plusMonths(1).minusDays(1).toString()
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun getFirstOfMonthsAgo(date: String, months: Int): String {
        return try {
            if (date.isBlank()) ""
            else {
                val safeMonths = months.coerceAtLeast(1).toLong()
                val mDate = LocalDate.parse(date)
                getFirstOfMonth(mDate.minusMonths(safeMonths).toString())
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun getFirstOfPreviousMonth(date: String): String {
        return getFirstOfMonthsAgo(date, 1)
    }

    fun getLastOfPreviousMonth(date: String): String {
        return try {
            if (date.isBlank()) ""
            else {
                val mDate = LocalDate.parse(date).minusMonths(1)
                getLastOfMonth(mDate.toString())
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun getYearsAgo(date: String, years: Int): String {
        return try {
            if (date.isBlank()) ""
            else {
                val safeYears = years.coerceAtLeast(1).toLong()
                LocalDate.parse(date).minusYears(safeYears).toString()
            }
        } catch (e: Exception) {
            ""
        }
    }

    fun getOneYearAgo(date: String): String {
        return getYearsAgo(date, 1)
    }
}