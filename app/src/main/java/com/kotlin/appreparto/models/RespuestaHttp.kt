package com.kotlin.appreparto.models

import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName

class RespuestaHttp(
    @SerializedName("message") val mensaje: String,
    @SerializedName("success") val esExitoso: Boolean,
    @SerializedName("data") val info: JsonObject,
    @SerializedName("error") val error: String
) {
    override fun toString(): String {
        return "RespuestaHttp(mensaje='$mensaje', esExitoso=$esExitoso, info=$info, error='$error')"
    }
}