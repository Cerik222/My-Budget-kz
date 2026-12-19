package kz.qarjyflow.data.stub

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kz.qarjyflow.data.repository.RatesRepository
import kz.qarjyflow.domain.model.CurrencyRate
import kz.qarjyflow.domain.model.RefreshResult

/**
 * УАҚЫТША. Интернетсіз тұрақты бағамдар (1 USD = ... бірлік).
 * Нұрасыл NetworkRatesRepository-ді қосқаннан кейін бұл файлды өшіреді.
 */
class StubRatesRepository : RatesRepository {

    private val rates = MutableStateFlow(
        mapOf(
            "USD" to 1.0, "KZT" to 500.0, "EUR" to 0.92, "RUB" to 90.0, "CNY" to 7.2,
            "GBP" to 0.79, "TRY" to 34.0, "KGS" to 87.0, "UZS" to 12700.0, "AED" to 3.67
        ).map { (code, perUsd) -> CurrencyRate(code, perUsd, updatedAtMillis = 0L) }
    )

    override fun observeRates(): Flow<List<CurrencyRate>> = rates.asStateFlow()

    override suspend fun refresh(): RefreshResult = RefreshResult.Success(rates.value.size)
}
