package com.example.ternakku.repository

import com.example.ternakku.apiservice.ApiConfig
import com.example.ternakku.apiservice.ApiService
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.DataHewanRequest
import com.example.ternakku.modeldata.DataLogin
import com.example.ternakku.modeldata.DataRegister

class RepositoryTernak(
    private val api: ApiService = ApiConfig.service,
    private val sessionManager: SessionManager
) {

    val session = sessionManager.session

    suspend fun login(
        email: String,
        password: String
    ) {
        val response = api.login(
            DataLogin(
                email = email,
                password = password
            )
        )

        sessionManager.saveSession(
            token = response.token,
            username = response.user.username
        )
    }

    suspend fun register(
        username: String,
        email: String,
        password: String
    ) {
        api.register(
            DataRegister(
                username = username,
                email = email,
                password = password
            )
        )
    }

    suspend fun logout() {
        sessionManager.clearSession()
    }

    private suspend fun getBearerToken(): String {
        val token = sessionManager.getToken()
            ?: throw IllegalStateException(
                "Silakan login terlebih dahulu"
            )

        return "Bearer $token"
    }

    suspend fun getAllHewan(
        search: String? = null
    ): List<DataHewan> {
        return api.getAllHewan(
            token = getBearerToken(),
            search = search
        ).data.orEmpty()
    }

    suspend fun getDetailHewan(
        id: String
    ): DataHewan {
        val response = api.getDetailHewan(
            token = getBearerToken(),
            id = id
        )
        return response.data
            ?: throw IllegalStateException(
                response.message.ifBlank { "Data hewan tidak ditemukan" }
            )
    }

    suspend fun insertHewan(
        request: DataHewanRequest
    ) {
        api.insertHewan(
            token = getBearerToken(),
            request = request
        )
    }

    suspend fun updateHewan(
        id: String,
        request: DataHewanRequest
    ) {
        api.updateHewan(
            token = getBearerToken(),
            id = id,
            request = request
        )
    }

    suspend fun deleteHewan(
        id: String
    ) {
        api.deleteHewan(
            token = getBearerToken(),
            id = id
        )
    }
}