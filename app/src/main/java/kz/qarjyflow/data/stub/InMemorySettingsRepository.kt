package kz.qarjyflow.data.stub

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kz.qarjyflow.data.repository.SettingsRepository
import kz.qarjyflow.domain.model.Currencies

/**
 * УАҚЫТША. Баптауларды жадта сақтайды.
 * Нұрасыл PrefsSettingsRepository-ді қосқаннан кейін бұл файлды өшіреді.
 */
class InMemorySettingsRepository : SettingsRepository {

    private val _mainCurrency = MutableStateFlow(Currencies.DEFAULT)
    override val mainCurrency: StateFlow<String> = _mainCurrency.asStateFlow()
    override fun setMainCurrency(code: String) {
        _mainCurrency.value = code
    }

    private val _userName = MutableStateFlow("")
    override val userName: StateFlow<String> = _userName.asStateFlow()
    override fun setUserName(name: String) {
        _userName.value = name
    }
}
