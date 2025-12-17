package com.example.basicprime.presentation.PrimeNumbeList

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * A Composable screen that displays a list of prime numbers.
 *
 * This function serves as the entry point for the prime number list feature. It observes the
 * UI state from the [PrimeNumberListViewModel] and passes it to the [PrimeNumberContent]
 * Composable, which is responsible for rendering the list and handling user interactions
 * like scrolling to load more items.
 *
 * @param viewModel The [PrimeNumberListViewModel] instance, which is provided by Hilt.
 *                  It manages the state and business logic for fetching prime numbers.
 */
@Composable
fun PrimeNumberList(
    viewModel: PrimeNumberListViewModel = hiltViewModel()
) {

    val uiState = viewModel.uiState.collectAsStateWithLifecycle()
    PrimeNumberContent(uiState) { viewModel.loadMore() }
}

@Composable
fun PrimeNumberContent(
    uiState: State<PrimeNumberListViewModel.PrimeNumberListUIState>,
    loadMore: () -> Unit
) {
    val listState = rememberLazyListState()
    // This derived state will be true if the last visible item is the last item in the list.
    // A buffer of 2 means we'll start loading when the user is 2 items away from the end.
    val isScrolledToEnd by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItemsInfo = layoutInfo.visibleItemsInfo
            if (layoutInfo.totalItemsCount == 0) {
                false
            } else {
                val lastVisibleItem = visibleItemsInfo.lastOrNull()
                lastVisibleItem?.index == layoutInfo.totalItemsCount - 1
            }
        }
    }

    // Trigger loading more items when the user scrolls to the end of the list
    LaunchedEffect(isScrolledToEnd) {
        if (isScrolledToEnd && !uiState.value.isLoading && !uiState.value.endReached) {
            loadMore()
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(bottom = 24.dp)
            ) {
                items(uiState.value.primeNumberList) { message ->
                    MessageRow(message)
                }
            }

            // Show a loading indicator at the bottom of the screen while fetching more items
            if (uiState.value.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .size(32.dp)
                        .testTag("loadingIndicator")
                )
            }
        }
    }
}

@Composable
fun MessageRow(message: Int) {
    Text(modifier = Modifier.fillMaxSize().padding(16.dp), text = "Prime Number: $message", textAlign = TextAlign.Center)
}