package kz.qarjyflow.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kz.qarjyflow.data.repository.RatesRepository
import kz.qarjyflow.data.repository.SettingsRepository
import kz.qarjyflow.data.repository.TransactionRepository
import kz.qarjyflow.domain.CurrencyConverter
import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.domain.model.TransactionType

/** Басты экранның күйі. */
sealed class HomeUiState {
    data object Loading : HomeUiState()
    data class Success(
        val balance: Double,
        val income: Double,
        val expense: Double,
        val mainCurrency: String,
        val items: List<Transaction>,
        val skippedCount: Int
    ) : HomeUiState()
}

/** Басты экрандағы бір реттік оқиғалар (мысалы, Snackbar). */
sealed interface HomeEvent {
    data class ShowUndoDelete(val deleted: Transaction) : HomeEvent
}

/**
 * Басты экранның ViewModel-і.
 * Операциялар, бағамдар және негізгі валюта ағындарын combine арқылы біріктіріп,
 * баланс пен кіріс/шығысты негізгі валютада есептейді.
 */
class HomeViewModel(
    private val transactionRepository: TransactionRepository,
    ratesRepository: RatesRepository,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val _events = MutableSharedFlow<HomeEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<HomeEvent> = _events.asSharedFlow()

    val uiState: StateFlow<HomeUiState> = combine(
        transactionRepository.observeTransactions(),
        ratesRepository.observeRates(),
        settingsRepository.mainCurrency
    ) { transactions, rates, mainCurrency ->
        val ratesMap = CurrencyConverter.ratesMap(rates)
        var totalIncome = 0.0
        var totalExpense = 0.0
        var skipped = 0

        transactions.forEach { tx ->
            val converted = CurrencyConverter.convert(
                amount = tx.amount,
                from = tx.currency,
                to = mainCurrency,
                rates = ratesMap
            )
            if (converted == null) {
                skipped++
            } else {
                when (tx.type) {
                    TransactionType.INCOME -> totalIncome += converted
                    TransactionType.EXPENSE -> totalExpense += converted
                }
            }
        }

        HomeUiState.Success(
            balance = totalIncome - totalExpense,
            income = totalIncome,
            expense = totalExpense,
            mainCurrency = mainCurrency,
            items = transactions,
            skippedCount = skipped
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState.Loading
    )

    /** Операцияны өшіру және «Қайтару» хабарламасын жіберу. */
    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            transactionRepository.delete(transaction.id)
            _events.emit(HomeEvent.ShowUndoDelete(transaction))
        }
    }

    /** Өшірілген операцияны қайта қалпына келтіру. */
    fun restoreTransaction(transaction: Transaction) {
        viewModelScope.launch {
            transactionRepository.add(transaction)
        }
    }
}
