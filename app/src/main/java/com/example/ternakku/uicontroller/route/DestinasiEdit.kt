package com.example.ternakku.uicontroller.route

import com.example.ternakku.R

object DestinasiEdit : DestinasiNavigasi {
    override val route = "edit"
    override val titleRes = R.string.form_edit_title

    const val itemId = "id"

    val routeWithArgs = "$route/{$itemId}"

    fun createRoute(id: Int): String {
        return "$route/$id"
    }
}