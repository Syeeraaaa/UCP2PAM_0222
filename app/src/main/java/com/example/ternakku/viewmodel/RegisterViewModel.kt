package com.example.ternakku.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repository.RepositoryTernak
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val repository: RepositoryTernak
) : ViewModel() {

    var username by mutableStateOf("")
        private set

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var loading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var registerSuccess by mutableStateOf(false)
        private set

    fun onUsernameChange(value: String) {
        username = value
    }

    fun onEmailChange(value: String) {
        email = value
    }

    fun onPasswordChange(value: String) {
        password = value
    }

    fun register() {
        if (loading) return

        viewModelScope.launch {
            loading = true
            errorMessage = null
            registerSuccess = false

            try {
                repository.register(
                    username = username,
                    email = email,
                    password = password
                )

                registerSuccess = true

            } catch (e: Exception) {
                errorMessage = e.message ?: "Registrasi gagal"
            }

            loading = false
        }
    }
}
