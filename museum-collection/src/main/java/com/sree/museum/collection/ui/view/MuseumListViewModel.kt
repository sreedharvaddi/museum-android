package com.sree.museum.collection.ui.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.sree.museum.collection.domain.MuseumRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MuseumListViewModel @Inject constructor(
    museumRepo: MuseumRepo,
) : ViewModel() {

    /** Home feed: all museum items, paged from the API through Room + RemoteMediator. */
    val museumItemsFlow = museumRepo.getMuseumItemsFlow().cachedIn(viewModelScope)
}
