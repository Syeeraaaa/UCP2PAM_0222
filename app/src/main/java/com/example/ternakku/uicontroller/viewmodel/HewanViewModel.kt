package com.example.ternakku.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.DataHewanRequest
import com.example.ternakku.repository.RepositoryTernak
import kotlinx.coroutines.launch

class HewanViewModel(
    private val repository: RepositoryTernak
) : ViewModel() {

    var listHewan by mutableStateOf<List<DataHewan>>(emptyList())
        private set

    var detailHewan by mutableStateOf<DataHewan?>(null)
        private set

    var loading by mutableStateOf(false)
        private set

    var saving by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set


    fun getAllHewan() {
        viewModelScope.launch {
            loading = true
            errorMessage = null

            try {
                listHewan = repository.getAllHewan()
            } catch (e: Exception) {
                errorMessage = e.message ?: "Gagal mengambil data hewan"
            }

            loading = false
        }
    }


    fun getDetailHewan(id: Int) {
        viewModelScope.launch {
            loading = true
            errorMessage = null

            try {
                detailHewan = repository.getDetailHewan(id)
            } catch (e: Exception) {
                errorMessage = e.message ?: "Gagal mengambil detail hewan"
            }

            loading = false
        }
    }


    fun insertHewan(request: DataHewanRequest) {
        viewModelScope.launch {
            saving = true
            errorMessage = null

            try {
                repository.insertHewan(request)
                getAllHewan()
            } catch (e: Exception) {
                errorMessage = e.message ?: "Gagal menambahkan hewan"
            }

            saving = false
        }
    }


    fun updateHewan(
        id: Int,
        request: DataHewanRequest
    ) {
        viewModelScope.launch {
            saving = true
            errorMessage = null

            try {
                repository.updateHewan(id, request)
                getAllHewan()
                getDetailHewan(id)
            } catch (e: Exception) {
                errorMessage = e.message ?: "Gagal mengubah data hewan"
            }

            saving = false
        }
    }


    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            saving = true
            errorMessage = null

            try {
                repository.deleteHewan(id)
                getAllHewan()
            } catch (e: Exception) {
                errorMessage = e.message ?: "Gagal menghapus hewan"
            }

            saving = false
        }
    }
}
