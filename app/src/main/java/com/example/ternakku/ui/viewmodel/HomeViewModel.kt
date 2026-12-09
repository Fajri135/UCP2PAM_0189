package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val hewanList: List<Hewan> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class HomeViewModel(
    private val hewanRepository: HewanRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val username: StateFlow<String> = authRepository.username
        .map { name -> name.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    private var loadJob: Job? = null
    private var searchJob: Job? = null

    /** Read: ambil data dari API sesuai kata kunci yang sedang aktif */
    fun loadHewan() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            hewanRepository.getAllHewan(_uiState.value.searchQuery)
                .onSuccess { list ->
                    _uiState.update { current -> current.copy(isLoading = false, hewanList = list) }
                }
                .onFailure { error ->
                    _uiState.update { current -> current.copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }

    /** Search ke server dengan jeda 400 ms (debounce) supaya tidak request di setiap huruf */
    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            loadHewan()
        }
    }

    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }
}
