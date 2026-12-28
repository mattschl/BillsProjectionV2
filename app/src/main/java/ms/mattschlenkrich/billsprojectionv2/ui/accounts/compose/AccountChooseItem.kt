package ms.mattschlenkrich.billsprojectionv2.ui.accounts.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.common.functions.VisualsFunctions
import ms.mattschlenkrich.billsprojectionv2.dataBase.model.account.AccountWithType

/**
 * Composable that displays an individual account item card within a grid or list.
 *
 * Configures item styling dynamically based on the account's deleted state and asset budget visibility,
 * applies layout padding according to the user's list density preference, and includes a visual color indicator box.
 *
 * @param accountWithType The [AccountWithType] instance containing account data and associated type information.
 * @param onClick Callback triggered when the account card item is selected.
 * @param vf Instance of [VisualsFunctions] used for UI visual utilities, such as color generation.
 */
@Composable
fun AccountChooseItem(
    accountWithType: AccountWithType,
    onClick: (AccountWithType) -> Unit,
    vf: VisualsFunctions
) {
    val account = accountWithType.account
    val isDeleted = account.accIsDeleted
    val displayInBudget = accountWithType.accountType?.displayAsAsset == true

    val containerColor = if (isDeleted) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
    val contentColor = if (isDeleted) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val densityPref = androidx.compose.runtime.remember {
        ms.mattschlenkrich.billsprojectionv2.common.settings.SettingsManager(context)
            .getSettings().listDensityPreference
    }
    val verticalPadding =
        ms.mattschlenkrich.billsprojectionv2.common.settings.ListItemDensityHelper.getVerticalPadding(
            densityPref
        )
    val cardSpacing =
        ms.mattschlenkrich.billsprojectionv2.common.settings.ListItemDensityHelper.getCardVerticalSpacing(
            densityPref
        )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = cardSpacing)
            .clickable { onClick(accountWithType) },
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = verticalPadding)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = account.accountName,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
                color = if (displayInBudget) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
            )
            Box(
                modifier = Modifier
                    .size(10.dp, 8.dp)
                    .background(Color(vf.getRandomColorInt()))
            )
        }
    }
}