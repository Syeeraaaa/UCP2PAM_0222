package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class DataHewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String? = null,
    val harga: Int,
    val status: String
)