package com.example.ternakku.uicontroller.viewmodel


import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.TernakKuApp

fun CreationExtras.aplikasiTernak(): TernakKuApp =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
            as TernakKuApp)

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            LoginViewModel(aplikasiTernak().container.repository)
        }
        initializer {
            RegisterViewModel(aplikasiTernak().container.repository)
        }
        initializer {
            HewanViewModel(aplikasiTernak().container.repository)
        }
    }
}