package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.TernakApplication

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            SessionViewModel(ternakApplication().container.authRepository)
        }
        initializer {
            LoginViewModel(ternakApplication().container.authRepository)
        }
        initializer {
            RegisterViewModel(ternakApplication().container.authRepository)
        }
        initializer {
            HomeViewModel(
                ternakApplication().container.hewanRepository,
                ternakApplication().container.authRepository
            )
        }
        initializer {
            DetailViewModel(
                createSavedStateHandle(),
                ternakApplication().container.hewanRepository
            )
        }
        initializer {
            DetailViewModel(
                createSavedStateHandle(),
                ternakApplication().container.hewanRepository
            )
        }
        initializer {
            FormViewModel(
                createSavedStateHandle(),
                ternakApplication().container.hewanRepository
            )
        }
    }
}

fun CreationExtras.ternakApplication(): TernakApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakApplication)
