package com.sree.museum.collection.data

import android.util.Log
import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.sree.museum.collection.data.api.MuseumApi
import com.sree.museum.collection.data.local.MuseumDatabase
import com.sree.museum.collection.data.local.entity.MuseumItemEntity
import com.sree.museum.collection.data.local.entity.MuseumRemoteKeyEntity
import com.sree.museum.collection.data.local.entity.toEntity
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/**
 * Loads pages of the full Met Museum collection from the API and stores them in Room.
 * Once a page is cached it is served from Room, so already-loaded pages work offline.
 */
@OptIn(ExperimentalPagingApi::class)
class MuseumRemoteMediator(
    private val museumApi: MuseumApi,
    private val database: MuseumDatabase,
    private val objectIdsProvider: MuseumObjectIdsProvider,
) : RemoteMediator<Int, MuseumItemEntity>() {

    private val dao = database.museumDao()

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, MuseumItemEntity>,
    ): MediatorResult {
        return try {
            val page = when (loadType) {
                LoadType.REFRESH -> {
                    // If we already have cached pages, show them immediately instead of
                    // clearing the local cache on every app launch.
                    if (dao.getItemCount() > 0) {
                        return MediatorResult.Success(endOfPaginationReached = false)
                    }
                    STARTING_PAGE
                }

                LoadType.PREPEND -> {
                    val remoteKey = getRemoteKeyForFirstItem(state) ?: dao.getFirstRemoteKey()
                        ?: return MediatorResult.Success(endOfPaginationReached = true)
                    val prevPage = remoteKey.prevPage
                        ?: return MediatorResult.Success(endOfPaginationReached = true)
                    prevPage
                }

                LoadType.APPEND -> {
                    val remoteKey = getRemoteKeyForLastItem(state) ?: dao.getLastRemoteKey()
                        ?: return MediatorResult.Success(endOfPaginationReached = true)
                    if (remoteKey.endOfPaginationReached) {
                        return MediatorResult.Success(endOfPaginationReached = true)
                    }
                    remoteKey.nextPage
                        ?: return MediatorResult.Success(endOfPaginationReached = true)
                }
            }

            val allIds = objectIdsProvider.getObjectIds()
            if (allIds.isEmpty()) {
                return MediatorResult.Success(endOfPaginationReached = true)
            }

            // Some IDs have no image at all. Keep advancing through ID slices until we
            // collect a non-empty page or reach the end of the collection.
            var currentPage = page
            var sliceStart = (page - 1) * PAGE_SIZE
            var entities: List<MuseumItemEntity> = emptyList()
            var endReached = false

            while (true) {
                if (sliceStart >= allIds.size) {
                    endReached = true
                    break
                }

                val sliceEnd = minOf(sliceStart + PAGE_SIZE, allIds.size)
                val pageEntities = mutableListOf<MuseumItemEntity>()

                for (index in sliceStart until sliceEnd) {
                    val response = fetchItem(allIds[index]) ?: continue
                    val entity = response.toEntity(position = index.toLong())
                    if (entity.thumbnailUrl.isNotEmpty()) {
                        pageEntities += entity
                    }
                }

                if (pageEntities.isNotEmpty()) {
                    entities = pageEntities
                    endReached = sliceEnd >= allIds.size
                    break
                }

                if (sliceEnd >= allIds.size) {
                    endReached = true
                    break
                }

                sliceStart = sliceEnd
                currentPage += 1
            }

            val loadedPage = currentPage
            // If we started from page 1 and skipped empty slices, there is no
            // earlier loaded page to prepend, so prevPage must stay null.
            val prevPage = if (page <= STARTING_PAGE && loadType == LoadType.REFRESH) {
                null
            } else if (loadedPage <= STARTING_PAGE) {
                null
            } else {
                loadedPage - 1
            }
            val nextPage = if (endReached) null else loadedPage + 1

            database.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    dao.clearItems()
                    dao.clearRemoteKeys()
                }
                if (entities.isNotEmpty()) {
                    dao.insertItems(entities)
                    dao.insertRemoteKeys(
                        entities.map { entity ->
                            MuseumRemoteKeyEntity(
                                id = entity.id,
                                page = loadedPage,
                                prevPage = prevPage,
                                nextPage = nextPage,
                                endOfPaginationReached = endReached,
                            )
                        }
                    )
                }
            }

            Log.d(TAG, "Loaded page $loadedPage: ${entities.size} items, end=$endReached")
            MediatorResult.Success(endOfPaginationReached = endReached)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e(TAG, "Network error loading museum items", e)
            MediatorResult.Error(e)
        } catch (e: HttpException) {
            Log.e(TAG, "HTTP error loading museum items: ${e.code()}", e)
            MediatorResult.Error(e)
        } catch (e: Exception) {
            Log.e(TAG, "Error loading museum items", e)
            MediatorResult.Error(e)
        }
    }

    private suspend fun fetchItem(objectId: Int) = try {
        museumApi.getMuseumItemById(objectId)
    } catch (e: HttpException) {
        if (e.code() == 404) null else throw e
    }

    private suspend fun getRemoteKeyForFirstItem(
        state: PagingState<Int, MuseumItemEntity>,
    ): MuseumRemoteKeyEntity? {
        val firstItem = state.pages.firstOrNull { it.data.isNotEmpty() }?.data?.firstOrNull()
            ?: return null
        return dao.getRemoteKey(firstItem.id)
    }

    private suspend fun getRemoteKeyForLastItem(
        state: PagingState<Int, MuseumItemEntity>,
    ): MuseumRemoteKeyEntity? {
        val lastItem = state.pages.lastOrNull { it.data.isNotEmpty() }?.data?.lastOrNull()
            ?: return null
        return dao.getRemoteKey(lastItem.id)
    }

    companion object {
        private const val TAG = "MuseumRemoteMediator"
        const val PAGE_SIZE = 20
        private const val STARTING_PAGE = 1
    }
}
