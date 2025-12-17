package com.example.basicprime.domain.usecases

import com.example.basicprime.domain.repository.PrimeListRepository
import jakarta.inject.Inject

/**
 * A use case responsible for retrieving a list of prime numbers.
 *
 * This class acts as an intermediary between the presentation layer (e.g., a ViewModel)
 * and the data layer (represented by [PrimeListRepository]). It encapsulates the business
 * logic for fetching a specific "page" or segment of prime numbers.
 *
 * @property repository The repository that provides access to the prime number data.
 */
class getPrimeNumberUseCase @Inject constructor(val repository : PrimeListRepository) {

    suspend operator fun invoke(page: Int, pageSize: Int): List<Int> {
        return repository.getPrimeLists(page, pageSize)
    }
}