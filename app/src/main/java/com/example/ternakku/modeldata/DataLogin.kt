package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class DataLogin(
    val email: String,
    val password: String
)

@Serializable
data class DataRegister(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class DataLoginResponse(
    val message: String = "",
    val token: String,
    val user: DataUser
)