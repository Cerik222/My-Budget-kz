package kz.qarjyflow.data.mapper

import kz.qarjyflow.data.local.entity.TransactionEntity
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.Transaction
import kz.qarjyflow.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

/** Transaction <-> TransactionEntity мапперлерін тексеру. */
class MappersTest {

    @Test
    fun toEntity_mapsAllFieldsCorrectly() {
        val domain = Transaction(
            id = 7L,
            amount = 15500.5,
            currency = "KZT",
            type = TransactionType.EXPENSE,
            category = Category.FOOD,
            note = "Түскі ас",
            dateMillis = 1_700_000_000_000L
        )

        val entity = domain.toEntity()

        assertEquals(7L, entity.id)
        assertEquals(15500.5, entity.amount, 0.0001)
        assertEquals("KZT", entity.currency)
        assertEquals(TransactionType.EXPENSE, entity.type)
        assertEquals(Category.FOOD, entity.category)
        assertEquals("Түскі ас", entity.note)
        assertEquals(1_700_000_000_000L, entity.dateMillis)
    }

    @Test
    fun toDomain_mapsAllFieldsCorrectly() {
        val entity = TransactionEntity(
            id = 12L,
            amount = 250.0,
            currency = "USD",
            type = TransactionType.INCOME,
            category = Category.SALARY,
            note = "Жалақы",
            dateMillis = 1_710_000_000_000L
        )

        val domain = entity.toDomain()

        assertEquals(12L, domain.id)
        assertEquals(250.0, domain.amount, 0.0001)
        assertEquals("USD", domain.currency)
        assertEquals(TransactionType.INCOME, domain.type)
        assertEquals(Category.SALARY, domain.category)
        assertEquals("Жалақы", domain.note)
        assertEquals(1_710_000_000_000L, domain.dateMillis)
    }

    @Test
    fun roundTrip_entityToDomainAndBack_preservesData() {
        val original = Transaction(
            id = 3L,
            amount = 4200.0,
            currency = "KZT",
            type = TransactionType.EXPENSE,
            category = Category.TRANSPORT,
            note = "Автобус",
            dateMillis = 1_720_000_000_000L
        )

        assertEquals(original, original.toEntity().toDomain())
    }
}
