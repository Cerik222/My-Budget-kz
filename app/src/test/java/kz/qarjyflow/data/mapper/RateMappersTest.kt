package kz.qarjyflow.data.mapper

import kz.qarjyflow.data.local.entity.RateEntity
import kz.qarjyflow.data.remote.dto.RatesResponseDto
import kz.qarjyflow.domain.model.CurrencyRate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** DTO -> RateEntity -> CurrencyRate мапперлерін тексеретін тесттер. */
class RateMappersTest {

    @Test
    fun toEntities_mapsRatesAndConvertsUnixSecondsToMillis() {
        val dto = RatesResponseDto(
            result = "success",
            baseCode = "USD",
            timeLastUpdateUnix = 1_735_084_951L,
            rates = mapOf("USD" to 1.0, "kzt" to 520.5, "EUR" to 0.96)
        )

        val entities = dto.toEntities(fallbackTimeMillis = 999L).associateBy { it.code }

        assertEquals(3, entities.size)
        assertEquals(520.5, entities.getValue("KZT").perUsd, 0.0001)
        assertEquals(1_735_084_951_000L, entities.getValue("KZT").updatedAtMillis)
        assertEquals(0.96, entities.getValue("EUR").perUsd, 0.0001)
    }

    @Test
    fun toEntities_skipsBlankCodesAndInvalidNumbers() {
        val dto = RatesResponseDto(
            result = "success",
            baseCode = "USD",
            timeLastUpdateUnix = 1_700_000_000L,
            rates = mapOf(
                "KZT" to 500.0,
                "" to 10.0,
                "   " to 10.0,
                "ZERO" to 0.0,
                "NEG" to -5.0,
                "NAN" to Double.NaN,
                "INF" to Double.POSITIVE_INFINITY
            )
        )

        val entities = dto.toEntities()

        assertEquals(1, entities.size)
        assertEquals("KZT", entities.first().code)
    }

    @Test
    fun toEntities_usesFallbackTimeWhenTimestampMissing() {
        val dto = RatesResponseDto(
            result = "success",
            baseCode = "USD",
            timeLastUpdateUnix = null,
            rates = mapOf("USD" to 1.0)
        )

        val entities = dto.toEntities(fallbackTimeMillis = 123_456L)

        assertEquals(1, entities.size)
        assertEquals(123_456L, entities.first().updatedAtMillis)
    }

    @Test
    fun toEntities_returnsEmptyListWhenRatesMissing() {
        val dto = RatesResponseDto(result = "error", rates = null)
        assertTrue(dto.toEntities().isEmpty())
    }

    @Test
    fun toDomain_andRoundTrip_preserveAllFields() {
        val entity = RateEntity(
            code = "KZT",
            perUsd = 521.25,
            updatedAtMillis = 1_735_084_951_000L
        )

        val domain = entity.toDomain()
        assertEquals(CurrencyRate("KZT", 521.25, 1_735_084_951_000L), domain)
        assertEquals(entity, domain.toEntity())
        assertEquals(listOf(domain), listOf(entity).toDomain())
    }
}
