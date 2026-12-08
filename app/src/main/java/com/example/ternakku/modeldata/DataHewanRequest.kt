package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class DataHewanRequest(
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String,
    val harga: Int,
    val status: String
)