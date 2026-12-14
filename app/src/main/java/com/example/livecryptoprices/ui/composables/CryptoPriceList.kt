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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.livecryptoprices.LiveCryptoPricesApp
import com.example.livecryptoprices.ui.state.PricesUiState
import com.example.livecryptoprices.ui.state.PricesViewModel

@Composable
fun CryptoPriceList(modifier: Modifier = Modifier) {
    val app = LocalContext.current.applicationContext as LiveCryptoPricesApp
    val viewModel = viewModel {
        PricesViewModel(app.container.priceRepository)
    }

    val priceListUiState by viewModel.priceListUiState.collectAsStateWithLifecycle()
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