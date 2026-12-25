package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.Category
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import kotlin.math.roundToInt

/** Қаржылық кеңес түрлері. */
sealed class Insight {
    data class TopCategory(val category: Category, val percent: Int) : Insight()
    data class ExpenseChange(val percentChange: Int) : Insight()
    data class SavingsRate(val percent: Int) : Insight()
    data class MonthForecast(val projectedExpense: Double, val currency: String) : Insight()
}

/**
 * Аналитика негізінде автоматты кеңестер жасау:
 * ең үлкен санат, өткен аймен салыстыру, жинақ үлесі, ай соңына болжам.
 */
object Insights {

    fun generate(
        summary: AnalyticsSummary,
        monthlyPoints: List<MonthlyPoint>,
        mainCurrency: String,
        period: Period,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): List<Insight> {
        val result = mutableListOf<Insight>()

        // 1. Ең үлкен шығыс санаты
        summary.categories.firstOrNull()?.let { top ->
            result.add(Insight.TopCategory(top.category, top.percent.roundToInt()))
        }

        // 2. Өткен аймен салыстырғандағы шығыс өзгерісі
        if (monthlyPoints.size >= 2) {
            val prevExpense = monthlyPoints[monthlyPoints.lastIndex - 1].expense
            val currExpense = monthlyPoints.last().expense
            if (prevExpense > 0.0 && currExpense > 0.0) {
                val change = (((currExpense - prevExpense) / prevExpense) * 100.0).roundToInt()
                if (change != 0) {
                    result.add(Insight.ExpenseChange(change))
                }
            }
        }

        // 3. Жинақ үлесі
        if (summary.income > 0.0) {
            val savingsPercent = (((summary.income - summary.expense) / summary.income) * 100.0).roundToInt()
            result.add(Insight.SavingsRate(savingsPercent))
        }

        // 4. Ай соңына дейінгі шығыс болжамы (тек осы ай үшін)
        if (period == Period.THIS_MONTH && summary.expense > 0.0) {
            val nowDate = Instant.ofEpochMilli(nowMillis).atZone(zoneId)
            val dayOfMonth = nowDate.dayOfMonth
            val totalDays = YearMonth.of(nowDate.year, nowDate.month).lengthOfMonth()
            if (dayOfMonth in 1 until totalDays) {
                val projected = (summary.expense / dayOfMonth) * totalDays
                result.add(Insight.MonthForecast(projected, mainCurrency))
            }
        }

        return result
    }
}
