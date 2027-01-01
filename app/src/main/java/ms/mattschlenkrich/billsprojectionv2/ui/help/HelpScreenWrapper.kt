package ms.mattschlenkrich.billsprojectionv2.ui.help

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.BuildConfig
import ms.mattschlenkrich.billsprojectionv2.R

/**
 * A scrollable help and instructions screen composable.
 *
 * Displays application title, version/build metadata, and detailed help sections
 * covering key application features including general usage, budget view, transactions,
 * accounts, analysis, budget rules, budget list summary, and cloud sync.
 */
@Composable
fun HelpScreenWrapper() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(id = R.string.label_help_text),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Version: ${BuildConfig.VERSION_NAME}. Build ${BuildConfig.VERSION_CODE}",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )

        HelpSection(
            titleRes = R.string.title_general,
            contentRes = R.string.instructions_general
        )
        HelpSection(
            titleRes = R.string.title_budget_view_help,
            contentRes = R.string.instructions_budget_view
        )
        HelpSection(
            titleRes = R.string.title_transaction_view_help,
            contentRes = R.string.instructions_transaction_view
        )
        HelpSection(
            titleRes = R.string.title_accounts_help,
            contentRes = R.string.instruction_accounts
        )
        HelpSection(
            titleRes = R.string.title_analysis_help,
            contentRes = R.string.instructions_transactions_analysis_view
        )
        HelpSection(
            titleRes = R.string.title_budget_rule_help,
            contentRes = R.string.instructions_budget_rules
        )
        HelpSection(
            titleRes = R.string.title_current_budget_summary,
            contentRes = R.string.instructions_budget_list
        )
        HelpSection(
            titleRes = R.string.title_sync_screen,
            contentRes = R.string.sync_help_text
        )
    }
}