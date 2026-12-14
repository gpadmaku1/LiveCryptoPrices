package com.example.livecryptoprices.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.livecryptoprices.data.model.CryptoPrice
import com.example.livecryptoprices.ui.theme.LiveCryptoPricesTheme
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CryptoPriceListItem(cryptoPrice: CryptoPrice, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${cryptoPrice.symbol} - ${cryptoPrice.currency}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = formattedPrice(cryptoPrice.price),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Preview
@Composable
fun CryptoPriceListItemPreview() {
    LiveCryptoPricesTheme {
        CryptoPriceListItem(
            cryptoPrice = CryptoPrice(
                symbol = "BTC",
                price = BigDecimal("1203.2943"),
                currency = "USD"
            )
        )
    }
}

private fun formattedPrice(price: BigDecimal): String {
    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US)
    currencyFormatter.maximumFractionDigits = if (price < BigDecimal.ONE) 4 else 2
    return currencyFormatter.format(price)
}
