package com.sree.museum.core.network.exception

sealed class NetworkException(
    message: String,
    override val cause: Throwable?,
) : RuntimeException(message, cause) {
    object Unauthorized : NetworkException("Unauthorized access", null)

    object NotFound : NetworkException("Resource not found", null)

    object Timeout : NetworkException("Request timed out", null)

    object NoInternet : NetworkException("No internet connection", null)

    object UnknownServerError : NetworkException("Unknown server error", null)

    class HttpError(
        val code: Int,
        message: String = "HTTP Error $code",
        cause: Throwable? = null,
    ) : NetworkException(message, cause)

    data class Serialization(
        override val cause: NullPointerException?,
    ) : NetworkException("Failed to serialize response", cause)
}
