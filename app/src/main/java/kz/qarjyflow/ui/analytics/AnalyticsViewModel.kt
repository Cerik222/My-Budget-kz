package kz.qarjyflow.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kz.qarjyflow.data.repository.RatesRepository
import kz.qarjyflow.data.repository.SettingsRepository
import kz.qarjyflow.data.repository.TransactionRepository
import kz.qarjyflow.domain.Analytics
import kz.qarjyflow.domain.AnalyticsSummary
import kz.qarjyflow.domain.CurrencyConverter
import kz.qarjyflow.domain.Insight
import kz.qarjyflow.domain.Insights
import kz.qarjyflow.domain.MonthlyPoint
import kz.qarjyflow.domain.MonthlyStats
import kz.qarjyflow.domain.Period
import java.time.ZoneId

/** Аналитика экранының күйі. */
sealed class AnalyticsUiState {
    data object Loading : AnalyticsUiState()
    data class Empty(
        val period: Period,
        val mainCurrency: String
    ) : AnalyticsUiState()

    data class Success(
        val period: Period,
        val mainCurrency: String,
        val summary: AnalyticsSummary,
        val monthlyPoints: List<MonthlyPoint>,
        val insights: List<Insight>
    ) : AnalyticsUiState()
}

/** Аналитика экранының ViewModel-і: combine + stateIn. */
class AnalyticsViewModel(
    transactionRepository: TransactionRepository,
    ratesRepository: RatesRepository,
    settingsRepository: SettingsRepository,
    private val nowProvider: () -> Long = { System.currentTimeMillis() },
    private val zoneId: ZoneId = ZoneId.systemDefault()
) : ViewModel() {

    private val selectedPeriod = MutableStateFlow(Period.THIS_MONTH)

    val uiState: StateFlow<AnalyticsUiState> = combine(
        transactionRepository.observeTransactions(),
        ratesRepository.observeRates(),
        settingsRepository.mainCurrency,
        selectedPeriod
    ) { transactions, rates, mainCurrency, period ->
        if (transactions.isEmpty()) {
            return@combine AnalyticsUiState.Empty(period = period, mainCurrency = mainCurrency)
        }

        val now = nowProvider()
        val ratesMap = CurrencyConverter.ratesMap(rates)
        val summary = Analytics.calculate(
            transactions = transactions,
            rates = ratesMap,
            mainCurrency = mainCurrency,
            period = period,
            nowMillis = now,
            zoneId = zoneId
        )

        if (summary.income == 0.0 && summary.expense == 0.0 && summary.skippedCount == 0) {
            return@combine AnalyticsUiState.Empty(period = period, mainCurrency = mainCurrency)
        }

        val monthlyPoints = MonthlyStats.lastMonths(
            transactions = transactions,
            rates = ratesMap,
            mainCurrency = mainCurrency,
            monthsCount = 6,
            nowMillis = now,
            zoneId = zoneId
        )

        val insights = Insights.generate(
            summary = summary,
            monthlyPoints = monthlyPoints,
            mainCurrency = mainCurrency,
            period = period,
            nowMillis = now,
            zoneId = zoneId
        )

        AnalyticsUiState.Success(
            period = period,
            mainCurrency = mainCurrency,
            summary = summary,
            monthlyPoints = monthlyPoints,
            insights = insights
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnalyticsUiState.Loading
    )

    fun setPeriod(period: Period) {
        selectedPeriod.value = period
    }
}
