package com.sree.museum.collection.domain

import androidx.paging.PagingData
import com.sree.museum.collection.domain.model.MuseumItem
import kotlinx.coroutines.flow.Flow

interface MuseumRepo {
    suspend fun fetchMuseumItems(query: String, page: Int): List<MuseumItem>

    fun getMuseumItemsFlow(query: String): Flow<PagingData<MuseumItem>>
}
