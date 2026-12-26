package ms.mattschlenkrich.billsprojectionv2.ui.transactions.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ms.mattschlenkrich.billsprojectionv2.R
import ms.mattschlenkrich.billsprojectionv2.common.TimeRange
import ms.mattschlenkrich.billsprojectionv2.common.columnsdefaults.CriteriaCardDefaults
import ms.mattschlenkrich.billsprojectionv2.common.settings.ContentSize
import ms.mattschlenkrich.billsprojectionv2.common.settings.LocalDensitySpacing
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectDateField
import ms.mattschlenkrich.billsprojectionv2.ui.calculator.ProjectTextField
import ms.mattschlenkrich.billsprojectionv2.ui.components.ProjectIntField
import ms.mattschlenkrich.billsprojectionv2.ui.components.ProjectTextBox

@Composable
fun CriteriaCard(
    budgetRuleName: String,
    accountName: String,
    isSearchEnabled: Boolean,
    onSearchToggle: (Boolean) -> Unit,
    searchQueryInput: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchGo: () -> Unit,
    timeRange: TimeRange,
    onTimeRangeChange: (TimeRange) -> Unit,
    monthsBack: String = "1",
    onMonthsBackChange: (String) -> Unit = {},
    yearsBack: String = "1",
    onYearsBackChange: (String) -> Unit = {},
    startDate: String,
    onStartDateChange: (String) -> Unit,
    endDate: String,
    onEndDateChange: (String) -> Unit,
    onDateRangeGo: () -> Unit,
    onBudgetRuleClick: () -> Unit,
    onAccountClick: () -> Unit,
    contentSize: ContentSize = CriteriaCardDefaults.CONTENT_SIZE,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isLandscape =
        configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    val columnPreference = androidx.compose.runtime.remember {
        ms.mattschlenkrich.billsprojectionv2.common.settings.SettingsManager(context)
            .getSettings().columnPreference
    }
    val columnCount =
        ms.mattschlenkrich.billsprojectionv2.common.settings.ColumnSettingsHelper.calculateColumnCount(
            contentSize = contentSize,
            columnPreference = columnPreference,
            isLandscape = isLandscape
        )
    val useTwoColumns = columnCount > 1
    val spacing = LocalDensitySpacing.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = spacing.cardVerticalSpacing),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(10.dp),
    ) {
        Column(modifier = Modifier.padding(spacing.large)) {
            if (useTwoColumns) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                ) {
                    ProjectTextBox(
                        label = stringResource(R.string.label_rules),
                        value = budgetRuleName,
                        onClick = onBudgetRuleClick,
                        modifier = Modifier.weight(1f)
                    )
                    ProjectTextBox(
                        label = stringResource(R.string.label_account_name),
                        value = accountName,
                        onClick = onAccountClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                ProjectTextBox(
                    label = stringResource(R.string.label_rules),
                    value = budgetRuleName,
                    onClick = onBudgetRuleClick
                )
                Spacer(modifier = Modifier.height(spacing.medium))
                ProjectTextBox(
                    label = stringResource(R.string.label_account_name),
                    value = accountName,
                    onClick = onAccountClick
                )
            }
            Spacer(modifier = Modifier.height(spacing.medium))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1.2f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = isSearchEnabled, onCheckedChange = onSearchToggle)
                    Text(
                        text = stringResource(R.string.label_search_criteria),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isSearchEnabled) {
                    ProjectTextField(
                        value = searchQueryInput,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                stringResource(R.string.label_enter_criteria),
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                    )
                    Button(
                        onClick = onSearchGo,
                        modifier = Modifier.padding(start = 4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        )
                    ) {
                        Text(
                            stringResource(R.string.action_go),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)
            ) {
                TimeRangeOption(
                    text = stringResource(R.string.label_all),
                    selected = timeRange == TimeRange.SHOW_ALL,
                    onSelect = { onTimeRangeChange(TimeRange.SHOW_ALL) }
                )
                TimeRangeOption(
                    text = stringResource(R.string.label_months),
                    selected = timeRange == TimeRange.LAST_MONTH,
                    onSelect = { onTimeRangeChange(TimeRange.LAST_MONTH) }
                )
                TimeRangeOption(
                    text = stringResource(R.string.label_year),
                    selected = timeRange == TimeRange.LAST_YEAR,
                    onSelect = { onTimeRangeChange(TimeRange.LAST_YEAR) }
                )
                TimeRangeOption(
                    text = stringResource(R.string.label_custom),
                    selected = timeRange == TimeRange.DATE_RANGE,
                    onSelect = { onTimeRangeChange(TimeRange.DATE_RANGE) }
                )
            }

            if ((timeRange == TimeRange.LAST_MONTH) || (timeRange == TimeRange.LAST_YEAR)) {
                val isMonth = timeRange == TimeRange.LAST_MONTH
                Spacer(modifier = Modifier.height(spacing.medium))
                val label = stringResource(
                    if (isMonth) R.string.label_months_back else R.string.label_years_back
                )
                if (useTwoColumns) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                    ) {
                        ProjectIntField(
                            value = if (isMonth) monthsBack else yearsBack,
                            onValueChange = if (isMonth) onMonthsBackChange else onYearsBackChange,
                            label = label,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                    }
                } else {
                    ProjectIntField(
                        value = if (isMonth) monthsBack else yearsBack,
                        onValueChange = if (isMonth) onMonthsBackChange else onYearsBackChange,
                        label = label,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (timeRange == TimeRange.DATE_RANGE) {
                if (useTwoColumns) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                    ) {
                        ProjectDateField(
                            value = startDate,
                            label = stringResource(R.string.label_start_date),
                            onValueChange = onStartDateChange,
                            modifier = Modifier.weight(1f)
                        )
                        ProjectDateField(
                            value = endDate,
                            label = stringResource(R.string.label_end_date),
                            onValueChange = onEndDateChange,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = onDateRangeGo) {
                            Text(stringResource(R.string.action_go))
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(spacing.medium)
                    ) {
                        ProjectDateField(
                            value = startDate,
                            label = stringResource(R.string.label_start_date),
                            onValueChange = onStartDateChange,
                            modifier = Modifier.fillMaxWidth()
                        )
                        ProjectDateField(
                            value = endDate,
                            label = stringResource(R.string.label_end_date),
                            onValueChange = onEndDateChange,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = onDateRangeGo,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.action_go))
                        }
                    }
                }
            }
        }
    }
}