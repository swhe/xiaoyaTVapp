package com.xiaoya.alisttv.ui.browse

import androidx.lifecycle.SavedStateHandle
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

sealed interface BrowseUiState {
    data object Loading : BrowseUiState
    data class Success(
        val path: String,
        val items: List<FileInfo>,
        val total: Int,
        val hasMore: Boolean
    ) : BrowseUiState
    data class Error(val message: String) : BrowseUiState
}

@HiltViewModel
class BrowseViewModel @Inject constructor(
    private val fileRepository: FileRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow<BrowseUiState>(BrowseUiState.Loading)
    val uiState: StateFlow<BrowseUiState> = _uiState.asStateFlow()

    private var currentPath: String = savedStateHandle.get<String>("path") ?: "/"
    private var currentPage: Int = 1
    private val pageSize: Int = 40
    private val allItems = mutableListOf<FileInfo>()

    init {
        load()
    }

    fun updatePath(newPath: String) {
        if (newPath != currentPath) {
            currentPath = newPath
            currentPage = 1
            allItems.clear()
            load()
        }
    }

    fun load() {
        _uiState.value = BrowseUiState.Loading
        viewModelScope.launch {
            fileRepository.listFiles(currentPath, page = 1, perPage = pageSize)
                .onSuccess { data ->
                    allItems.clear()
                    allItems.addAll(data.content ?: emptyList())
                    // 排序：目录在前，然后按名称
                    val sorted = sortItems(allItems)
                    _uiState.value = BrowseUiState.Success(
                        path = currentPath,
                        items = sorted,
                        total = data.total,
                        hasMore = (data.content?.size ?: 0) < data.total
                    )
                }
                .onFailure { e ->
                    _uiState.value = BrowseUiState.Error(e.message ?: "加载失败")
                }
        }
    }

    fun loadMore() {
        val state = _uiState.value
        if (state !is BrowseUiState.Success || !state.hasMore) return
        currentPage++
        viewModelScope.launch {
            fileRepository.listFiles(currentPath, page = currentPage, perPage = pageSize)
                .onSuccess { data ->
                    allItems.addAll(data.content ?: emptyList())
                    val sorted = sortItems(allItems)
                    _uiState.value = BrowseUiState.Success(
                        path = currentPath,
                        items = sorted,
                        total = data.total,
                        hasMore = allItems.size < data.total
                    )
                }
        }
    }

    fun retry() = load()

    /**
     * 排序：目录在前，按字母升序
     */
    private fun sortItems(items: List<FileInfo>): List<FileInfo> {
        return items.sortedWith(
            compareByDescending<FileInfo> { it.isDirectory }
                .thenBy { it.name.lowercase() }
        )
    }

    /**
     * 拼接子路径
     */
    fun joinChild(childName: String): String {
        val parent = currentPath.trimEnd('/')
        return "$parent/$childName"
    }

    /**
     * 父目录
     */
    fun parentPath(): String? {
        val trimmed = currentPath.trimEnd('/')
        if (trimmed == "/" || trimmed.isEmpty()) return null
        val idx = trimmed.lastIndexOf('/')
        return if (idx <= 0) "/" else trimmed.substring(0, idx)
    }
}