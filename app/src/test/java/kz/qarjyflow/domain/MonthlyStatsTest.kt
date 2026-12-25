package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

/** MonthlyStats.lastMonths() тесттері. */
class MonthlyStatsTest {

    private val zone = ZoneOffset.UTC
    private val rates = mapOf("USD" to 1.0, "KZT" to 500.0)

    private fun millis(year: Int, month: Int, day: Int): Long =
        LocalDate.of(year, month, day).atStartOfDay(zone).toInstant().toEpochMilli()

    @Test
    fun lastMonths_returnsSixChronologicalBucketsWithTotals() {
        val now = millis(2026, 12, 25)
        val txs = listOf(
            Transaction(1, 200.0, "USD", TransactionType.INCOME, Category.SALARY, dateMillis = millis(2026, 11, 10)),
            Transaction(2, 30000.0, "KZT", TransactionType.EXPENSE, Category.FOOD, dateMillis = millis(2026, 12, 5)),
            Transaction(3, 99999.0, "KZT", TransactionType.EXPENSE, Category.HOUSING, dateMillis = millis(2025, 1, 1))
        )

        val points = MonthlyStats.lastMonths(txs, rates, "KZT", monthsCount = 6, nowMillis = now, zoneId = zone)

        assertEquals(6, points.size)
        assertEquals("07.26", points.first().label)
        assertEquals("11.26", points[4].label)
        assertEquals(100000.0, points[4].income, 0.001)
        assertEquals("12.26", points.last().label)
        assertEquals(30000.0, points.last().expense, 0.001)
    }
}
