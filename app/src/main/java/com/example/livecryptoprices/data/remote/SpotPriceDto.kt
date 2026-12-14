package com.example.livecryptoprices.data.remote

import com.example.livecryptoprices.data.model.CryptoPrice
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class SpotPriceResponse(
    val data: SpotPriceDto,
)

@Serializable
data class SpotPriceDto(
    val amount: String, // a string in the JSON, so a String here. Convert it in toDomain()
    val currency: String,
)

fun SpotPriceDto.toDomain(symbol: String): CryptoPrice = CryptoPrice(
    symbol = symbol,
    price = BigDecimal(amount),
    currency = currency,
)
