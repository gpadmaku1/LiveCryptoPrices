package com.example.livecryptoprices.data.model

import java.math.BigDecimal

data class CryptoPrice(
    val symbol: String,
    val price: BigDecimal,
    val currency: String,
)
