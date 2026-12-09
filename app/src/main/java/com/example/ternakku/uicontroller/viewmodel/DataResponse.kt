package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class DataResponse<T>(
    val success: Boolean = true,
    val message: String = "",
    val data: T? = null
)
