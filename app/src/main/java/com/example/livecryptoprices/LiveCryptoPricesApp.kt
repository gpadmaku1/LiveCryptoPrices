package com.example.livecryptoprices

import android.app.Application
import com.example.livecryptoprices.di.AppContainer

class LiveCryptoPricesApp: Application() {
    val container: AppContainer by lazy { AppContainer() }
}
