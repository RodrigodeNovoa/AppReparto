package com.kotlin.appreparto.models

import com.google.gson.annotations.SerializedName

class Rol(
    @SerializedName(value = "id") val id: String,
    @SerializedName(value = "nombre") val nombre: String,
    @SerializedName(value = "imagen") val imagen: String,
    @SerializedName(value = "route") val ruta: String
) {
    override fun toString(): String {
        return "Rol(id='$id', nombre='$nombre', imagen='$imagen', ruta='$ruta')"
    }
}