package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.CurrencyRate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CurrencyConverterTest {

    private val rates = mapOf("USD" to 1.0, "KZT" to 500.0, "EUR" to 0.5)

    @Test
    fun sameCurrency_returnsSameAmount() {
        assertEquals(100.0, CurrencyConverter.convert(100.0, "KZT", "KZT", rates)!!, 0.0001)
    }

    @Test
    fun usdToKzt_multipliesByRate() {
        assertEquals(5000.0, CurrencyConverter.convert(10.0, "USD", "KZT", rates)!!, 0.0001)
    }

    @Test
    fun eurToKzt_goesThroughUsd() {
        // 1 EUR = 2 USD = 1000 KZT
        assertEquals(1000.0, CurrencyConverter.convert(1.0, "EUR", "KZT", rates)!!, 0.0001)
    }

    @Test
    fun unknownCurrency_returnsNull() {
        assertNull(CurrencyConverter.convert(1.0, "GBP", "KZT", rates))
        assertNull(CurrencyConverter.convert(1.0, "KZT", "GBP", rates))
    }

    @Test
    fun ratesMap_buildsMapFromList() {
        val list = listOf(CurrencyRate("USD", 1.0, 0L), CurrencyRate("KZT", 500.0, 0L))
        assertEquals(mapOf("USD" to 1.0, "KZT" to 500.0), CurrencyConverter.ratesMap(list))
    }
}
