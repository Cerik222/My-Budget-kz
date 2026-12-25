package kz.qarjyflow.ui.home

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kz.qarjyflow.MainDispatcherRule
import kz.qarjyflow.data.repository.RatesRepository
import kz.qarjyflow.data.repository.SettingsRepository
import kz.qarjyflow.data.repository.TransactionRepository
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.CurrencyRate
import kz.qarjyflow.domain.model.RefreshResult
import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** HomeViewModel логикасын Fake репозиторийлермен тексеру. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    @Test
    fun uiState_calculatesBalanceInMainCurrencyAndCountsSkipped() = runTest {
        val txRepo = FakeTransactionRepository(
            listOf(
                Transaction(1, 100.0, "USD", TransactionType.INCOME, Category.SALARY, dateMillis = 200L),
                Transaction(2, 15000.0, "KZT", TransactionType.EXPENSE, Category.FOOD, dateMillis = 150L),
                Transaction(3, 50.0, "UNKNOWN", TransactionType.EXPENSE, Category.SHOPPING, dateMillis = 100L)
            )
        )
        val ratesRepo = FakeRatesRepository(
            listOf(
                CurrencyRate("USD", 1.0, 0L),
                CurrencyRate("KZT", 500.0, 0L)
            )
        )
        val settingsRepo = FakeSettingsRepository("KZT")

        val vm = HomeViewModel(txRepo, ratesRepo, settingsRepo)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        val state = vm.uiState.value as HomeUiState.Success
        assertEquals(50000.0, state.income, 0.001)
        assertEquals(15000.0, state.expense, 0.001)
        assertEquals(35000.0, state.balance, 0.001)
        assertEquals("KZT", state.mainCurrency)
        assertEquals(1, state.skippedCount)
        assertEquals(3, state.items.size)

        collectJob.cancel()
    }

    @Test
    fun deleteAndRestore_updatesItemsAndEmitsUndoEvent() = runTest {
        val tx = Transaction(1, 5000.0, "KZT", TransactionType.EXPENSE, Category.FOOD, dateMillis = 100L)
        val txRepo = FakeTransactionRepository(listOf(tx))
        val ratesRepo = FakeRatesRepository(listOf(CurrencyRate("KZT", 500.0, 0L)))
        val settingsRepo = FakeSettingsRepository("KZT")

        val vm = HomeViewModel(txRepo, ratesRepo, settingsRepo)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        val receivedEvents = mutableListOf<HomeEvent>()
        val eventJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.events.collect { receivedEvents.add(it) }
        }

        vm.deleteTransaction(tx)
        val afterDelete = vm.uiState.value as HomeUiState.Success
        assertTrue(afterDelete.items.isEmpty())
        assertEquals(HomeEvent.ShowUndoDelete(tx), receivedEvents.first())

        vm.restoreTransaction(tx)
        val afterRestore = vm.uiState.value as HomeUiState.Success
        assertEquals(1, afterRestore.items.size)
        assertEquals(5000.0, afterRestore.expense, 0.001)

        eventJob.cancel()
        collectJob.cancel()
    }

    @Test
    fun mainCurrencyChange_recalculatesBalance() = runTest {
        val txRepo = FakeTransactionRepository(
            listOf(
                Transaction(1, 50000.0, "KZT", TransactionType.INCOME, Category.SALARY, dateMillis = 100L)
            )
        )
        val ratesRepo = FakeRatesRepository(
            listOf(
                CurrencyRate("USD", 1.0, 0L),
                CurrencyRate("KZT", 500.0, 0L)
            )
        )
        val settingsRepo = FakeSettingsRepository("KZT")

        val vm = HomeViewModel(txRepo, ratesRepo, settingsRepo)
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        settingsRepo.setMainCurrency("USD")
        val state = vm.uiState.first { it is HomeUiState.Success && it.mainCurrency == "USD" } as HomeUiState.Success
        assertEquals(100.0, state.balance, 0.001)

        collectJob.cancel()
    }
}

private class FakeTransactionRepository(
    initial: List<Transaction> = emptyList()
) : TransactionRepository {
    private val flow = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0L) + 1L

    override fun observeTransactions(): Flow<List<Transaction>> = flow.asStateFlow()

    override suspend fun add(transaction: Transaction) {
        val id = if (transaction.id == 0L) nextId++ else transaction.id
        flow.update { old -> old.filterNot { it.id == id } + transaction.copy(id = id) }
    }

    override suspend fun delete(id: Long) {
        flow.update { old -> old.filterNot { it.id == id } }
    }
}

private class FakeRatesRepository(
    initial: List<CurrencyRate>
) : RatesRepository {
    private val flow = MutableStateFlow(initial)
    override fun observeRates(): Flow<List<CurrencyRate>> = flow.asStateFlow()
    override suspend fun refresh(): RefreshResult = RefreshResult.Success(flow.value.size)
}

private class FakeSettingsRepository(
    initialCurrency: String
) : SettingsRepository {
    private val _mainCurrency = MutableStateFlow(initialCurrency)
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
