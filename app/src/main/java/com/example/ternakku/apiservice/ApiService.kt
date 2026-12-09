package com.example.ternakku.apiservice

import com.example.ternakku.modeldata.*
import kotlinx.serialization.json.JsonElement
import retrofit2.http.*

interface ApiService {

    @POST("auth/login")
    suspend fun login(
        @Body request: DataLogin
    ): DataLoginResponse

    @POST("auth/register")
    suspend fun register(
        @Body request: DataRegister
    ): DataMessage


    @GET("hewan")
    suspend fun getAllHewan(
        @Header("Authorization") token: String,
        @Query("search") search: String? = null
    ): DataResponse<List<DataHewan>>

    @GET("hewan/{id}")
    suspend fun getDetailHewan(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): DataResponse<DataHewan>


    @POST("hewan")
    suspend fun insertHewan(
        @Header("Authorization") token: String,
        @Body request: DataHewanRequest
    ): DataResponse<JsonElement>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body request: DataHewanRequest
    ): DataResponse<JsonElement>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): DataResponse<JsonElement>
}