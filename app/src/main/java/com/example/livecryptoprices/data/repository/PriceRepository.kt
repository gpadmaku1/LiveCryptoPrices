package com.example.livecryptoprices.data.repository

import com.example.livecryptoprices.data.model.CryptoPrice
import com.example.livecryptoprices.data.remote.CoinbaseApi
import com.example.livecryptoprices.data.remote.toDomain
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

interface PriceRepository {
    suspend fun getPrices(symbols: List<String>): List<CryptoPrice>
}

class CoinbasePriceRepository @Inject constructor(private val api: CoinbaseApi) : PriceRepository {
    override suspend fun getPrices(symbols: List<String>): List<CryptoPrice> {
        return coroutineScope {
            symbols.map { symbol ->
                async { api.getSpotPrice("$symbol-USD").data.toDomain(symbol = symbol) }
            }.awaitAll()
        }
    }
}