package kz.qarjyflow.data.stub

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kz.qarjyflow.data.repository.TransactionRepository
import kz.qarjyflow.domain.model.Transaction

/**
 * УАҚЫТША. Операцияларды тек жадта сақтайды, қолданба жабылса жоғалады.
 * Басқалар Бақытбектің Room-ын күтпей-ақ өз экрандарын тексере алуы үшін керек.
 * Бақытбек OfflineTransactionRepository-ді қосқаннан кейін бұл файлды өшіреді.
 */
class InMemoryTransactionRepository : TransactionRepository {

    private val items = MutableStateFlow<List<Transaction>>(emptyList())
    private var nextId = 1L

    override fun observeTransactions(): Flow<List<Transaction>> = items.asStateFlow()

    override suspend fun add(transaction: Transaction) {
        val withId = transaction.copy(id = nextId++)
        items.update { old -> (old + withId).sortedByDescending { it.dateMillis } }
    }

    override suspend fun delete(id: Long) {
        items.update { old -> old.filterNot { it.id == id } }
    }
}
