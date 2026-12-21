package com.sree.museum.detail.ui.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sree.museum.detail.data.MuseumDetail
import com.sree.museum.detail.data.MuseumDetailRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface MuseumDetailUiState {
    data object Loading : MuseumDetailUiState
    data class Success(val detail: MuseumDetail) : MuseumDetailUiState
    data class Error(val message: String) : MuseumDetailUiState
}

@HiltViewModel
class MuseumDetailViewModel @Inject constructor(
    private val repository: MuseumDetailRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<MuseumDetailUiState>(MuseumDetailUiState.Loading)
    val uiState: StateFlow<MuseumDetailUiState> = _uiState.asStateFlow()

    private var currentId: Int? = null

    fun loadDetail(id: Int, force: Boolean = false) {
        if (!force && currentId == id && _uiState.value is MuseumDetailUiState.Success) return
        currentId = id
        _uiState.value = MuseumDetailUiState.Loading
        viewModelScope.launch {
            repository.getMuseumDetail(id)
                .onSuccess { detail ->
                    _uiState.value = MuseumDetailUiState.Success(detail)
                }
                .onFailure { error ->
                    _uiState.value = MuseumDetailUiState.Error(
                        error.message ?: "Unable to load object details"
                    )
                }
        }
    }

    fun retry() {
        currentId?.let { loadDetail(it, force = true) }
    }
}
