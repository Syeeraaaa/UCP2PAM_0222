package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class DataUser(
    val id: Int,
    val username: String,
    val email: String
)