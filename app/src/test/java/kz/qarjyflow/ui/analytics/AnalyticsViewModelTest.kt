package kz.qarjyflow.ui.analytics

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kz.qarjyflow.MainDispatcherRule
import kz.qarjyflow.data.repository.RatesRepository
import kz.qarjyflow.data.repository.SettingsRepository
import kz.qarjyflow.data.repository.TransactionRepository
import kz.qarjyflow.domain.Period
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.CurrencyRate
import kz.qarjyflow.domain.model.RefreshResult
import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

/** AnalyticsViewModel тесттері (Fake репозиторийлермен). */
@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsViewModelTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    private val zone = ZoneOffset.UTC
    private fun millis(year: Int, month: Int, day: Int): Long =
        LocalDate.of(year, month, day).atStartOfDay(zone).toInstant().toEpochMilli()

    @Test
    fun emptyTransactions_emitsEmptyState() = runTest {
        val vm = AnalyticsViewModel(
            transactionRepository = AnalyticsFakeTxRepo(emptyList()),
            ratesRepository = AnalyticsFakeRatesRepo(),
            settingsRepository = AnalyticsFakeSettingsRepo("KZT"),
            nowProvider = { millis(2026, 12, 25) },
            zoneId = zone
        )
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        assertTrue(vm.uiState.value is AnalyticsUiState.Empty)
        job.cancel()
    }

    @Test
    fun setPeriod_switchesBetweenThisMonthAndAllTime() = runTest {
        val txs = listOf(
            Transaction(1, 20000.0, "KZT", TransactionType.EXPENSE, Category.FOOD, dateMillis = millis(2026, 11, 10))
        )
        val vm = AnalyticsViewModel(
            transactionRepository = AnalyticsFakeTxRepo(txs),
            ratesRepository = AnalyticsFakeRatesRepo(),
            settingsRepository = AnalyticsFakeSettingsRepo("KZT"),
            nowProvider = { millis(2026, 12, 25) },
            zoneId = zone
        )
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        // Осы айда операция жоқ -> Empty
        assertTrue(vm.uiState.value is AnalyticsUiState.Empty)

        // Барлық уақытқа ауысқанда -> Success
        vm.setPeriod(Period.ALL_TIME)
        val state = vm.uiState.value as AnalyticsUiState.Success
        assertEquals(Period.ALL_TIME, state.period)
        assertEquals(20000.0, state.summary.expense, 0.001)

        job.cancel()
    }
}

private class AnalyticsFakeTxRepo(items: List<Transaction>) : TransactionRepository {
    private val flow = MutableStateFlow(items)
    override fun observeTransactions(): Flow<List<Transaction>> = flow.asStateFlow()
    override suspend fun add(transaction: Transaction) {}
    override suspend fun delete(id: Long) {}
}

private class AnalyticsFakeRatesRepo : RatesRepository {
    private val flow = MutableStateFlow(
        listOf(CurrencyRate("USD", 1.0, 0L), CurrencyRate("KZT", 500.0, 0L))
    )
    override fun observeRates(): Flow<List<CurrencyRate>> = flow.asStateFlow()
    override suspend fun refresh(): RefreshResult = RefreshResult.Success(2)
}

private class AnalyticsFakeSettingsRepo(currency: String) : SettingsRepository {
    private val _mainCurrency = MutableStateFlow(currency)
    override val mainCurrency = _mainCurrency.asStateFlow()
    override fun setMainCurrency(code: String) {
        _mainCurrency.value = code
    }

    private val _userName = MutableStateFlow("")
    override val userName = _userName.asStateFlow()
    override fun setUserName(name: String) {
        _userName.value = name
    }
}
