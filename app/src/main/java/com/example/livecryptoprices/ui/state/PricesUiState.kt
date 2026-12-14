package com.example.livecryptoprices.ui.state

import com.example.livecryptoprices.data.model.CryptoPrice

sealed interface PricesUiState {
    data object Loading : PricesUiState
    data class Error(val message: String) : PricesUiState
    data class Success(
        val prices: List<CryptoPrice>,
        val lastUpdatedMillis: Long,
        val refreshFailed: Boolean = false,
    ) : PricesUiState
}
