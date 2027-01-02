package ms.mattschlenkrich.billsprojectionv2.ui.transactions.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.AnalysisMode
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing

/**
 * A card composable displaying instructions or empty state guidance for financial transaction analysis.
 *
 * Displays detailed analysis instructions when [mode] is [AnalysisMode.NONE], or an empty state prompt when an active mode yields no records.
 *
 * @param mode The current [AnalysisMode] governing header titles and displayed help text.
 */
@Composable
fun HelpCard(mode: AnalysisMode) {
    val spacing = LocalDensitySpacing.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(spacing.medium),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier
                .padding(spacing.extraLarge)
        ) {
            Text(
                text = if (mode == AnalysisMode.NONE)
                    stringResource(R.string.title_analysis_help)
                else
                    stringResource(R.string.msg_nothing_to_view),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            if (mode == AnalysisMode.NONE) {
                Spacer(modifier = Modifier.height(spacing.extraLarge))
                Text(
                    text = stringResource(R.string.instructions_transactions_analysis_view),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Start
                )
                Spacer(modifier = Modifier.height(spacing.medium))
                Text(
                    text = stringResource(R.string.msg_nothing_to_view),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}