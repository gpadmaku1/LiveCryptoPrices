package com.example.livecryptoprices.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.livecryptoprices.data.repository.PriceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PricesViewModel @Inject constructor(
    private val pricesRepository: PriceRepository
) : ViewModel() {
    private val _priceListUiState: MutableStateFlow<PricesUiState> = MutableStateFlow(PricesUiState.Loading)
    val priceListUiState = _priceListUiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadPrices()
    }

    private fun loadPrices() {
        loadJob?.cancel()
        _priceListUiState.value = PricesUiState.Loading
        loadJob = viewModelScope.launch {
            try {
                _priceListUiState.value = PricesUiState.Success(
                    pricesRepository.getPrices(SYMBOLS)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _priceListUiState.value = PricesUiState.Error("Could not fetch prices.")
                e.printStackTrace()
            }
        }
    }

    fun retry() {
        loadPrices()
    }

    companion object {
        private val SYMBOLS = listOf("BTC", "ETH", "SOL", "ADA", "DOGE")
    }
}