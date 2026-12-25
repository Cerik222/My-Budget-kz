package kz.qarjyflow.data.mapper

import kz.qarjyflow.data.local.entity.RateEntity
import kz.qarjyflow.data.remote.dto.RatesResponseDto
import kz.qarjyflow.domain.model.CurrencyRate

/**
 * API жауабын (DTO) Room кестесінің жазбаларына (Entity) айналдырады.
 * API уақытты секундпен береді, сондықтан 1000-ға көбейтіп миллисекундқа ауыстырамыз.
 */
fun RatesResponseDto.toEntities(
    fallbackTimeMillis: Long = System.currentTimeMillis()
): List<RateEntity> {
    val rawRates = rates ?: return emptyList()
    val updatedAtMillis = timeLastUpdateUnix
        ?.takeIf { it > 0L }
        ?.times(1000L)
        ?: fallbackTimeMillis

    return rawRates.mapNotNull { (rawCode, value) ->
        val normalizedCode = rawCode.trim().uppercase()
        if (normalizedCode.isEmpty() || !value.isFinite() || value <= 0.0) {
            null
        } else {
            RateEntity(
                code = normalizedCode,
                perUsd = value,
                updatedAtMillis = updatedAtMillis
            )
        }
    }
}

/** Room Entity-ді бизнес-логика моделіне (CurrencyRate) айналдыру. */
fun RateEntity.toDomain(): CurrencyRate = CurrencyRate(
    code = code,
    perUsd = perUsd,
    updatedAtMillis = updatedAtMillis
)

/** Бизнес-логика моделін Room Entity-ге айналдыру. */
fun CurrencyRate.toEntity(): RateEntity = RateEntity(
    code = code,
    perUsd = perUsd,
    updatedAtMillis = updatedAtMillis
)

/** Entity тізімін домендік CurrencyRate тізіміне айналдыру. */
fun List<RateEntity>.toDomain(): List<CurrencyRate> = map { it.toDomain() }
