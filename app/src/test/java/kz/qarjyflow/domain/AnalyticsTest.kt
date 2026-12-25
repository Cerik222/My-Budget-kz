package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

/** Analytics.calculate() (groupingBy, пайыздар, кезең сүзгісі) тесттері. */
class AnalyticsTest {

    private val zone = ZoneOffset.UTC
    private val rates = mapOf("USD" to 1.0, "KZT" to 500.0)

    private fun millis(year: Int, month: Int, day: Int): Long =
        LocalDate.of(year, month, day).atStartOfDay(zone).toInstant().toEpochMilli()

    @Test
    fun calculate_groupsExpensesByCategoryWithPercentagesSortedDescending() {
        val now = millis(2026, 12, 25)
        val txs = listOf(
            Transaction(1, 100.0, "USD", TransactionType.INCOME, Category.SALARY, dateMillis = millis(2026, 12, 5)),
            Transaction(2, 15000.0, "KZT", TransactionType.EXPENSE, Category.FOOD, dateMillis = millis(2026, 12, 10)),
            Transaction(3, 5000.0, "KZT", TransactionType.EXPENSE, Category.FOOD, dateMillis = millis(2026, 12, 12)),
            Transaction(4, 10000.0, "KZT", TransactionType.EXPENSE, Category.TRANSPORT, dateMillis = millis(2026, 12, 14)),
            Transaction(5, 20.0, "UNKNOWN", TransactionType.EXPENSE, Category.SHOPPING, dateMillis = millis(2026, 12, 15))
        )

        val summary = Analytics.calculate(txs, rates, "KZT", Period.THIS_MONTH, now, zone)

        assertEquals(50000.0, summary.income, 0.001)
        assertEquals(30000.0, summary.expense, 0.001)
        assertEquals(20000.0, summary.balance, 0.001)
        assertEquals(1, summary.skippedCount)
        assertEquals(2, summary.categories.size)
        assertEquals(Category.FOOD, summary.categories[0].category)
        assertEquals(20000.0, summary.categories[0].amount, 0.001)
        assertEquals(66.67f, summary.categories[0].percent, 0.1f)
        assertEquals(Category.TRANSPORT, summary.categories[1].category)
        assertEquals(33.33f, summary.categories[1].percent, 0.1f)
    }

    @Test
    fun calculate_periodFilter_separatesThisMonthAndAllTime() {
        val now = millis(2026, 12, 25)
        val txs = listOf(
            Transaction(1, 10000.0, "KZT", TransactionType.EXPENSE, Category.FOOD, dateMillis = millis(2026, 12, 10)),
            Transaction(2, 40000.0, "KZT", TransactionType.EXPENSE, Category.HOUSING, dateMillis = millis(2026, 11, 20))
        )

        val thisMonth = Analytics.calculate(txs, rates, "KZT", Period.THIS_MONTH, now, zone)
        val allTime = Analytics.calculate(txs, rates, "KZT", Period.ALL_TIME, now, zone)

        assertEquals(10000.0, thisMonth.expense, 0.001)
        assertEquals(50000.0, allTime.expense, 0.001)
        assertEquals(2, allTime.categories.size)
    }
}
