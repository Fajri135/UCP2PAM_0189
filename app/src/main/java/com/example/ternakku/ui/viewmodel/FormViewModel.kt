package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.StatusHewan
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormUiState(
    val nama: String = "",
    val jenis: String = "",
    val harga: String = "",
    val tanggalLahir: String = "", // format yyyy-MM-dd, kosong = tidak diisi
    val status: String = StatusHewan.TERSEDIA,
    val namaError: String? = null,
    val jenisError: String? = null,
    val hargaError: String? = null,
    val isEdit: Boolean = false,
    val isLoading: Boolean = false,
    val loadError: String? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false,
    val successMessage: String? = null
)

/** Satu ViewModel untuk dua mode: Tambah (id = -1) dan Edit (id terisi) */
class FormViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val hewanId: Int = savedStateHandle.get<Int>(Routes.ARG_ID) ?: -1
    private val isEdit: Boolean = hewanId != -1

    private val _uiState = MutableStateFlow(FormUiState(isEdit = isEdit))
    val uiState: StateFlow<FormUiState> = _uiState.asStateFlow()

    init {
        if (isEdit) loadHewan()
    }

    /** Mode edit: isi form dengan data terbaru dari server */
    fun loadHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            hewanRepository.getHewanById(hewanId)
                .onSuccess { hewan ->
                    _uiState.update { current ->
                        current.copy(
                            nama = hewan.nama,
                            jenis = hewan.jenis,
                            harga = hewan.harga.toString(),
                            tanggalLahir = hewan.tanggalLahir.orEmpty(),
                            status = hewan.status ?: StatusHewan.TERSEDIA,
                            isLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { current -> current.copy(isLoading = false, loadError = error.message) }
                }
        }
    }

    fun onNamaChange(value: String) {
        _uiState.update { it.copy(nama = value, namaError = null) }
    }

    fun onJenisChange(value: String) {
        _uiState.update { it.copy(jenis = value, jenisError = null) }
    }

    fun onHargaChange(value: String) {
        // hanya angka, maksimal 10 digit
        val digits = value.filter { it.isDigit() }.take(10)
        _uiState.update { it.copy(harga = digits, hargaError = null) }
    }

    fun onTanggalLahirChange(value: String) {
        _uiState.update { it.copy(tanggalLahir = value) }
    }

    fun onStatusChange(value: String) {
        _uiState.update { it.copy(status = value) }
    }

    private fun validate(): Boolean {
        val state = _uiState.value
        val harga = state.harga.toIntOrNull()

        val namaError = if (state.nama.isBlank()) "Nama hewan wajib diisi" else null
        val jenisError = if (state.jenis.isBlank()) "Jenis hewan wajib diisi" else null
        val hargaError = when {
            state.harga.isBlank() -> "Harga wajib diisi"
            harga == null -> "Harga terlalu besar"
            harga <= 0 -> "Harga harus lebih dari 0"
            else -> null
        }

        _uiState.update {
            it.copy(namaError = namaError, jenisError = jenisError, hargaError = hargaError)
        }
        return namaError == null && jenisError == null && hargaError == null
    }

    /** Create (mode tambah) atau Update (mode edit) */
    fun save() {
        if (!validate()) return
        val state = _uiState.value
        val request = HewanRequest(
            nama = state.nama.trim(),
            jenis = state.jenis.trim(),
            tanggalLahir = state.tanggalLahir.ifBlank { null },
            harga = state.harga.toInt(),
            status = state.status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = if (isEdit) {
                hewanRepository.updateHewan(hewanId, request)
            } else {
                hewanRepository.createHewan(request)
            }
            result
                .onSuccess { message ->
                    _uiState.update { current ->
                        current.copy(isSaving = false, isSaved = true, successMessage = message)
                    }
                }
                .onFailure { error ->
                    _uiState.update { current -> current.copy(isSaving = false, errorMessage = error.message) }
                }
        }
    }
}
