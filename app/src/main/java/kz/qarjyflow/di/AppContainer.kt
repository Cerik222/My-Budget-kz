package kz.qarjyflow.di

import android.content.Context
import kz.qarjyflow.data.repository.RatesRepository
import kz.qarjyflow.data.repository.SettingsRepository
import kz.qarjyflow.data.repository.TransactionRepository
import kz.qarjyflow.data.stub.InMemorySettingsRepository
import kz.qarjyflow.data.stub.InMemoryTransactionRepository
import kz.qarjyflow.data.stub.StubRatesRepository

/**
 * Қолмен DI (15-дәріс). Бүкіл қолданбаға бір ғана данасы бар тәуелділіктер осында.
 *
 * ОРТАҚ ФАЙЛ. Әр қатысушы тек ӨЗ жолын өзгертеді:
 *  - transactionRepository: Бақытбек (Room)
 *  - ratesRepository:       Нұрасыл (Retrofit + Room)
 *  - settingsRepository:    Нұрасыл (SharedPreferences)
 */
class AppContainer(private val context: Context) {

    // Бақытбек: OfflineTransactionRepository(database.transactionDao()) қояды
    val transactionRepository: TransactionRepository by lazy { InMemoryTransactionRepository() }

    // Нұрасыл: NetworkRatesRepository(api, database.rateDao()) қояды
    val ratesRepository: RatesRepository by lazy { StubRatesRepository() }

    // Нұрасыл: PrefsSettingsRepository(context) қояды
    val settingsRepository: SettingsRepository by lazy { InMemorySettingsRepository() }
}
