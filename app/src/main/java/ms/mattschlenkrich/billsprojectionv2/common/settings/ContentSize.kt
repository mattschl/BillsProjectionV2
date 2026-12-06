package ms.mattschlenkrich.billsprojectionv2.common.settings

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class ContentSize(val minWidthDp: Dp) {
    COMPACT(140.dp),
    STANDARD(200.dp),
    FORM(240.dp),
    DETAILED(280.dp);

    fun toWidthFactor(): Int = when (this) {
        COMPACT -> 2
        STANDARD -> 4
        FORM -> 3
        DETAILED -> 6
    }
}