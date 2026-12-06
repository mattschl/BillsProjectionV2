package ms.mattschlenkrich.billsprojectionv2.common.settings

object ColumnSettingsHelper {

    fun calculateColumnCount(
        contentSize: ContentSize,
        columnPreference: String? = "medium",
        isLandscape: Boolean = false
    ): Int {
        return calculateColumnCount(
            widthFactor = contentSize.toWidthFactor(),
            columnPreference = columnPreference,
            isLandscape = isLandscape
        )
    }

    /**
     * Calculates the column count for a grid list based on the list item's content width factor,
     * the user's column preference setting in SettingsManager, and screen orientation.
     */
    fun calculateColumnCount(
        widthFactor: Int = 3,
        columnPreference: String? = "medium",
        isLandscape: Boolean = false
    ): Int {
        val (baseColumns, maxColumnsAllowed) = if (isLandscape) {
            when (widthFactor) {
                1 -> Pair(5, 6)
                2 -> Pair(4, 5)
                3 -> Pair(3, 4)
                4 -> Pair(2, 3)
                5 -> Pair(2, 2)
                else -> Pair(2, 2)
            }
        } else {
            when (widthFactor) {
                1 -> Pair(3, 4)
                2 -> Pair(2, 3)
                3 -> Pair(2, 3)
                4 -> Pair(1, 2)
                5 -> Pair(1, 2)
                else -> Pair(1, 1)
            }
        }

        val settingDelta = when (columnPreference) {
            "very_few" -> -1
            "few" -> 0
            "many" -> +1
            "very_many" -> +2
            else -> 0
        }

        return (baseColumns + settingDelta).coerceIn(1, maxColumnsAllowed)
    }
}