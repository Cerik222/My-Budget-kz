package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.domain.model.TransactionType
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

/** Аналитика кезеңі. */
enum class Period {
    THIS_MONTH,
    ALL_TIME
}

/** Бір санат бойынша шығыс үлесі. */
data class CategoryShare(
    val category: Category,
    val amount: Double,
    val percent: Float
)

/** Таңдалған кезеңнің аналитика қорытындысы. */
data class AnalyticsSummary(
    val income: Double,
    val expense: Double,
    val balance: Double,
    val categories: List<CategoryShare>,
    val skippedCount: Int
)

/**
 * Санат бойынша аналитика (таза Kotlin).
 * Шығыстарды санатқа бөлу үшін groupingBy { it.category }.fold(...) қолданады.
 */
object Analytics {

    fun calculate(
        transactions: List<Transaction>,
        rates: Map<String, Double>,
        mainCurrency: String,
        period: Period,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): AnalyticsSummary {
        val currentMonth = Instant.ofEpochMilli(nowMillis).atZone(zoneId).let {
            YearMonth.of(it.year, it.month)
        }

        val filtered = when (period) {
            Period.ALL_TIME -> transactions
            Period.THIS_MONTH -> transactions.filter { tx ->
                val txDate = Instant.ofEpochMilli(tx.dateMillis).atZone(zoneId)
                YearMonth.of(txDate.year, txDate.month) == currentMonth
            }
        }

        var income = 0.0
        var expense = 0.0
        var skipped = 0
        val convertedExpenses = mutableListOf<Pair<Category, Double>>()

        filtered.forEach { tx ->
            val converted = CurrencyConverter.convert(tx.amount, tx.currency, mainCurrency, rates)
            if (converted == null) {
                skipped++
            } else {
                when (tx.type) {
                    TransactionType.INCOME -> income += converted
                    TransactionType.EXPENSE -> {
                        expense += converted
                        convertedExpenses.add(tx.category to converted)
                    }
                }
            }
        }

        // Санат бойынша топтастырып қосу (groupingBy)
        val totalsByCategory: Map<Category, Double> = convertedExpenses
            .groupingBy { it.first }
            .fold(0.0) { acc, (_, amount) -> acc + amount }

        val shares = totalsByCategory
            .entries
            .sortedByDescending { it.value }
            .map { (category, amount) ->
                val percent = if (expense > 0.0) ((amount / expense) * 100.0).toFloat() else 0f
                CategoryShare(category = category, amount = amount, percent = percent)
            }

        return AnalyticsSummary(
            income = income,
            expense = expense,
            balance = income - expense,
            categories = shares,
            skippedCount = skipped
        )
    }
}
