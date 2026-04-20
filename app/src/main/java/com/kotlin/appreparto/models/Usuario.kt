package com.kotlin.appreparto.models

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName

/**
 * CLase para mapear datos de la BD, formato: .Json
 */
class Usuario(
    //Especificamos campos:
    //identificador igual a la BD,  y variable id tipo string
    @SerializedName("id") val id: String? = null,
    @SerializedName("nombre") var nombre: String,
    @SerializedName("apellidos") var apellidos: String,
    @SerializedName("email") val correo: String,
    @SerializedName("telefono") var telef: String,
    @SerializedName("contrasenha") val pass: String,
    @SerializedName("imagen") var imagen: String? = null,
    @SerializedName("ficha_sesion") val sesionToken: String? = null,
    @SerializedName("esta_disponible") val disponible: Boolean? = null,
    @SerializedName("roles") val roles: ArrayList<Rol>? = null
) {
    override fun toString(): String {
        return "$nombre $apellidos"
    }


    /**
     * Clase para mapear la actualizacion de la imagen del usuario
     */
    fun toJson(): String{
        return Gson().toJson(this)
    }
}