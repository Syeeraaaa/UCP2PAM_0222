package com.example.ternakku.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.DataHewanRequest
import com.example.ternakku.repository.RepositoryTernak
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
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

    // ===== Pencarian =====

    var kataKunci by mutableStateOf("")
        private set

    private var jobAmbilData: Job? = null
    private var jobJedaCari: Job? = null


    fun onKataKunciChange(value: String) {
        kataKunci = value
        jobJedaCari?.cancel()
        jobJedaCari = viewModelScope.launch {
            delay(400)
            getAllHewan()
        }
    }

    /** Mengosongkan pencarian dan menampilkan semua hewan lagi. */
    fun hapusKataKunci() {
        jobJedaCari?.cancel()
        kataKunci = ""
        getAllHewan()
    }

    /** Mengambil daftar hewan sesuai kata kunci yang sedang aktif. */
    fun getAllHewan() {
        jobAmbilData?.cancel()
        jobAmbilData = viewModelScope.launch {
            loading = true
            errorMessage = null

            try {
                listHewan = repository.getAllHewan(
                    search = kataKunci.trim().ifBlank { null }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = e.toPesanError("Gagal mengambil data hewan")
            } finally {
                // Hanya permintaan yang masih aktif yang boleh mematikan loading
                if (isActive) loading = false
            }
        }
    }

    // ===== Detail & CRUD =====

    fun getDetailHewan(id: String) {
        viewModelScope.launch {
            loading = true
            errorMessage = null

            try {
                detailHewan = repository.getDetailHewan(id)
            } catch (e: Exception) {
                errorMessage = e.toPesanError("Gagal mengambil detail hewan")
            } finally {
                loading = false
            }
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
                errorMessage = e.toPesanError("Gagal menambahkan hewan")
            } finally {
                saving = false
            }
        }
    }


    fun updateHewan(
        id: String,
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
                errorMessage = e.toPesanError("Gagal mengubah data hewan")
            } finally {
                saving = false
            }
        }
    }


    fun deleteHewan(id: String) {
        viewModelScope.launch {
            saving = true
            errorMessage = null

            try {
                repository.deleteHewan(id)
                getAllHewan()
            } catch (e: Exception) {
                errorMessage = e.toPesanError("Gagal menghapus hewan")
            } finally {
                saving = false
            }
        }
    }
}