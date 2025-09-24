package com.ryuken.quotopia.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ryuken.quotopia.data.Quote
import com.ryuken.quotopia.data.QuotesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.plus

data class QuoteUiState(
    val currentQuote: Quote? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class QuoteViewModel : ViewModel() {
    private val repository = QuotesRepository()
    
    private val _uiState = MutableStateFlow(QuoteUiState())
    val uiState: StateFlow<QuoteUiState> = _uiState.asStateFlow()
    
    // Exception handler to prevent crashes
    private val exceptionHandler = CoroutineExceptionHandler { _, exception ->
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            errorMessage = "An unexpected error occurred: ${exception.message ?: "Unknown error"}"
        )
    }
    
    // Supervisor scope to prevent child coroutine failures from canceling parent
    private val supervisorScope = viewModelScope + SupervisorJob() + exceptionHandler
    
    init {
        fetchRandomQuote()
    }
    
    fun fetchRandomQuote() {
        // Prevent multiple concurrent requests
        if (_uiState.value.isLoading) {
            return
        }
        
        supervisorScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
                
                repository.getRandomQuote()
                    .onSuccess { quote ->
                        _uiState.value = _uiState.value.copy(
                            currentQuote = quote,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                    .onFailure { exception ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = exception.message ?: "Unknown error occurred"
                        )
                    }
            } catch (e: Exception) {
                // Fallback error handling
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to fetch quote: ${e.message ?: "Unknown error"}"
                )
            }
        }
    }
}
