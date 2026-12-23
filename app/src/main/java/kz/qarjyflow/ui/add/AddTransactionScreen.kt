package kz.qarjyflow.ui.add

import androidx.compose.runtime.Composable
import kz.qarjyflow.ui.components.PlaceholderScreen

/**
 * Операция қосу экраны: сома, валюта, санат, ескертпе, тексеру (валидация).
 * ИЕСІ: Бақытбек. onBack сақталғаннан кейін алдыңғы экранға қайтарады.
 */
@Composable
fun AddTransactionRoute(onBack: () -> Unit) {
    PlaceholderScreen(title = "Операция қосу", owner = "Бақытбек")
}
