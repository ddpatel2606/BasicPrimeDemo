package com.example.basicprime.di

import com.example.basicprime.data.repositoryImpl.PrimeListRepositoryImpl
import com.example.basicprime.domain.repository.PrimeListRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

/**
 * Dagger Hilt module for providing repository dependencies.
 *
 * This module is responsible for binding repository interfaces to their concrete implementations,
 * allowing for dependency injection throughout the application. It is installed in the
 * [SingletonComponent], meaning the provided dependencies will have a singleton scope.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton // Ensures a single instance throughout the app's lifecycle
    abstract fun bindPrimeListRepository(myRepositoryImpl: PrimeListRepositoryImpl): PrimeListRepository

}