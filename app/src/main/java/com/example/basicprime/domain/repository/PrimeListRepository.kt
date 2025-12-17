package com.example.basicprime.domain.repository

/**
 * Interface for a repository that provides access to lists of prime numbers.
 * This acts as an abstraction layer for the data source of prime numbers.
 */
interface PrimeListRepository {
    suspend fun getPrimeLists(page: Int, pageSize: Int): List<Int>
}

