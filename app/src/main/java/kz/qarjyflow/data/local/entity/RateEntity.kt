package kz.qarjyflow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Room дерекқорындағы валюта бағамдары кестесі (1 USD = perUsd бірлік). */
@Entity(tableName = "rates")
data class RateEntity(
    @PrimaryKey
    val code: String,
    val perUsd: Double,
    val updatedAtMillis: Long
)
