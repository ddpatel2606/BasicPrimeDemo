package com.example.basicprime.presentation.PrimeNumbeList

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test

class PrimeNumberListTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // Mock the ViewModel to control the UI state in tests
    private val mockViewModel: PrimeNumberListViewModel = mockk(relaxed = true)

    @Test
    fun whenLoading_displaysLoadingIndicator() {
        // Given: The UI state is 'loading'
        val uiStateFlow = MutableStateFlow(PrimeNumberListViewModel.PrimeNumberListUIState(isLoading = true))
        every { mockViewModel.uiState } returns uiStateFlow

        // When: The PrimeNumberList is composed
        composeTestRule.setContent {
            val uiState = mockViewModel.uiState.collectAsStateWithLifecycle()
            PrimeNumberContent(uiState = uiState, loadMore = {})
        }

        // Then: The loading indicator is displayed
         composeTestRule.onNodeWithTag("loadingIndicator").assertIsDisplayed()
    }

    @Test
    fun whenPrimeNumbersAvailable_displaysNumberList() {
        // Given: The UI state has a list of prime numbers
        val primeNumbers = listOf(2, 3, 5, 7, 11)
        val uiStateFlow = MutableStateFlow(
            PrimeNumberListViewModel.PrimeNumberListUIState(primeNumberList = primeNumbers)
        )
        every { mockViewModel.uiState } returns uiStateFlow

        // When: The PrimeNumberList is composed
        composeTestRule.setContent {
            val uiState = mockViewModel.uiState.collectAsStateWithLifecycle()
            PrimeNumberContent(uiState = uiState, loadMore = {})
        }

        // Then: Each prime number is displayed on the screen
        primeNumbers.forEach { prime ->
            composeTestRule.onNodeWithText("Prime Number: $prime").assertIsDisplayed()
        }
    }

    @Test
    fun whenScrolledToEnd_loadMoreIsCalled() {
        // Given: A list of prime numbers is displayed
        val initialPrimes = (1..50).toList() // A list long enough to scroll
        val uiStateFlow = MutableStateFlow(
            PrimeNumberListViewModel.PrimeNumberListUIState(
                primeNumberList = initialPrimes,
                isLoading = false,
                endReached = false
            )
        )
        val loadMoreLambda: () -> Unit = mockk(relaxed = true)
        every { mockViewModel.uiState } returns uiStateFlow

        // When: The list is composed and scrolled to the last item
        composeTestRule.setContent {
            val uiState = mockViewModel.uiState.collectAsStateWithLifecycle()
            PrimeNumberContent(uiState = uiState, loadMore = loadMoreLambda)
        }

        // Perform a scroll action on the scrollable container itself
        composeTestRule.onNode(hasScrollAction())
            .performScrollToIndex(initialPrimes.size - 1)


        // Then: The loadMore lambda is triggered
        // The LaunchedEffect might take a moment to trigger, so we wait.
        composeTestRule.waitForIdle()
        verify { loadMoreLambda() }
    }

    @Test
    fun whenEndIsReached_loadMoreIsNotCalledOnScroll() {
        // Given: The end of the list has been reached
        val initialPrimes = (1..50).toList()
        val uiStateFlow = MutableStateFlow(
            PrimeNumberListViewModel.PrimeNumberListUIState(
                primeNumberList = initialPrimes,
                isLoading = false,
                endReached = true // IMPORTANT: The end is reached
            )
        )
        val loadMoreLambda: () -> Unit = mockk(relaxed = true)
        every { mockViewModel.uiState } returns uiStateFlow

        // When: The list is scrolled to the end
        composeTestRule.setContent {
            val uiState = mockViewModel.uiState.collectAsStateWithLifecycle()
            PrimeNumberContent(uiState = uiState, loadMore = loadMoreLambda)
        }

        // Perform a scroll action on the scrollable container itself
        composeTestRule.onNode(hasScrollAction())
            .performScrollToIndex(initialPrimes.size - 1)


        // Then: The loadMore lambda is NOT called
        composeTestRule.waitForIdle()
        verify(exactly = 0) { loadMoreLambda() }
    }
}
