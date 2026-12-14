package com.example.livecryptoprices.di

import com.example.livecryptoprices.data.remote.CoinbaseApi
import com.example.livecryptoprices.data.repository.CoinbasePriceRepository
import com.example.livecryptoprices.data.repository.PriceRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer {
    private val json = Json { ignoreUnknownKeys = true }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val coinbaseApi: CoinbaseApi = Retrofit.Builder()
        .baseUrl("https://api.coinbase.com/")
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(CoinbaseApi::class.java)

    val priceRepository: PriceRepository = CoinbasePriceRepository(coinbaseApi)
}