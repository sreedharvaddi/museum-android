package com.sree.museum.collection.ui.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.sree.museum.collection.domain.MuseumRepo
import com.sree.museum.collection.domain.model.MuseumItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@OptIn(kotlinx.coroutines.FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val museumRepo: MuseumRepo
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val searchResultsFlow: Flow<PagingData<MuseumItem>> = _searchQuery
        .debounce(300L)
        .map { it.trim() }
        .distinctUntilChanged()
        .flatMapLatest { query ->
            if (query.isBlank()) {
                emptyPagingFlow()
            } else {
                museumRepo.getSearchMuseumItemsFlow(query)
            }
        }
        .cachedIn(viewModelScope)

    fun onQueryChanged(query: String) {
        _searchQuery.value = query
    }

    companion object {
        private const val PageSize = 20
    }
}

/** Returns an empty Flow<PagingData<MuseumItem>> that emits no items. */
private fun emptyPagingFlow(): Flow<PagingData<MuseumItem>> {
    return Pager(
        config = PagingConfig(pageSize = 1, initialLoadSize = 1),
        pagingSourceFactory = { EmptyPagingSource() }
    ).flow
}

/** Source that immediately signals completion with no results. */
private class EmptyPagingSource : androidx.paging.PagingSource<Int, MuseumItem>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MuseumItem> = LoadResult.Page(
        data = emptyList(),
        prevKey = null,
        nextKey = null
    )

    override fun getRefreshKey(state: androidx.paging.PagingState<Int, MuseumItem>): Int? = null
}
