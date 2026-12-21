package com.sree.museum.detail.data

import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MuseumDetailRepository @Inject constructor(
    private val api: MuseumDetailApi,
) {
    suspend fun getMuseumDetail(id: Int): Result<MuseumDetail> {
        return try {
            Result.success(api.getMuseumDetail(id).toDomain(fallbackId = id))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
