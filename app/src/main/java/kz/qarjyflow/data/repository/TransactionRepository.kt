package kz.qarjyflow.data.repository

import kotlinx.coroutines.flow.Flow
import kz.qarjyflow.domain.model.Transaction

/**
 * Операциялар репозиторийі (келісім). ViewModel тек осы интерфейсті біледі.
 *
 * Қазір AppContainer-де уақытша InMemoryTransactionRepository тұр.
 * Бақытбек Room негізіндегі OfflineTransactionRepository жасап, оны ауыстырады.
 * Интерфейсті өзгерту керек болса, алдымен командаға айтыңыз (TEAM.md).
 */
interface TransactionRepository {
    fun observeTransactions(): Flow<List<Transaction>>
    suspend fun add(transaction: Transaction)
    suspend fun delete(id: Long)
}
