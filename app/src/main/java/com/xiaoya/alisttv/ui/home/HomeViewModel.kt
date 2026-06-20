package com.xiaoya.alisttv.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoya.alisttv.data.model.FileInfo
import com.xiaoya.alisttv.data.repository.FileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val folders: List<FileInfo>) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val fileRepository: FileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadRoot()
    }

    fun loadRoot() {
        _uiState.value = HomeUiState.Loading
        viewModelScope.launch {
            fileRepository.listFiles("/")
                .onSuccess { data ->
                    // 只显示目录
                    val folders = (data.content ?: emptyList()).filter { it.isDirectory }
                    _uiState.value = HomeUiState.Success(folders)
                }
                .onFailure { e ->
                    _uiState.value = HomeUiState.Error(e.message ?: "加载失败")
                }
        }
    }

    fun retry() = loadRoot()
}