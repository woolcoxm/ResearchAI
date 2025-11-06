package com.example.researchai.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.researchai.data.ResearchCache
import com.example.researchai.data.model.ResearchReport
import com.example.researchai.data.repository.SimpleResearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResearchViewModel @Inject constructor(
    private val researchRepository: SimpleResearchRepository,
    private val researchCache: ResearchCache
) : ViewModel() {

    private val _uiState = MutableStateFlow<ResearchUiState>(ResearchUiState.Idle)
    val uiState: StateFlow<ResearchUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun startResearch(query: String) {
        if (query.isBlank()) return

        // Check the cache first
        val cachedReport = researchCache.get(query)
        if (cachedReport != null) {
            _uiState.value = ResearchUiState.Success(cachedReport)
            return
        }

        viewModelScope.launch {
            try {
                _uiState.value = ResearchUiState.Loading
                val result = researchRepository.performResearch(query)
                when {
                    result.isSuccess -> {
                        val report = result.getOrThrow()
                        researchCache.put(query, report) // Save to cache
                        _uiState.value = ResearchUiState.Success(report)
                    }
                    else -> {
                        _uiState.value = ResearchUiState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
                    }
                }
            } catch (e: Exception) {
                _uiState.value = ResearchUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
    
    fun getHistory(): List<Pair<String, ResearchReport>> {
        return researchCache.getAll()
    }

    fun clearHistory() {
        researchCache.clear()
    }

    fun resetState() {
        _uiState.value = ResearchUiState.Idle
    }
}

sealed class ResearchUiState {
    object Idle : ResearchUiState()
    object Loading : ResearchUiState()
    data class Success(val report: ResearchReport) : ResearchUiState()
    data class Error(val message: String) : ResearchUiState()
}
