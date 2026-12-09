package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val hewan: Hewan? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isDeleting: Boolean = false,
    val deleteError: String? = null,
    val isDeleted: Boolean = false
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository
) : ViewModel() {

    /** id dikirim lewat route "detail/{id}" */
    private val hewanId: Int = checkNotNull(savedStateHandle.get<Int>(Routes.ARG_ID))

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    /** Selalu ambil data terbaru dari server (bukan data lama dari halaman sebelumnya) */
    fun loadHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            hewanRepository.getHewanById(hewanId)
                .onSuccess { hewan ->
                    _uiState.update { current -> current.copy(isLoading = false, hewan = hewan) }
                }
                .onFailure { error ->
                    _uiState.update { current -> current.copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }

    /** Delete */
    fun deleteHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, deleteError = null) }
            hewanRepository.deleteHewan(hewanId)
                .onSuccess {
                    _uiState.update { current -> current.copy(isDeleting = false, isDeleted = true) }
                }
                .onFailure { error ->
                    _uiState.update { current -> current.copy(isDeleting = false, deleteError = error.message) }
                }
        }
    }
}
