package kz.qarjyflow.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kz.qarjyflow.data.local.dao.TransactionDao
import kz.qarjyflow.data.mapper.toDomain
import kz.qarjyflow.data.mapper.toEntity
import kz.qarjyflow.domain.model.Transaction

/** Room негізіндегі offline-first операциялар репозиторийі. */
class OfflineTransactionRepository(
    private val dao: TransactionDao
) : TransactionRepository {

    override fun observeTransactions(): Flow<List<Transaction>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun add(transaction: Transaction) {
        dao.insert(transaction.toEntity())
    }

    override suspend fun delete(id: Long) {
        dao.deleteById(id)
    }
}
