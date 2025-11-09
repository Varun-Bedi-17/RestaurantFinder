package com.example.restrauntfinder.utils


/**
 * Represents the various states of the UI in response to data operations
 * such as API calls or database queries.
 *
 * This sealed class ensures type-safety and provides a clear way to handle
 * different UI scenarios like loading, success, or error.
 */
sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val errorState: UiErrorState) : UiState<Nothing>()
}