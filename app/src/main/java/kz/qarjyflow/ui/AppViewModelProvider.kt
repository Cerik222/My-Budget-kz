package kz.qarjyflow.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kz.qarjyflow.QarjyApp
import kz.qarjyflow.ui.add.AddTransactionViewModel
import kz.qarjyflow.ui.analytics.AnalyticsViewModel
import kz.qarjyflow.ui.home.HomeViewModel

/**
 * Барлық ViewModel-дің фабрикасы. Әр қатысушы өз ViewModel-і үшін бір initializer қосады:
 *
 *     initializer { HomeViewModel(qarjyApp().container.transactionRepository, ...) }
 *
 * ОРТАҚ ФАЙЛ: тек өз initializer-іңізді қосыңыз, басқасына тиіспеңіз.
 */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        // Бақытбек: HomeViewModel, AddTransactionViewModel
        initializer {
            val container = qarjyApp().container
            HomeViewModel(
                transactionRepository = container.transactionRepository,
                ratesRepository = container.ratesRepository,
                settingsRepository = container.settingsRepository
            )
        }
        initializer {
            val container = qarjyApp().container
            AddTransactionViewModel(
                transactionRepository = container.transactionRepository,
                settingsRepository = container.settingsRepository
            )
        }
        // Нұрасыл: RatesViewModel, ProfileViewModel
        // Нұрдаулет: AnalyticsViewModel
        initializer {
            val container = qarjyApp().container
            AnalyticsViewModel(
                transactionRepository = container.transactionRepository,
                ratesRepository = container.ratesRepository,
                settingsRepository = container.settingsRepository
            )
        }
    }
}

/** CreationExtras ішінен біздің Application-ды алу. */
fun CreationExtras.qarjyApp(): QarjyApp = this[APPLICATION_KEY] as QarjyApp
