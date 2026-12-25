package kz.qarjyflow.util

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

/** retryWithBackoff функциясының қайталау, кідіріс және CancellationException логикасын тексеру. */
@OptIn(ExperimentalCoroutinesApi::class)
class RetryTest {

    @Test
    fun retryWithBackoff_succeedsOnFirstAttempt_withoutDelay() = runTest {
        var attempts = 0

        val result = retryWithBackoff {
            attempts++
            "OK"
        }

        assertEquals("OK", result)
        assertEquals(1, attempts)
        assertEquals(0L, currentTime)
    }

    @Test
    fun retryWithBackoff_retriesOnIOException_andSucceedsWithExponentialDelay() = runTest {
        var attempts = 0

        val result = retryWithBackoff(times = 3, initialDelay = 500L, factor = 2.0) {
            attempts++
            if (attempts < 3) throw IOException("Желі үзілді")
            "Дайын"
        }

        assertEquals("Дайын", result)
        assertEquals(3, attempts)
        // 1-кідіріс 500 мс + 2-кідіріс 1000 мс = 1500 мс
        assertEquals(1500L, currentTime)
    }

    @Test
    fun retryWithBackoff_rethrowsIOException_afterAllAttemptsFail() = runTest {
        var attempts = 0

        try {
            retryWithBackoff(times = 3, initialDelay = 500L, factor = 2.0) {
                attempts++
                throw IOException("Интернет жоқ")
            }
            fail("IOException лақтырылуы керек еді")
        } catch (e: IOException) {
            assertEquals("Интернет жоқ", e.message)
        }

        assertEquals(3, attempts)
        assertEquals(1500L, currentTime)
    }

    @Test
    fun retryWithBackoff_doesNotRetry_onNonIOException() = runTest {
        var attempts = 0

        try {
            retryWithBackoff(times = 3, initialDelay = 500L, factor = 2.0) {
                attempts++
                throw IllegalStateException("Бағдарламалық қате")
            }
            fail("IllegalStateException лақтырылуы керек еді")
        } catch (e: IllegalStateException) {
            assertEquals("Бағдарламалық қате", e.message)
        }

        assertEquals(1, attempts)
        assertEquals(0L, currentTime)
    }

    @Test
    fun retryWithBackoff_rethrowsCancellationException_immediately() = runTest {
        var attempts = 0

        try {
            retryWithBackoff(times = 3, initialDelay = 500L, factor = 2.0) {
                attempts++
                throw CancellationException("Корутина тоқтатылды")
            }
            fail("CancellationException лақтырылуы керек еді")
        } catch (_: CancellationException) {
            // Күтілген нәтиже: жұтылмай бірден шықты
        }

        assertEquals(1, attempts)
        assertEquals(0L, currentTime)
    }
}
