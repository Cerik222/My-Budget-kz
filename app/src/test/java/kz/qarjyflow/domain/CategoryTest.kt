package kz.qarjyflow.domain

import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.TransactionType
import org.junit.Assert.assertTrue
import org.junit.Test

/** Үлгі тест: тесттер жұмыс істейтінін тексеру үшін. Әр қатысушы өз тесттерін қосады. */
class CategoryTest {

    @Test
    fun forType_returnsOnlyCategoriesOfThatType() {
        val expenses = Category.forType(TransactionType.EXPENSE)
        assertTrue(expenses.isNotEmpty())
        assertTrue(expenses.all { it.type == TransactionType.EXPENSE })
    }
}
