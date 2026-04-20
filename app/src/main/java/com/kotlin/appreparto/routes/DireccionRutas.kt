package com.kotlin.appreparto.routes

import com.kotlin.appreparto.models.Categoria
import com.kotlin.appreparto.models.Direccion
import com.kotlin.appreparto.models.RespuestaHttp
import com.kotlin.appreparto.models.Usuario

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

/**
 * Interfaz utilizada para almacenar rutas al servidor.
 */
interface DireccionRutas {

    @GET("address/findByUser/{id_user}")
    fun getAddress(
        @Path("id_user") idUsuario: String,
        @Header("Authorization") token: String
    ):Call<ArrayList<Direccion>>


    @POST("address/create")
    fun create(
        @Body address: Direccion,
        @Header("Authorization") token: String
    ): Call<RespuestaHttp>

}