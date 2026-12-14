package com.example.livecryptoprices.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.livecryptoprices.ui.state.PricesUiState
import com.example.livecryptoprices.ui.state.PricesViewModel
import java.text.DateFormat
import java.util.Date

@Composable
fun CryptoPriceList(modifier: Modifier = Modifier, viewModel: PricesViewModel = hiltViewModel()) {
    val priceListUiState by viewModel.priceListUiState.collectAsStateWithLifecycle()
    // It runs on ON_START, when the screen becomes visible, including when you return
    // from the background. onStopOrDispose runs on ON_STOP (the app is backgrounded) or
    // when the composable leaves the screen.
    LifecycleStartEffect(Unit) {
        viewModel.startPolling()
        onStopOrDispose { viewModel.stopPolling() }
    }
    Column(modifier = modifier.fillMaxSize()) {
        when (val state = priceListUiState) {
            PricesUiState.Loading -> {
                Box (
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    CircularProgressIndicator()
                }
            }
            is PricesUiState.Error -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(text = state.message, color = MaterialTheme.colorScheme.error)
                    Button(onClick = viewModel::retry, modifier = Modifier.padding(12.dp)) {
                        Text(text = "Retry")
                    }
                }
            }
            is PricesUiState.Success -> {
                Text(
                    text = formatTime(state.lastUpdatedMillis),
                    Modifier.padding(horizontal = 16.dp)
                )
                if (state.refreshFailed) {
                    Text(
                        text = "Couldn't refresh. Showing last known prices.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = state.prices, key = { price -> price.symbol}) { price ->
                        CryptoPriceListItem(cryptoPrice = price)
                    }
                }
            }
        }
    }
}

private fun formatTime(timeInMillis: Long): String {
    val formattedTime = DateFormat.getTimeInstance(DateFormat.MEDIUM).format(
        Date(timeInMillis)
    )
    return "Last updated: $formattedTime"
}
