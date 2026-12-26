package ms.mattschlenkrich.billsprojectionv2.common.settings

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class DensitySpacing(
    val extraSmall: Dp,
    val small: Dp,
    val medium: Dp,
    val large: Dp,
    val extraLarge: Dp,
    val section: Dp,
    val verticalPadding: Dp,
    val cardVerticalSpacing: Dp,
)

object ListItemDensityHelper {

    fun getVerticalPadding(densityPreference: String?): Dp {
        return when (densityPreference) {
            "very_tight" -> 2.dp
            "tight" -> 4.dp
            "loose" -> 10.dp
            "very_loose" -> 14.dp
            else -> 6.dp
        }
    }

    fun getCardVerticalSpacing(densityPreference: String?): Dp {
        return when (densityPreference) {
            "very_tight" -> 1.dp
            "tight" -> 2.dp
            "loose" -> 6.dp
            "very_loose" -> 10.dp
            else -> 3.dp
        }
    }

    fun getSpacing(densityPreference: String?): DensitySpacing {
        return when (densityPreference) {
            "very_tight" -> DensitySpacing(
                extraSmall = 1.dp,
                small = 2.dp,
                medium = 4.dp,
                large = 6.dp,
                extraLarge = 8.dp,
                section = 12.dp,
                verticalPadding = 2.dp,
                cardVerticalSpacing = 1.dp,
            )

            "tight" -> DensitySpacing(
                extraSmall = 2.dp,
                small = 3.dp,
                medium = 6.dp,
                large = 8.dp,
                extraLarge = 12.dp,
                section = 16.dp,
                verticalPadding = 4.dp,
                cardVerticalSpacing = 2.dp,
            )

            "loose" -> DensitySpacing(
                extraSmall = 4.dp,
                small = 6.dp,
                medium = 12.dp,
                large = 16.dp,
                extraLarge = 20.dp,
                section = 28.dp,
                verticalPadding = 10.dp,
                cardVerticalSpacing = 6.dp,
            )

            "very_loose" -> DensitySpacing(
                extraSmall = 6.dp,
                small = 8.dp,
                medium = 16.dp,
                large = 20.dp,
                extraLarge = 24.dp,
                section = 32.dp,
                verticalPadding = 14.dp,
                cardVerticalSpacing = 10.dp,
            )

            else -> DensitySpacing(
                extraSmall = 2.dp,
                small = 4.dp,
                medium = 8.dp,
                large = 12.dp,
                extraLarge = 16.dp,
                section = 24.dp,
                verticalPadding = 6.dp,
                cardVerticalSpacing = 3.dp,
            )
        }
    }
}

val LocalDensitySpacing = staticCompositionLocalOf {
    ListItemDensityHelper.getSpacing("medium")
}