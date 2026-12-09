package com.example.ternakku.uicontroller.viewmodel

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import retrofit2.HttpException
import java.io.IOException

fun Throwable.toPesanError(default: String): String =
    when (this) {
        is HttpException -> {
            val body = try {
                response()?.errorBody()?.string()
            } catch (_: Exception) {
                null
            }
            ambilPesanDariServer(body) ?: pesanDariKodeHttp(code(), default)
        }

        is IOException ->
            "Tidak dapat terhubung ke server. Periksa koneksi atau pastikan server sudah berjalan."

        is SerializationException ->
            "Format data dari server tidak sesuai. Hubungi pengembang aplikasi."

        else -> message ?: default
    }


private fun ambilPesanDariServer(body: String?): String? {
    if (body.isNullOrBlank()) return null

    val json = try {
        Json.parseToJsonElement(body).jsonObject
    } catch (_: Exception) {
        return null
    }


    (json["errors"] as? JsonArray)?.let { daftar ->
        val pesan = daftar.mapNotNull { item ->
            when (item) {
                is JsonPrimitive -> item.contentOrNull
                is JsonObject -> listOf("message", "msg")
                    .firstNotNullOfOrNull { key -> (item[key] as? JsonPrimitive)?.contentOrNull }
                else -> null
            }
        }
        if (pesan.isNotEmpty()) return pesan.joinToString("\n")
    }


    return listOf("message", "error")
        .firstNotNullOfOrNull { key -> (json[key] as? JsonPrimitive)?.contentOrNull }
        ?.takeIf { it.isNotBlank() }
}


private fun pesanDariKodeHttp(kode: Int, default: String): String =
    when (kode) {
        400 -> "Data yang dikirim tidak valid."
        401 -> "Sesi berakhir atau email/password salah. Silakan login kembali."
        403 -> "Anda tidak memiliki akses."
        404 -> "Data tidak ditemukan."
        409 -> "Data sudah terdaftar."
        in 500..599 -> "Terjadi kesalahan pada server. Coba lagi nanti."
        else -> default
    }