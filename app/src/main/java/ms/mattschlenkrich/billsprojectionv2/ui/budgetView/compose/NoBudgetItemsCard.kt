package ms.mattschlenkrich.billsprojectionv2.ui.budgetView.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.common.theme.BillsProjectionTheme

/**
 * Composable empty-state card component displayed when no budget items are present in the current view.
 *
 * Renders a card containing a centered headline message, usage instructions, and help text for first-time users.
 */
@Composable
fun NoBudgetItemsCard() {
    val spacing = LocalDensitySpacing.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = spacing.extraLarge)
    ) {
        Column(modifier = Modifier.padding(spacing.extraLarge)) {
            Text(
                text = stringResource(R.string.msg_no_budget_items),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(spacing.medium))
            Text(
                text = stringResource(R.string.instructions_budget_view),
                style = MaterialTheme.typography.bodyMedium

            )
            Text(
                text = stringResource(R.string.msg_first_time_help),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/**
 * Compose preview for [NoBudgetItemsCard].
 */
@Preview(showBackground = true)
@Composable
fun NoBudgetItemsCardPreview() {
    BillsProjectionTheme {
        NoBudgetItemsCard()
    }
}