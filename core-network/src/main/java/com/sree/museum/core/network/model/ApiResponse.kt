package com.sree.museum.core.network.model

import com.sree.museum.core.network.exception.NetworkException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Sealed interface representing the result of a network call.
 */
sealed interface ApiResponse<out T> {
    data class Success<T>(val data: T) : ApiResponse<T>
    data class Error(val exception: NetworkException) : ApiResponse<Nothing>
    object Loading : ApiResponse<Nothing>

    val isLoading: Boolean get() = this is Loading
}

/**
 * Helper to convert a suspend call into [ApiResponse].
 */
suspend fun <T, R> safeApiCall(
    block: suspend () -> T,
): ApiResponse<R> {
    return try {
        val data = withContext(Dispatchers.IO) { block() }
        @Suppress("UNCHECKED_CAST")
        ApiResponse.Success(data as R)
    } catch (e: HttpException) {
        val exception = when (e.code()) {
            401 -> NetworkException.Unauthorized
            403 -> NetworkException.Unauthorized
            404 -> NetworkException.NotFound
            else -> NetworkException.HttpError(e.code(), e.message())
        }
        ApiResponse.Error(exception)
    } catch (e: kotlin.coroutines.cancellation.CancellationException) {
        throw e // Don't wrap cancellation
    } catch (e: java.util.concurrent.TimeoutException) {
        ApiResponse.Error(NetworkException.Timeout)
    } catch (e: SocketTimeoutException) {
        ApiResponse.Error(NetworkException.Timeout)
    } catch (e: UnknownHostException) {
        ApiResponse.Error(NetworkException.NoInternet)
    } catch (e: android.os.NetworkOnMainThreadException) {
        ApiResponse.Error(NetworkException.NoInternet)
    } catch (e: Exception) {
        ApiResponse.Error(NetworkException.UnknownServerError)
    }
}
