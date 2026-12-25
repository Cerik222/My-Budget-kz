package kz.qarjyflow.util

import kz.qarjyflow.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneOffset

/** util/Extensions.kt функцияларын тексеру. */
class ExtensionsTest {

    @Test
    fun toAmountOrNull_parsesSpacesAndComma() {
        assertEquals(1000.5, "1 000,50".toAmountOrNull()!!, 0.0001)
        assertEquals(2500.0, "2500".toAmountOrNull()!!, 0.0001)
        assertEquals(12.75, " 12.75 ".toAmountOrNull()!!, 0.0001)
    }

    @Test
    fun toAmountOrNull_returnsNullForInvalidInput() {
        assertNull("".toAmountOrNull())
        assertNull("   ".toAmountOrNull())
        assertNull("abc".toAmountOrNull())
        assertNull("12.3.4".toAmountOrNull())
    }

    @Test
    fun formatMoney_formatsWholeAndDecimalAmounts() {
        assertEquals("15 000 ₸", 15000.0.formatMoney("KZT"))
        assertEquals("1 250.50 $", 1250.5.formatMoney("USD"))
        assertEquals("99 €", 99.0.formatMoney("EUR"))
        assertEquals("500 CNY", 500.0.formatMoney("CNY"))
    }

    @Test
    fun formatSignedMoney_addsCorrectSign() {
        assertEquals("+50 000 ₸", 50000.0.formatSignedMoney(TransactionType.INCOME, "KZT"))
        assertEquals("-3 200 ₸", 3200.0.formatSignedMoney(TransactionType.EXPENSE, "KZT"))
    }

    @Test
    fun toDateText_formatsUtcTimestamp() {
        // 2026-12-25T00:00:00Z
        val millis = 1798156800000L
        assertEquals("25.12.2026", millis.toDateText(ZoneOffset.UTC))
    }

    @Test
    fun isValidCurrencyCode_validatesSupportedCurrencies() {
        assertTrue("KZT".isValidCurrencyCode())
        assertTrue("usd".isValidCurrencyCode())
        assertTrue(" eur ".isValidCurrencyCode())
        assertFalse("XYZ".isValidCurrencyCode())
        assertFalse("".isValidCurrencyCode())
    }

    @Test
    fun cleanNote_trimsAndLimitsLength() {
        assertEquals("Түскі ас", "   Түскі    ас  ".cleanNote())
        assertEquals("abcde", "abcdefgh".cleanNote(maxLength = 5))
    }
}
