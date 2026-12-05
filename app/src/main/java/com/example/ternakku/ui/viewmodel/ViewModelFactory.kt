package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.AppContainer
import com.example.ternakku.TernakkuApplication

/** Memberi tahu Compose cara membuat ViewModel beserta dependensinya dari AppContainer. */
object ViewModelFactory {
    val factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { AuthViewModel(container().authRepository) }
        initializer { HewanListViewModel(container().hewanRepository) }
        initializer {
            HewanDetailViewModel(createSavedStateHandle(), container().hewanRepository)
        }
        initializer {
            HewanFormViewModel(createSavedStateHandle(), container().hewanRepository)
        }
    }

    private fun CreationExtras.container(): AppContainer =
        (this[APPLICATION_KEY] as TernakkuApplication).container
}
