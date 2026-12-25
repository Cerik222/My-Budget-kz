package kz.qarjyflow.data.mapper

import kz.qarjyflow.data.local.entity.TransactionEntity
import kz.qarjyflow.domain.model.Transaction

/** Room Entity-ді бизнес-логика моделіне айналдыру. */
fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    amount = amount,
    currency = currency,
    type = type,
    category = category,
    note = note,
    dateMillis = dateMillis
)

/** Бизнес-логика моделін Room Entity-ге айналдыру. */
fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    amount = amount,
    currency = currency,
    type = type,
    category = category,
    note = note,
    dateMillis = dateMillis
)
