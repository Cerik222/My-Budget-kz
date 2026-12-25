package kz.qarjyflow.util

import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.delay

/**
 * Желілік сұранысты уақытша қате (IOException) кезінде экспоненциалды кідіріспен қайталайды.
 * CancellationException ешқашан жұтылмайды — корутина тоқтатылса бірден қайта лақтырылады.
 */
suspend fun <T> retryWithBackoff(
    times: Int = 3,
    initialDelay: Long = 500L,
    factor: Double = 2.0,
    block: suspend () -> T
): T {
    require(times >= 1) { "Қайталау саны кемінде 1 болуы керек" }

    var currentDelay = initialDelay
    repeat(times - 1) {
        try {
            return block()
        } catch (e: CancellationException) {
            // Корутина тоқтатылса (мысалы, экран жабылса) бірден жоғары өткіземіз
            throw e
        } catch (e: IOException) {
            // Тек уақытша желілік қатеде ғана кідіріспен қайталаймыз
            delay(currentDelay)
            currentDelay = (currentDelay * factor).toLong()
        }
    }
    // Соңғы әрекет: қате қайта шықса, шақырушы жақ өзі өңдейді
    return block()
}
