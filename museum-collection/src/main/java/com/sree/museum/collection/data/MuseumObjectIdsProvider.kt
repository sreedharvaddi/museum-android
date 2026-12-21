package com.sree.museum.collection.data

import com.sree.museum.collection.data.api.MuseumApi
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fetches the full list of Met Museum object IDs once per process and keeps it in memory.
 * The /v1/objects endpoint returns all available IDs in a single (large) response, so
 * re-downloading it for every page would be wasteful.
 */
@Singleton
class MuseumObjectIdsProvider @Inject constructor(
    private val museumApi: MuseumApi,
) {
    private val mutex = Mutex()

    @Volatile
    private var cachedIds: List<Int>? = null

    suspend fun getObjectIds(): List<Int> {
        cachedIds?.let { return it }
        return mutex.withLock {
            cachedIds ?: museumApi.getMuseumItems().objectIDs.orEmpty().also { cachedIds = it }
        }
    }
}
