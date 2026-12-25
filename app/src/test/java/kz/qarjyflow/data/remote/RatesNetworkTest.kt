package kz.qarjyflow.data.remote

import com.google.gson.Gson
import kz.qarjyflow.data.remote.dto.RatesResponseDto
import kz.qarjyflow.di.NetworkModule
import okhttp3.logging.HttpLoggingInterceptor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** 1-қадам: DTO парсингін және NetworkModule баптауларын тексеретін тесттер. */
class RatesNetworkTest {

    private val gson = Gson()

    @Test
    fun `RatesResponseDto parses open er api json`() {
        val json = """
            {
              "result": "success",
              "base_code": "USD",
              "time_last_update_unix": 1735084951,
              "rates": {
                "USD": 1.0,
                "KZT": 520.5,
                "EUR": 0.96
              }
            }
        """.trimIndent()

        val dto = gson.fromJson(json, RatesResponseDto::class.java)

        assertEquals("success", dto.result)
        assertEquals("USD", dto.baseCode)
        assertEquals(1735084951L, dto.timeLastUpdateUnix)
        assertEquals(3, dto.rates?.size)
        assertEquals(520.5, dto.rates?.get("KZT") ?: 0.0, 0.001)
    }

    @Test
    fun `RatesResponseDto handles empty json safely`() {
        val dto = gson.fromJson("{}", RatesResponseDto::class.java)

        assertNull(dto.result)
        assertNull(dto.baseCode)
        assertNull(dto.timeLastUpdateUnix)
        assertNull(dto.rates)
    }

    @Test
    fun `NetworkModule configures 10s timeouts and debug logging level`() {
        val debugClient = NetworkModule.createOkHttpClient(isDebug = true)
        val releaseClient = NetworkModule.createOkHttpClient(isDebug = false)

        assertEquals(10_000, debugClient.connectTimeoutMillis)
        assertEquals(10_000, debugClient.readTimeoutMillis)

        val debugLogger = debugClient.interceptors.filterIsInstance<HttpLoggingInterceptor>().single()
        val releaseLogger = releaseClient.interceptors.filterIsInstance<HttpLoggingInterceptor>().single()

        assertEquals(HttpLoggingInterceptor.Level.BODY, debugLogger.level)
        assertEquals(HttpLoggingInterceptor.Level.NONE, releaseLogger.level)
    }

    @Test
    fun `NetworkModule creates RatesApi instance`() {
        val api = NetworkModule.createRatesApi(baseUrl = "https://open.er-api.com/")
        assertNotNull(api)
    }
}
