package com.example.basicprime.presentation.PrimeNumbeList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.basicprime.domain.usecases.getPrimeNumberUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for the Prime Number List screen.
 *
 * This class is responsible for preparing and managing the data for the UI that displays a list of prime numbers.
 * It fetches prime numbers in pages using the [getPrimeNumberUseCase] and exposes the current state
 * via a [StateFlow] of [PrimeNumberListUIState]. The UI can observe this state to react to changes,
 * such as new data being loaded, loading states, and errors.
 *
 * @param getPrimeNumberUseCase The use case responsible for fetching a list of prime numbers.
 */
@HiltViewModel
class PrimeNumberListViewModel @Inject constructor(val getPrimeNumberUseCase: getPrimeNumberUseCase) : ViewModel(){

    private val _uiState = MutableStateFlow(PrimeNumberListUIState())
    val uiState: StateFlow<PrimeNumberListUIState> = _uiState.asStateFlow()

    init {
        getPrimeNumber()
    }

    private fun getPrimeNumber() {
        viewModelScope.launch {
            if (_uiState.value.isLoading || _uiState.value.endReached) return@launch

            _uiState.value = _uiState.value.copy(isLoading = true)
            delay(1500) // TODO: just to show loading.
            val primeLists = getPrimeNumberUseCase(_uiState.value.page,20)
            _uiState.value = _uiState.value.copy(primeNumberList = _uiState.value.primeNumberList + primeLists, isLoading = false, error = null, page = _uiState.value.page + 1, endReached = primeLists.isEmpty())
        }
    }

    fun loadMore(){
        getPrimeNumber()
    }


    data class PrimeNumberListUIState(
        val primeNumberList: List<Int> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null,
        val endReached: Boolean = false,
        val page: Int = 0

    )
}