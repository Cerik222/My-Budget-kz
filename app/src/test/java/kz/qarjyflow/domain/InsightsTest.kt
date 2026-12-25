package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

/** Insights.generate() тесттері. */
class InsightsTest {

    private val zone = ZoneOffset.UTC

    @Test
    fun generate_buildsTopCategoryGrowthSavingsAndForecast() {
        val now = LocalDate.of(2026, 12, 15).atStartOfDay(zone).toInstant().toEpochMilli()
        val summary = AnalyticsSummary(
            income = 200000.0,
            expense = 150000.0,
            balance = 50000.0,
            categories = listOf(CategoryShare(Category.FOOD, 90000.0, 60f)),
            skippedCount = 0
        )
        val monthly = listOf(
            MonthlyPoint("11.26", 200000.0, 100000.0),
            MonthlyPoint("12.26", 200000.0, 150000.0)
        )

        val insights = Insights.generate(summary, monthly, "KZT", Period.THIS_MONTH, now, zone)

        assertTrue(insights.contains(Insight.TopCategory(Category.FOOD, 60)))
        assertTrue(insights.contains(Insight.ExpenseChange(50)))
        assertTrue(insights.contains(Insight.SavingsRate(25)))
        val forecast = insights.filterIsInstance<Insight.MonthForecast>().first()
        assertEquals(310000.0, forecast.projectedExpense, 0.1)
    }
}
