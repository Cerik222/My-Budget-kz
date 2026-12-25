package kz.qarjyflow.data.remote

import kz.qarjyflow.data.remote.dto.RatesResponseDto
import retrofit2.http.GET

/**
 * open.er-api.com сервисінен валюта бағамдарын жүктейтін Retrofit интерфейсі.
 * Негізгі мекенжай (https://open.er-api.com/) BuildConfig.RATES_BASE_URL арқылы беріледі.
 */
interface RatesApi {

    /** 1 USD-ге қатысты соңғы валюта бағамдарын жүктейді. */
    @GET("v6/latest/USD")
    suspend fun getLatest(): RatesResponseDto
}
