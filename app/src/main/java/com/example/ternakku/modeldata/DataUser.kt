package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class DataUser(
    val id: String,
    val username: String,
    val email: String = ""
)
