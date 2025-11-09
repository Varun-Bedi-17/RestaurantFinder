package com.example.restrauntfinder.utils

/**
 * Represents different types of errors that can occur within the UI layer.
 *
 * This sealed class helps categorize errors to provide more specific handling
 * in ViewModel or UI (e.g., showing different messages for network or server errors).
 *
 * @property throwable The optional exception or cause of the error.
 */
sealed class UiErrorState(open val throwable: Throwable?) {
    data class NetworkError(override val throwable: Throwable?): UiErrorState(throwable)
    data class ServerError(override val throwable: Throwable?): UiErrorState(throwable)
    data class UnknownError(override val throwable: Throwable?) : UiErrorState(throwable)
    data class ValidationError(override val throwable: Throwable?) : UiErrorState(throwable)
}