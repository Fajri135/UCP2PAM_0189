package com.example.ternakku.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val usernameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, usernameError = null, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, errorMessage = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null) }
    }

    /** Aturan validasi sama dengan backend, supaya error tertangkap sebelum request dikirim */
    private fun validate(): Boolean {
        val state = _uiState.value
        val usernameError = when {
            state.username.isBlank() -> "Username wajib diisi"
            state.username.trim().length < 3 -> "Username minimal 3 karakter"
            state.username.trim().contains(" ") -> "Username tidak boleh mengandung spasi"
            else -> null
        }
        val emailError = when {
            state.email.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(state.email.trim()).matches() -> "Format email tidak valid"
            else -> null
        }
        val passwordError = if (state.password.length < 8) "Password minimal 8 karakter" else null
        val confirmPasswordError =
            if (state.confirmPassword != state.password) "Konfirmasi password tidak sama" else null

        _uiState.update {
            it.copy(
                usernameError = usernameError,
                emailError = emailError,
                passwordError = passwordError,
                confirmPasswordError = confirmPasswordError
            )
        }
        return listOf(usernameError, emailError, passwordError, confirmPasswordError).all { it == null }
    }

    fun register() {
        if (!validate()) return
        val state = _uiState.value

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.register(state.username, state.email, state.password)
                .onSuccess {
                    _uiState.update { current -> current.copy(isLoading = false, isSuccess = true) }
                }
                .onFailure { error ->
                    _uiState.update { current -> current.copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }
}
