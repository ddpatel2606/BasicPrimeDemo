package com.example.basicprime.data.repositoryImpl

import com.example.basicprime.data.prime.isPrime
import com.example.basicprime.domain.repository.PrimeListRepository
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Concrete implementation of [PrimeListRepository].
 *
 * This repository generates a predefined list of prime numbers upon creation and serves
 * them in paginated chunks. The prime numbers are calculated once and stored in memory
 * for efficient retrieval.
 */
class PrimeListRepositoryImpl @Inject constructor(): PrimeListRepository {

    private val allPrimes = (1..1000).filter { it.isPrime } // Adjust the range as needed

    override suspend fun getPrimeLists(
        page: Int,
        pageSize: Int
    ): List<Int> {
        return withContext(Dispatchers.Default) {
            val startingIndex = page * pageSize
            if (startingIndex >= allPrimes.size) {
                return@withContext emptyList()
            }
            val endingIndex = minOf(startingIndex + pageSize, allPrimes.size)
            allPrimes.subList(startingIndex, endingIndex)
        }
    }

}