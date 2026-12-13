package com.example.livecryptoprices.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

interface CoinbaseApi {
    @GET("v2/prices/{pair}/spot")
    suspend fun getSpotPrice(@Path("pair") pair: String): SpotPriceResponse
}
