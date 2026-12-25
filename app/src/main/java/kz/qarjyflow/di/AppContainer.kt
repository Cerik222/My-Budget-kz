package kz.qarjyflow.di

import android.content.Context
import kz.qarjyflow.data.local.QarjyDatabase
import kz.qarjyflow.data.repository.OfflineTransactionRepository
import kz.qarjyflow.data.repository.RatesRepository
import kz.qarjyflow.data.repository.SettingsRepository
import kz.qarjyflow.data.repository.TransactionRepository
import kz.qarjyflow.data.stub.InMemorySettingsRepository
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

    // Бақытбек: ортақ Room дерекқоры (кейін Нұрасыл да rateDao() үшін қолданады)
    val database: QarjyDatabase by lazy { QarjyDatabase.getInstance(context) }

    // Бақытбек: Room негізіндегі offline-first репозиторий
    val transactionRepository: TransactionRepository by lazy {
        OfflineTransactionRepository(database.transactionDao())
    }

    // Нұрасыл: NetworkRatesRepository(api, database.rateDao()) қояды
    val ratesRepository: RatesRepository by lazy { StubRatesRepository() }

    // Нұрасыл: PrefsSettingsRepository(context) қояды
    val settingsRepository: SettingsRepository by lazy { InMemorySettingsRepository() }
}
