package com.sree.museum.collection.data

import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.sree.museum.collection.data.api.MuseumApi
import com.sree.museum.collection.data.api.MuseumItemSearchApi
import com.sree.museum.collection.data.api.model.toDomain
import com.sree.museum.collection.domain.MuseumRepo
import com.sree.museum.collection.domain.model.MuseumItem
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MuseumRepoImpl @Inject constructor(
    private val museumApi: MuseumApi,
    private val museumItemSearchApi: MuseumItemSearchApi
) : MuseumRepo {

    private val TAG = "MuseumRepoImpl"
    override suspend fun fetchMuseumItems(query: String, page: Int): List<MuseumItem> {
        val offset = (page - 1) * 20
        // Deduplicate objectIDs to prevent duplicate keys in Compose LazyList
        val uniqueIds = museumItemSearchApi.search(query, offset = offset, limit = 20).objectIDs.distinct()
        return uniqueIds.mapNotNull { objectId ->
            Log.d(TAG, "Fetching item with ID: $objectId")
            try {
                val museumItem = museumApi.getMuseumItemById(objectId).toDomain()
                Log.d(TAG, "Fetched item: ${museumItem.thumbnailUrl}")
                museumItem
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching item with ID: $objectId", e)
                null
            }

        }.filter { it.thumbnailUrl.isNotEmpty() }
    }

    override fun getMuseumItemsFlow(query: String): Flow<PagingData<MuseumItem>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                initialLoadSize = 20
            ),
            pagingSourceFactory = { MuseumRepoImpl.MuseumPagingSource(this, query = query) }
        ).flow
    }

    class MuseumPagingSource(
        private val museumRepo: MuseumRepo,
        private val query: String
    ) : androidx.paging.PagingSource<Int, MuseumItem>() {
        private companion object {
            private const val TAG = "MuseumPager"
        }

        // Track seen item IDs to prevent duplicates across pages (API may return overlapping results)
        private val _seenKeys = mutableSetOf<Int>()

        override fun getRefreshKey(state: androidx.paging.PagingState<Int, MuseumItem>): Int? {
            // Do NOT clear _seenKeys — deduplication must persist across the entire
            // PagingSource lifecycle so items already loaded never re-enter on refresh.
            return state.anchorPosition?.let {
                state.closestPageToPosition(it)?.prevKey?.plus(1)
            }
        }

        override suspend fun load(params: androidx.paging.PagingSource.LoadParams<Int>): androidx.paging.PagingSource.LoadResult<Int, MuseumItem> {
            val page = params.key ?: 1
            return try {
                val items = museumRepo.fetchMuseumItems(query, page)
                Log.d(TAG, "Loaded ${items.size} items at $page")
                androidx.paging.PagingSource.LoadResult.Page(
                    data = items,
                    prevKey = if (page == 1) null else page - 1,
                    nextKey = if (items.isEmpty()) null else page + 1
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error loading page $page", e)
                androidx.paging.PagingSource.LoadResult.Error(e)
            }
        }
    }
}
