package com.example.deliverytrackingapp.domain.model

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.io.IOException

/**
 * Created by John Ralph Dela Rosa on 12/16/2025.
 */
sealed class AppError(message: String) : Throwable(message) {
    object Network : AppError("Network error")
    object Server : AppError("Server error")
    object Unknown : AppError("Unknown error")
}

fun Throwable.toAppError(): AppError {
    return when (this) {
        is IOException -> AppError.Network
        is ClientRequestException,
        is ServerResponseException -> AppError.Server
        else -> AppError.Unknown
    }
}