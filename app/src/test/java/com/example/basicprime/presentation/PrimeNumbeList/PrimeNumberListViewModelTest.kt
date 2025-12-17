package com.example.basicprime.presentation.PrimeNumbeList

import com.example.basicprime.MainDispatcherRule
import com.example.basicprime.domain.usecases.getPrimeNumberUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PrimeNumberListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: PrimeNumberListViewModel
    private val mockGetPrimeNumbersUseCase: getPrimeNumberUseCase = mockk()

    // Assuming a constant page size is defined in the ViewModel.
    // We must use this same value in our test mocks.
    private val expectedPageSize = 20


    @Test
    fun `initial state is correct`() {
        // Given a mock that will be used for initialization
        coEvery { mockGetPrimeNumbersUseCase(0, expectedPageSize) } returns emptyList()

        // When
        viewModel = PrimeNumberListViewModel(mockGetPrimeNumbersUseCase)

        // Then
        val initialState = viewModel.uiState.value
        assertTrue("Initial state should be loading", initialState.isLoading)
        assertTrue("Initial prime list should be empty", initialState.primeNumberList.isEmpty())
        assertFalse("endReached should be false initially", initialState.endReached)
    }

    @Test
    fun `loadPrimes successfully updates state with new primes`() = runTest {
        // Given: The use case will return a list of primes for the first page (page 0).
        val primes = listOf(2, 3, 5, 7, 11)
        coEvery { mockGetPrimeNumbersUseCase(page = 0, pageSize = expectedPageSize) } returns primes

        // When: The ViewModel is initialized, which triggers the initial load.
        viewModel = PrimeNumberListViewModel(mockGetPrimeNumbersUseCase)
        advanceUntilIdle() // Complete initial load

        // Then: The state is updated correctly after loading.
        val finalState = viewModel.uiState.value
        assertFalse("Loading should be finished", finalState.isLoading)
        assertEquals("The list should contain the fetched primes", primes, finalState.primeNumberList)
        assertEquals("Page should be incremented to 1", 1, finalState.page)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `loadPrimes for next page successfully appends primes`() = runTest {
        // Given: An initial set of primes is already loaded.
        val initialPrimes = listOf(2, 3, 5)
        coEvery { mockGetPrimeNumbersUseCase(page = 0, pageSize = expectedPageSize) } returns initialPrimes
        viewModel = PrimeNumberListViewModel(mockGetPrimeNumbersUseCase)
        advanceUntilIdle() // Complete initial load

        // And the use case will return the next set of primes for page 1.
        val nextPrimes = listOf(7, 11, 13)
        coEvery { mockGetPrimeNumbersUseCase(page = 1, pageSize = expectedPageSize) } returns nextPrimes

        // When: We explicitly call loadPrimes to simulate loading more.
        viewModel.loadMore()
        advanceUntilIdle() // Complete second load

        // Then: The new primes are appended to the existing list.
        val finalState = viewModel.uiState.value
        val expectedPrimes = initialPrimes + nextPrimes
        assertFalse("Loading should be finished", finalState.isLoading)
        assertEquals("New primes should be appended to the list", expectedPrimes, finalState.primeNumberList)
        assertEquals("Page should be incremented to 2", 2, finalState.page)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `when use case returns empty list, endReached is set to true`() = runTest {
        // Given: An initial set of primes is loaded.
        val initialPrimes = listOf(2, 3, 5)
        coEvery { mockGetPrimeNumbersUseCase(page = 0, pageSize = expectedPageSize) } returns initialPrimes
        viewModel = PrimeNumberListViewModel(mockGetPrimeNumbersUseCase)
        advanceUntilIdle()

        // And the next call to the use case will return an empty list.
        coEvery { mockGetPrimeNumbersUseCase(page = 1, pageSize = expectedPageSize) } returns emptyList()

        // When: We load the next page.
        viewModel.loadMore()
        advanceUntilIdle()

        // Then: The endReached flag is set to true.
        val finalState = viewModel.uiState.value
        assertTrue("endReached flag should be true", finalState.endReached)
        assertFalse("Loading should be finished", finalState.isLoading)
        assertEquals("List should remain the same", initialPrimes, finalState.primeNumberList)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `loadPrimes is not called if already loading`() = runTest {
        // Given: The use case call is configured to be long-running.
        coEvery { mockGetPrimeNumbersUseCase(page = 0, pageSize = expectedPageSize) } coAnswers {
            mainDispatcherRule.dispatcher.scheduler.advanceTimeBy(500) // Simulate delay
            listOf(2, 3, 5)
        }

        // When: The ViewModel is initialized, which starts loading.
        viewModel = PrimeNumberListViewModel(mockGetPrimeNumbersUseCase)
        assertTrue("ViewModel should be in loading state", viewModel.uiState.value.isLoading)

        // And we immediately try to load more while it's still loading.
        viewModel.loadMore()

        // Then: The use case is only called once (from the init block).
        advanceUntilIdle() // Finish all coroutines
        coVerify(exactly = 1) { mockGetPrimeNumbersUseCase(any(), any()) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `loadPrimes is not called if end is reached`() = runTest {
        // Given: The end has been reached after two loads.
        coEvery { mockGetPrimeNumbersUseCase(page = 0, pageSize = expectedPageSize) } returns listOf(2, 3)
        coEvery { mockGetPrimeNumbersUseCase(page = 1, pageSize = expectedPageSize) } returns emptyList()

        viewModel = PrimeNumberListViewModel(mockGetPrimeNumbersUseCase) // init calls for page 0
        advanceUntilIdle()
        viewModel.loadMore() // Manually call for page 1, which finds the end
        advanceUntilIdle()
        assertTrue("endReached should be true", viewModel.uiState.value.endReached)

        // When: We try to load more after the end has been reached.
        viewModel.loadMore()
        advanceUntilIdle()

        // Then: The use case was only called for page 0 and 1, and no more.
        coVerify(exactly = 1) { mockGetPrimeNumbersUseCase(page = 0, pageSize = expectedPageSize) }
        coVerify(exactly = 1) { mockGetPrimeNumbersUseCase(page = 1, pageSize = expectedPageSize) }
        coVerify(exactly = 0) { mockGetPrimeNumbersUseCase(page = 2, pageSize = expectedPageSize) } // Should not be called
    }
}

