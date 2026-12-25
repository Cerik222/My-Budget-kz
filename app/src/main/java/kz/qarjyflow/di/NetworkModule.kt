package kz.qarjyflow.di

import java.util.concurrent.TimeUnit
import kz.qarjyflow.BuildConfig
import kz.qarjyflow.data.remote.RatesApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Желі қабатын құратын модуль: OkHttpClient, logging interceptor және Retrofit.
 * Кейін AppContainer ішінде NetworkRatesRepository-ге RatesApi беру үшін қолданылады.
 */
object NetworkModule {

    private const val TIMEOUT_SECONDS = 10L

    /**
     * 10 секундтық connect/read/write таймауты бар OkHttp клиентін жасайды.
     * Debug нұсқада толық журнал (BODY), ал release-те лог мүлде өшіріледі (NONE).
     */
    fun createOkHttpClient(isDebug: Boolean = BuildConfig.DEBUG): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (isDebug) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        return OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    /** Gson конвертері бар Retrofit данасын құрады. */
    fun createRetrofit(
        baseUrl: String = BuildConfig.RATES_BASE_URL,
        okHttpClient: OkHttpClient = createOkHttpClient()
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /** Валюта бағамдарына арналған дайын RatesApi интерфейсін қайтарады. */
    fun createRatesApi(
        baseUrl: String = BuildConfig.RATES_BASE_URL,
        okHttpClient: OkHttpClient = createOkHttpClient()
    ): RatesApi {
        return createRetrofit(baseUrl = baseUrl, okHttpClient = okHttpClient)
            .create(RatesApi::class.java)
    }
}
