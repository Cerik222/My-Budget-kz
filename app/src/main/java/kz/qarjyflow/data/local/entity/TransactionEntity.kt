package kz.qarjyflow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.TransactionType

/** Room дерекқорындағы операция кестесі. */
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val currency: String,
    val type: TransactionType,
    val category: Category,
    val note: String = "",
    val dateMillis: Long
)
