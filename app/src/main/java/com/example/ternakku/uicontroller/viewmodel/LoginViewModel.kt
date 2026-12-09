package com.example.ternakku.uicontroller.viewmodel

import android.util.Patterns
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

    var isSuccess by mutableStateOf(false)
        private set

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
            emailBersih.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(emailBersih).matches() -> "Format email tidak valid"
            password.isBlank() -> "Password wajib diisi"
            else -> null
        }
    }

    fun login() {
        if (loading) return

        validasi()?.let {
            errorMessage = it
            return
        }

        viewModelScope.launch {
            loading = true
            errorMessage = null
            isSuccess = false

            try {
                repository.login(email.trim(), password)
                isSuccess = true
            } catch (e: Exception) {
                errorMessage = e.toPesanError("Login gagal")
            } finally {
                loading = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }
}