package kz.qarjyflow.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kz.qarjyflow.R
import kz.qarjyflow.domain.Insight
import kz.qarjyflow.util.formatMoney
import kotlin.math.abs

/** Қаржылық кеңес карточкасы. */
@Composable
fun InsightCard(
    insight: Insight,
    modifier: Modifier = Modifier
) {
    val (icon, text) = when (insight) {
        is Insight.TopCategory -> Icons.Filled.Lightbulb to stringResource(
            R.string.insight_top_category,
            insight.category.label(),
            insight.percent
        )

        is Insight.ExpenseChange -> {
            if (insight.percentChange > 0) {
                Icons.Filled.TrendingUp to stringResource(
                    R.string.insight_expense_up,
                    insight.percentChange
                )
            } else {
                Icons.Filled.TrendingDown to stringResource(
                    R.string.insight_expense_down,
                    abs(insight.percentChange)
                )
            }
        }

        is Insight.SavingsRate -> {
            if (insight.percent >= 0) {
                Icons.Filled.Savings to stringResource(
                    R.string.insight_savings_positive,
                    insight.percent
                )
            } else {
                Icons.Filled.TrendingUp to stringResource(R.string.insight_savings_negative)
            }
        }

        is Insight.MonthForecast -> Icons.Filled.AutoGraph to stringResource(
            R.string.insight_month_forecast,
            insight.projectedExpense.formatMoney(insight.currency)
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}
