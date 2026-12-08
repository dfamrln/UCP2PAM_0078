package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.repositori.AplikasiTernak

fun CreationExtras.aplikasiTernak(): AplikasiTernak = (
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernak
)

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { SesiViewModel(aplikasiTernak().container.repositoryAuth) }
        initializer { LoginViewModel(aplikasiTernak().container.repositoryAuth) }
        initializer { RegisterViewModel(aplikasiTernak().container.repositoryAuth) }
        initializer { HomeViewModel(aplikasiTernak().container.repositoryHewan) }
        initializer { EntryViewModel(aplikasiTernak().container.repositoryHewan) }
        initializer {
            DetailViewModel(
                this.createSavedStateHandle(),
                aplikasiTernak().container.repositoryHewan
            )
        }
        initializer {
            EditViewModel(
                this.createSavedStateHandle(),
                aplikasiTernak().container.repositoryHewan
            )
        }
    }
}
