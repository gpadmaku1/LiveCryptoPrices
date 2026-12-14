package com.example.livecryptoprices.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.livecryptoprices.data.repository.PriceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

@HiltViewModel
class PricesViewModel @Inject constructor(
    private val pricesRepository: PriceRepository
) : ViewModel() {
    private val _priceListUiState: MutableStateFlow<PricesUiState> = MutableStateFlow(PricesUiState.Loading)
    val priceListUiState = _priceListUiState.asStateFlow()

    private var pollJob: Job? = null

    fun startPolling() {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            while (isActive) {
                refresh()
                delay(REFRESH_INTERVAL)
            }
        }
    }

    fun stopPolling() {
        pollJob?.cancel()
        pollJob = null
    }

    fun retry() {
        _priceListUiState.value = PricesUiState.Loading
        startPolling()
    }

    private suspend fun refresh() {
        val currentState = _priceListUiState.value
        try {
            val prices = pricesRepository.getPrices(SYMBOLS)
            _priceListUiState.value = PricesUiState.Success(
                prices,
                lastUpdatedMillis = System.currentTimeMillis(),
                refreshFailed = false
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            e.printStackTrace()
            if (currentState is PricesUiState.Success) {
                _priceListUiState.value = currentState.copy(refreshFailed = true)
            } else {
                _priceListUiState.value = PricesUiState.Error("Could not fetch prices.")
            }
        }
    }

    companion object {
        private val REFRESH_INTERVAL = 10.seconds
        private val SYMBOLS = listOf("BTC", "ETH", "SOL", "ADA", "DOGE")
    }
}