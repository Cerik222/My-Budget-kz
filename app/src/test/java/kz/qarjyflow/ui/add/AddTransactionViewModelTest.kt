package kz.qarjyflow.ui.add

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kz.qarjyflow.MainDispatcherRule
import kz.qarjyflow.data.repository.SettingsRepository
import kz.qarjyflow.data.repository.TransactionRepository
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** AddTransactionViewModel валидациясы мен сақтауын тексеру. */
@OptIn(ExperimentalCoroutinesApi::class)
class AddTransactionViewModelTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    @Test
    fun save_emptyAmount_setsEmptyErrorAndDoesNotSave() = runTest {
        val repo = RecordingTransactionRepository()
        val vm = AddTransactionViewModel(repo, StubSettings("KZT"), nowProvider = { 1000L })

        vm.save()

        assertEquals(AmountError.EMPTY, vm.uiState.value.amountError)
        assertTrue(repo.added.isEmpty())
    }

    @Test
    fun save_zeroOrNegativeAmount_setsNotPositiveError() = runTest {
        val repo = RecordingTransactionRepository()
        val vm = AddTransactionViewModel(repo, StubSettings("KZT"), nowProvider = { 1000L })

        vm.onAmountChange("0")
        vm.save()
        assertEquals(AmountError.NOT_POSITIVE, vm.uiState.value.amountError)

        vm.onAmountChange("-500")
        vm.save()
        assertEquals(AmountError.NOT_POSITIVE, vm.uiState.value.amountError)
        assertTrue(repo.added.isEmpty())
    }

    @Test
    fun onTypeChange_switchesCategoryToMatchingType() {
        val repo = RecordingTransactionRepository()
        val vm = AddTransactionViewModel(repo, StubSettings("KZT"))

        assertEquals(TransactionType.EXPENSE, vm.uiState.value.type)
        assertEquals(TransactionType.EXPENSE, vm.uiState.value.category.type)

        vm.onTypeChange(TransactionType.INCOME)
        assertEquals(TransactionType.INCOME, vm.uiState.value.type)
        assertEquals(TransactionType.INCOME, vm.uiState.value.category.type)
    }

    @Test
    fun save_validInput_savesTransactionAndEmitsSavedEvent() = runTest {
        val repo = RecordingTransactionRepository()
        val vm = AddTransactionViewModel(repo, StubSettings("KZT"), nowProvider = { 9999L })

        val events = mutableListOf<AddTransactionEvent>()
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.events.collect { events.add(it) }
        }

        vm.onTypeChange(TransactionType.INCOME)
        vm.onCategoryChange(Category.SALARY)
        vm.onAmountChange("150 000,50")
        vm.onCurrencyChange("USD")
        vm.onNoteChange("  Желтоқсан   жалақысы  ")
        vm.save()

        assertNull(vm.uiState.value.amountError)
        assertEquals(1, repo.added.size)
        val saved = repo.added.first()
        assertEquals(150000.5, saved.amount, 0.0001)
        assertEquals("USD", saved.currency)
        assertEquals(TransactionType.INCOME, saved.type)
        assertEquals(Category.SALARY, saved.category)
        assertEquals("Желтоқсан жалақысы", saved.note)
        assertEquals(9999L, saved.dateMillis)
        assertEquals(listOf(AddTransactionEvent.Saved), events)

        job.cancel()
    }
}

private class RecordingTransactionRepository : TransactionRepository {
    val added = mutableListOf<Transaction>()
    private val flow = MutableStateFlow<List<Transaction>>(emptyList())

    override fun observeTransactions(): Flow<List<Transaction>> = flow.asStateFlow()

    override suspend fun add(transaction: Transaction) {
        added.add(transaction)
        flow.value = added.toList()
    }

    override suspend fun delete(id: Long) {
        added.removeAll { it.id == id }
        flow.value = added.toList()
    }
}

private class StubSettings(initialCurrency: String) : SettingsRepository {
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
