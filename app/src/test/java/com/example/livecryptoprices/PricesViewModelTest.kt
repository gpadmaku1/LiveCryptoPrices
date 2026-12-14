package com.example.livecryptoprices

import com.example.livecryptoprices.data.model.CryptoPrice
import com.example.livecryptoprices.data.repository.PriceRepository
import com.example.livecryptoprices.ui.state.PricesUiState
import com.example.livecryptoprices.ui.state.PricesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.math.BigDecimal
import kotlin.time.Duration.Companion.seconds

class FakePriceRepository : PriceRepository {
    var prices = listOf(
        CryptoPrice("BTC", BigDecimal("5000.00"), "USD"),
        CryptoPrice("ETH", BigDecimal("3000.00"), "USD"),
    )
    var callCount = 0
    var shouldFail = false
    override suspend fun getPrices(symbols: List<String>): List<CryptoPrice> {
        callCount++
        if (shouldFail) throw IOException("offline")
        return prices
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PricesViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `keeps old prices and flags failure when a refresh fails`() = runTest(dispatcher) {
        //Arrange a successful first load
        val repository = FakePriceRepository()
        val viewModel = PricesViewModel(repository)
        try {
            viewModel.startPolling()
            runCurrent()
            val firstLoad = viewModel.priceListUiState.value as PricesUiState.Success
            assertFalse(firstLoad.refreshFailed)

            //Act: the network drops and the next tick fires
            repository.shouldFail = true
            advanceTimeBy(10.seconds)
            runCurrent()

            //Assert: same prices, same timestamp and failure flagged
            val afterFailure = viewModel.priceListUiState.value as PricesUiState.Success
            assertEquals(firstLoad.prices, afterFailure.prices)
            assertEquals(firstLoad.lastUpdatedMillis, afterFailure.lastUpdatedMillis)
            assertTrue(afterFailure.refreshFailed)
        } finally {
            viewModel.stopPolling()
        }
    }

    @Test
    fun `shows Error when the first load fails`() = runTest(dispatcher) {
        //Arrange
        val repository = FakePriceRepository()
        val viewModel = PricesViewModel(repository)
        try {
            repository.shouldFail = true
            //Act
            viewModel.startPolling()
            runCurrent()
            //Assert
            assertEquals(
                PricesUiState.Error("Could not fetch prices."),
                viewModel.priceListUiState.value
            )
        } finally {
            viewModel.stopPolling()
        }
    }

    @Test
    fun `stopPolling stops fetching`() = runTest(dispatcher) {
        val repository = FakePriceRepository()
        val viewModel = PricesViewModel(repository)
        try {
            //Arrange
            viewModel.startPolling()
            runCurrent()
            assertEquals(1, repository.callCount)
            //Act
            viewModel.stopPolling()
            advanceTimeBy(30.seconds)
            runCurrent()
            //Assert
            assertEquals(1, repository.callCount)
        } finally {
            viewModel.stopPolling()
        }
    }

    @Test
    fun `retry recovers after the first load fails`() = runTest(dispatcher) {
        //Arrange
        val repository = FakePriceRepository()
        val viewModel = PricesViewModel(repository)
        try {
            repository.shouldFail = true
            viewModel.startPolling()
            runCurrent()
            assertEquals(
                PricesUiState.Error("Could not fetch prices."),
                viewModel.priceListUiState.value
            )
            //Act
            repository.shouldFail = false
            viewModel.retry()
            assertEquals(
                PricesUiState.Loading,
                viewModel.priceListUiState.value
            )
            runCurrent()
            //Assert
            val state = viewModel.priceListUiState.value
            if (state !is PricesUiState.Success) throw AssertionError("expected Success but was $state")
            assertEquals(repository.prices, state.prices)
            assertEquals(2 ,repository.callCount)
        } finally {
            viewModel.stopPolling()
        }
    }
}