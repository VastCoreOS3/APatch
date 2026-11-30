package me.bmax.apatch.ui.page.folkonline

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.bmax.apatch.data.repository.KPModuleRepository
import me.bmax.apatch.data.repository.KPModuleRepositoryImpl
import me.bmax.apatch.util.FolkModuleRepo
import me.bmax.apatch.util.FolkOnlineModule

private const val TAG = "FolkOnlineViewModel"

data class FolkOnlineUiState(
    val kpmOnly: Boolean = false,
    val search: String = "",
    val modules: List<FolkOnlineModule> = emptyList(),
    val isRefreshing: Boolean = false,
    val errorMessage: String = "",
    val hasLoadedOnce: Boolean = false,
)

enum class FolkOnlineListState { LOADING, ERROR, EMPTY, CONTENT }

val FolkOnlineUiState.listState: FolkOnlineListState
    get() = when {
        modules.isNotEmpty() -> FolkOnlineListState.CONTENT
        !hasLoadedOnce || isRefreshing -> FolkOnlineListState.LOADING
        errorMessage.isNotBlank() -> FolkOnlineListState.ERROR
        else -> FolkOnlineListState.EMPTY
    }

class FolkOnlineViewModel(
    private val kpmRepo: KPModuleRepository = KPModuleRepositoryImpl
) : ViewModel() {

    private val _uiState = MutableStateFlow(FolkOnlineUiState())
    val uiState = _uiState.asStateFlow()

    private var allModules = emptyList<FolkOnlineModule>()
    private var entered = false

    fun onEnter(kpmOnly: Boolean) {
        if (!entered) {
            entered = true
            _uiState.update { it.copy(kpmOnly = kpmOnly) }
        }
        refresh()
    }

    fun onSearchChange(text: String) {
        _uiState.update { it.copy(search = text) }
        applyFilter(text)
    }

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isRefreshing = true, errorMessage = "") }
            val fetched = runCatching { FolkModuleRepo.listModules(_uiState.value.kpmOnly) }
            fetched.onSuccess { list ->
                allModules = list
                applyFilter(_uiState.value.search)
                _uiState.update { it.copy(isRefreshing = false, hasLoadedOnce = true) }
            }.onFailure { error ->
                Log.w(TAG, "load FolkLite modules failed", error)
                _uiState.update {
                    it.copy(
                        modules = emptyList(),
                        isRefreshing = false,
                        hasLoadedOnce = true,
                        errorMessage = error.message ?: error.javaClass.simpleName,
                    )
                }
            }
        }
    }

    private fun applyFilter(query: String) {
        val filtered = if (query.isBlank()) {
            allModules
        } else {
            allModules.filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
            }
        }
        _uiState.update { it.copy(modules = filtered) }
    }

    suspend fun installKpm(uri: Uri): Int = kpmRepo.installModule(uri)
}
