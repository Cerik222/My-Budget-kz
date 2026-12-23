package kz.qarjyflow.data.repository

import kotlinx.coroutines.flow.StateFlow

/**
 * Пайдаланушы баптаулары мен профилі (келісім).
 *
 * Қазір AppContainer-де уақытша InMemorySettingsRepository тұр (қолданба жабылса, ұмытылады).
 * Нұрасыл SharedPreferences негізіндегі PrefsSettingsRepository жасап, оны ауыстырады.
 */
interface SettingsRepository {
    /** Негізгі валюта: баланс пен аналитика осы валютада көрсетіледі. */
    val mainCurrency: StateFlow<String>
    fun setMainCurrency(code: String)

    /** Профильдегі пайдаланушы аты. */
    val userName: StateFlow<String>
    fun setUserName(name: String)
}
