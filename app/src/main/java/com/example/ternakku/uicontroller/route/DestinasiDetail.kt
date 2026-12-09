package com.example.ternakku.uicontroller.route

import com.example.ternakku.R

object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail"
    override val titleRes = R.string.detail_title

    const val itemId = "id"

    val routeWithArgs = "$route/{$itemId}"

    fun createRoute(id: Int): String {
        return "$route/$id"
    }
}