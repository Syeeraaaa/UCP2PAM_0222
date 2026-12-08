package com.example.ternakku.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repository.RepositoryTernak
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: RepositoryTernak
) : ViewModel() {

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var loading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun onEmailChange(value: String) {
        email = value
    }

    fun onPasswordChange(value: String) {
        password = value
    }

    fun login() {
        if (loading) return

        viewModelScope.launch {
            loading = true
            errorMessage = null

            try {
                repository.login(email, password)
            } catch (e: Exception) {
                errorMessage = e.message ?: "Login gagal"
            }

            loading = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }
}
