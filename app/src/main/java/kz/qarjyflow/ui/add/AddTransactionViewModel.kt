package kz.qarjyflow.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kz.qarjyflow.data.repository.SettingsRepository
import kz.qarjyflow.data.repository.TransactionRepository
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.Currencies
import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.domain.model.TransactionType
import kz.qarjyflow.util.cleanNote
import kz.qarjyflow.util.isValidCurrencyCode
import kz.qarjyflow.util.toAmountOrNull

/** Сома өрісіндегі валидация қатесі. */
enum class AmountError {
    EMPTY,
    NOT_POSITIVE
}

/** Операция қосу формасының күйі. */
data class AddTransactionUiState(
    val type: TransactionType = TransactionType.EXPENSE,
    val amountInput: String = "",
    val currency: String = Currencies.DEFAULT,
    val category: Category = Category.FOOD,
    val note: String = "",
    val amountError: AmountError? = null,
    val categoryError: Boolean = false,
    val isSaving: Boolean = false
)

/** Операция қосу экранындағы бір реттік оқиға. */
sealed interface AddTransactionEvent {
    data object Saved : AddTransactionEvent
}

/** Операция қосу экранының ViewModel-і: валидация және сақтау. */
class AddTransactionViewModel(
    private val transactionRepository: TransactionRepository,
    settingsRepository: SettingsRepository,
    private val nowProvider: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val initialCurrency = settingsRepository.mainCurrency.value
        .takeIf { it.isValidCurrencyCode() }
        ?: Currencies.DEFAULT

    private val _uiState = MutableStateFlow(
        AddTransactionUiState(
            currency = initialCurrency,
            category = Category.forType(TransactionType.EXPENSE).first()
        )
    )
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<AddTransactionEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<AddTransactionEvent> = _events.asSharedFlow()

    fun onTypeChange(type: TransactionType) {
        _uiState.update { state ->
            val updatedCategory = if (state.category.type == type) {
                state.category
            } else {
                Category.forType(type).first()
            }
            state.copy(
                type = type,
                category = updatedCategory,
                categoryError = false
            )
        }
    }

    fun onAmountChange(input: String) {
        _uiState.update { it.copy(amountInput = input, amountError = null) }
    }

    fun onCurrencyChange(code: String) {
        if (!code.isValidCurrencyCode()) return
        _uiState.update { it.copy(currency = code.trim().uppercase()) }
    }

    fun onCategoryChange(category: Category) {
        _uiState.update { it.copy(category = category, categoryError = false) }
    }

    fun onNoteChange(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    /** Өрістерді тексеріп, дұрыс болса операцияны репозиторийге сақтайды. */
    fun save() {
        val state = _uiState.value
        if (state.isSaving) return

        val amountError = when {
            state.amountInput.isBlank() -> AmountError.EMPTY
            else -> {
                val parsed = state.amountInput.toAmountOrNull()
                if (parsed == null || parsed <= 0.0) AmountError.NOT_POSITIVE else null
            }
        }
        val categoryMismatch = state.category.type != state.type

        if (amountError != null || categoryMismatch) {
            _uiState.update {
                it.copy(
                    amountError = amountError,
                    categoryError = categoryMismatch
                )
            }
            return
        }

        val amount = state.amountInput.toAmountOrNull() ?: return
        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            try {
                transactionRepository.add(
                    Transaction(
                        amount = amount,
                        currency = state.currency,
                        type = state.type,
                        category = state.category,
                        note = state.note.cleanNote(),
                        dateMillis = nowProvider()
                    )
                )
                _events.emit(AddTransactionEvent.Saved)
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }
}
