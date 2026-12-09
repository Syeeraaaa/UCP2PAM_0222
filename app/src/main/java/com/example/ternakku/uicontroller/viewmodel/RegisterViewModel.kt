package com.example.ternakku.uicontroller.viewmodel

import android.util.Patterns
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
        errorMessage = null
    }

    fun onEmailChange(value: String) {
        email = value
        errorMessage = null
    }

    fun onPasswordChange(value: String) {
        password = value
        errorMessage = null
    }


    private fun validasi(): String? {
        val emailBersih = email.trim()
        return when {
            username.isBlank() -> "Username wajib diisi"
            emailBersih.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(emailBersih).matches() -> "Format email tidak valid"
            password.isBlank() -> "Password wajib diisi"
            else -> null
        }
    }

    fun register() {
        if (loading) return

        validasi()?.let {
            errorMessage = it
            return
        }

        viewModelScope.launch {
            loading = true
            errorMessage = null
            registerSuccess = false

            try {
                repository.register(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
                registerSuccess = true
            } catch (e: Exception) {
                errorMessage = e.toPesanError("Registrasi gagal")
            } finally {
                loading = false
            }
        }
    }
}