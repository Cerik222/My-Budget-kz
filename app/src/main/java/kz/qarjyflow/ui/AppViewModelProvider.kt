package kz.qarjyflow.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.viewModelFactory
import kz.qarjyflow.QarjyApp

/**
 * Барлық ViewModel-дің фабрикасы. Әр қатысушы өз ViewModel-і үшін бір initializer қосады:
 *
 *     initializer { HomeViewModel(qarjyApp().container.transactionRepository, ...) }
 *
 * ОРТАҚ ФАЙЛ: тек өз initializer-іңізді қосыңыз, басқасына тиіспеңіз.
 */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        // Бақытбек: HomeViewModel
        // Амина: AddTransactionViewModel, ProfileViewModel
        // Нұрасыл: RatesViewModel
        // Нұрдаулет: AnalyticsViewModel
    }
}

/** CreationExtras ішінен біздің Application-ды алу. */
fun CreationExtras.qarjyApp(): QarjyApp = this[APPLICATION_KEY] as QarjyApp
