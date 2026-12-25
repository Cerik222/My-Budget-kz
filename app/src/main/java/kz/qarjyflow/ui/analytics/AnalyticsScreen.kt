package kz.qarjyflow.ui.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kz.qarjyflow.R
import kz.qarjyflow.domain.AnalyticsSummary
import kz.qarjyflow.domain.CategoryShare
import kz.qarjyflow.domain.Insight
import kz.qarjyflow.domain.MonthlyPoint
import kz.qarjyflow.domain.Period
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.ui.AppViewModelProvider
import kz.qarjyflow.ui.components.CategoryPieChart
import kz.qarjyflow.ui.components.ChartPalette
import kz.qarjyflow.ui.components.EmptyView
import kz.qarjyflow.ui.components.InsightCard
import kz.qarjyflow.ui.components.LoadingView
import kz.qarjyflow.ui.components.MonthlyBarChart
import kz.qarjyflow.ui.components.icon
import kz.qarjyflow.ui.components.label
import kz.qarjyflow.ui.theme.LocalMoneyColors
import kz.qarjyflow.ui.theme.QarjyTheme
import kz.qarjyflow.util.formatMoney
import kotlin.math.roundToInt

/**
 * Аналитика экраны маршруты.
 * ИЕСІ: Нұрдаулет.
 */
@Composable
fun AnalyticsRoute(
    viewModel: AnalyticsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AnalyticsScreen(
        uiState = uiState,
        onPeriodSelect = viewModel::setPeriod
    )
}

/** Аналитика экраны (state hoisting). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    uiState: AnalyticsUiState,
    onPeriodSelect: (Period) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentPeriod = when (uiState) {
        is AnalyticsUiState.Success -> uiState.period
        is AnalyticsUiState.Empty -> uiState.period
        AnalyticsUiState.Loading -> Period.THIS_MONTH
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.analytics_title)) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Кезең таңдау чиптері
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = currentPeriod == Period.THIS_MONTH,
                    onClick = { onPeriodSelect(Period.THIS_MONTH) },
                    label = { Text(stringResource(R.string.analytics_period_month)) }
                )
                FilterChip(
                    selected = currentPeriod == Period.ALL_TIME,
                    onClick = { onPeriodSelect(Period.ALL_TIME) },
                    label = { Text(stringResource(R.string.analytics_period_all)) }
                )
            }

            when (uiState) {
                AnalyticsUiState.Loading -> LoadingView()

                is AnalyticsUiState.Empty -> EmptyView(
                    title = stringResource(R.string.analytics_empty_title),
                    text = stringResource(R.string.analytics_empty_text)
                )

                is AnalyticsUiState.Success -> {
                    AnalyticsContent(uiState = uiState)
                }
            }
        }
    }
}

@Composable
private fun AnalyticsContent(uiState: AnalyticsUiState.Success) {
    val moneyColors = LocalMoneyColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Кіріс / Шығыс / Қалдық карточкасы
        item(key = "totals") {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SummaryMetric(
                        label = stringResource(R.string.analytics_income),
                        value = uiState.summary.income.formatMoney(uiState.mainCurrency),
                        color = moneyColors.income,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetric(
                        label = stringResource(R.string.analytics_expense),
                        value = uiState.summary.expense.formatMoney(uiState.mainCurrency),
                        color = moneyColors.expense,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetric(
                        label = stringResource(R.string.analytics_balance),
                        value = uiState.summary.balance.formatMoney(uiState.mainCurrency),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (uiState.summary.skippedCount > 0) {
            item(key = "skipped") {
                Text(
                    text = stringResource(R.string.analytics_skipped_note, uiState.summary.skippedCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 2. Санат бойынша шығыстар + дөңгелек диаграмма
        item(key = "categories_header") {
            Text(
                text = stringResource(R.string.analytics_by_category),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (uiState.summary.categories.isEmpty()) {
            item(key = "no_expenses") {
                Text(
                    text = stringResource(R.string.analytics_no_expenses),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            item(key = "pie_chart") {
                Card(modifier = Modifier.fillMaxWidth()) {
                    CategoryPieChart(
                        shares = uiState.summary.categories,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            itemsIndexed(
                items = uiState.summary.categories,
                key = { _, share -> share.category.name }
            ) { index, share ->
                CategoryShareRow(
                    share = share,
                    currency = uiState.mainCurrency,
                    barColor = ChartPalette[index % ChartPalette.size]
                )
            }
        }

        // 3. Соңғы 6 ай графигі
        if (uiState.monthlyPoints.isNotEmpty()) {
            item(key = "monthly_header") {
                Text(
                    text = stringResource(R.string.analytics_monthly_chart),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            item(key = "monthly_chart") {
                Card(modifier = Modifier.fillMaxWidth()) {
                    MonthlyBarChart(
                        points = uiState.monthlyPoints,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // 4. Кеңестер
        if (uiState.insights.isNotEmpty()) {
            item(key = "insights_header") {
                Text(
                    text = stringResource(R.string.analytics_insights_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            itemsIndexed(
                items = uiState.insights,
                key = { idx, _ -> "insight_$idx" }
            ) { _, insight ->
                InsightCard(insight = insight)
            }
        }
    }
}

@Composable
private fun SummaryMetric(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(horizontal = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CategoryShareRow(
    share: CategoryShare,
    currency: String,
    barColor: androidx.compose.ui.graphics.Color
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = share.category.icon(),
                    contentDescription = null,
                    tint = barColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = share.category.label(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${share.amount.formatMoney(currency)} (${share.percent.roundToInt()}%)",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (share.percent / 100f).coerceIn(0f, 1f) },
                color = barColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AnalyticsScreenPreview() {
    QarjyTheme {
        AnalyticsScreen(
            uiState = AnalyticsUiState.Success(
                period = Period.THIS_MONTH,
                mainCurrency = "KZT",
                summary = AnalyticsSummary(
                    income = 250000.0,
                    expense = 90000.0,
                    balance = 160000.0,
                    categories = listOf(
                        CategoryShare(Category.FOOD, 50000.0, 55.6f),
                        CategoryShare(Category.TRANSPORT, 25000.0, 27.8f),
                        CategoryShare(Category.EDUCATION, 15000.0, 16.6f)
                    ),
                    skippedCount = 0
                ),
                monthlyPoints = listOf(
                    MonthlyPoint("07.26", 200000.0, 120000.0),
                    MonthlyPoint("08.26", 210000.0, 140000.0),
                    MonthlyPoint("09.26", 220000.0, 110000.0),
                    MonthlyPoint("10.26", 230000.0, 130000.0),
                    MonthlyPoint("11.26", 240000.0, 100000.0),
                    MonthlyPoint("12.26", 250000.0, 90000.0)
                ),
                insights = listOf(
                    Insight.TopCategory(Category.FOOD, 56),
                    Insight.SavingsRate(64)
                )
            ),
            onPeriodSelect = {}
        )
    }
}
