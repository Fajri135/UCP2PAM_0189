package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Memantau sesi login untuk seluruh aplikasi (dipakai oleh NavHost) */
class SessionViewModel(authRepository: AuthRepository) : ViewModel() {

    /** null = masih membaca DataStore, true = ada token, false = belum login */
    val isLoggedIn: StateFlow<Boolean?> = authRepository.isLoggedIn
        .map<Boolean, Boolean?> { loggedIn -> loggedIn }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
