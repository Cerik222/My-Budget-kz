package kz.qarjyflow.data.local

import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

/** Converters дұрыс түрлендіретінін тексеру. */
class ConvertersTest {

    private val converters = Converters()

    @Test
    fun transactionType_roundTrip_returnsSameValue() {
        TransactionType.entries.forEach { type ->
            val raw = converters.fromTransactionType(type)
            assertEquals(type, converters.toTransactionType(raw))
        }
    }

    @Test
    fun category_roundTrip_returnsSameValue() {
        Category.entries.forEach { category ->
            val raw = converters.fromCategory(category)
            assertEquals(category, converters.toCategory(raw))
        }
    }
}
