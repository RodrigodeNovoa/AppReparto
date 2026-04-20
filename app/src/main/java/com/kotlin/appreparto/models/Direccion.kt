package com.kotlin.appreparto.models

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName

class Direccion(
    @SerializedName("id") val id: String? = null,
    @SerializedName("id_usuario") val idUsuario: String,
    @SerializedName("direccion") val direccion: String,
    @SerializedName("barrio") val barrio: String,
    @SerializedName("latitud") val latitud: Double,
    @SerializedName("longitud") val longitud: Double
) {

    override fun toString(): String {
        return "Direccion(id=$id, idUsuario='$idUsuario', direccion='$direccion', barrio='$barrio', latitud=$latitud, longitud=$longitud)"
    }

    fun toJson(): String {
        return Gson().toJson(this)
    }
}