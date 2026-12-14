package com.example.livecryptoprices.di

import com.example.livecryptoprices.data.repository.CoinbasePriceRepository
import com.example.livecryptoprices.data.repository.PriceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindPriceRepository(impl: CoinbasePriceRepository): PriceRepository
}