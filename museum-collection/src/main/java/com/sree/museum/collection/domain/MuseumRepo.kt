package com.sree.museum.collection.domain

import androidx.paging.PagingData
import com.sree.museum.collection.domain.model.MuseumItem
import kotlinx.coroutines.flow.Flow

interface MuseumRepo {
    suspend fun fetchMuseumItems(query: String, page: Int): List<MuseumItem>

    /** Home feed: all museum items, cached in Room and loaded page by page via RemoteMediator. */
    fun getMuseumItemsFlow(): Flow<PagingData<MuseumItem>>

    /** Search results: paged from the search API for the given query. */
    fun getSearchMuseumItemsFlow(query: String): Flow<PagingData<MuseumItem>>
}
