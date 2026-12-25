package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.CurrencyRate

/**
 * Валюта айырбастау. Таза Kotlin: Android-ға тәуелді емес, сондықтан JUnit-пен оңай тексеріледі.
 *
 * Барлық бағам USD-ге қатысты сақталады (1 USD = perUsd бірлік).
 * Сондықтан кез келген екі валютаны USD арқылы айырбастаймыз:
 *   сома (from) → USD:  amount / rates[from]
 *   USD → to:           ... * rates[to]
 */
object CurrencyConverter {

    /** Айырбасталған соманы қайтарады. Бағамның бірі жоқ болса, null. */
    fun convert(amount: Double, from: String, to: String, rates: Map<String, Double>): Double? {
        if (from == to) return amount
        val fromRate = rates[from] ?: return null
        val toRate = rates[to] ?: return null
        if (fromRate <= 0.0) return null // нөлге бөлмеу үшін
        return amount / fromRate * toRate
    }

    /** RatesRepository беретін тізімді convert() күтетін Map-қа айналдырады. */
    fun ratesMap(rates: List<CurrencyRate>): Map<String, Double> =
        rates.associate { it.code to it.perUsd }
}
