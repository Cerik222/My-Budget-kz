package kz.qarjyflow.data.repository

import kotlinx.coroutines.flow.Flow
import kz.qarjyflow.domain.model.CurrencyRate
import kz.qarjyflow.domain.model.RefreshResult

/**
 * Валюта бағамы репозиторийі (келісім).
 *
 * Қазір AppContainer-де уақытша StubRatesRepository тұр (тұрақты бағамдар).
 * Нұрасыл Retrofit + Room негізіндегі NetworkRatesRepository жасап, оны ауыстырады.
 */
interface RatesRepository {
    /** Экран бағамды ТЕК осы жерден оқиды (single source of truth). */
    fun observeRates(): Flow<List<CurrencyRate>>

    /** Желіден жаңа бағам алып, сақтайды. Құламайды, нәтижені қайтарады. */
    suspend fun refresh(): RefreshResult
}
