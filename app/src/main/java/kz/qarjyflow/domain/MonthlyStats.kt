package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.domain.model.TransactionType
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Бір айдың кіріс/шығыс нүктесі (баған графигі үшін). */
data class MonthlyPoint(
    val label: String,
    val income: Double,
    val expense: Double
)

/** Соңғы N айдың (әдепкі 6 ай) кіріс және шығыс статистикасы. */
object MonthlyStats {

    private val labelFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MM.yy")

    fun lastMonths(
        transactions: List<Transaction>,
        rates: Map<String, Double>,
        mainCurrency: String,
        monthsCount: Int = 6,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<MonthlyPoint> {
        if (monthsCount <= 0) return emptyList()

        val currentMonth = Instant.ofEpochMilli(nowMillis).atZone(zoneId).let {
            YearMonth.of(it.year, it.month)
        }
        val months = (monthsCount - 1 downTo 0).map { offset ->
            currentMonth.minusMonths(offset.toLong())
        }

        val incomeByMonth = mutableMapOf<YearMonth, Double>()
        val expenseByMonth = mutableMapOf<YearMonth, Double>()

        transactions.forEach { tx ->
            val txDate = Instant.ofEpochMilli(tx.dateMillis).atZone(zoneId)
            val ym = YearMonth.of(txDate.year, txDate.month)
            if (ym !in months) return@forEach

            val converted = CurrencyConverter.convert(tx.amount, tx.currency, mainCurrency, rates)
                ?: return@forEach

            when (tx.type) {
                TransactionType.INCOME -> incomeByMonth[ym] = (incomeByMonth[ym] ?: 0.0) + converted
                TransactionType.EXPENSE -> expenseByMonth[ym] = (expenseByMonth[ym] ?: 0.0) + converted
            }
        }

        return months.map { ym ->
            MonthlyPoint(
                label = ym.format(labelFormatter),
                income = incomeByMonth[ym] ?: 0.0,
                expense = expenseByMonth[ym] ?: 0.0
            )
        }
    }
}
