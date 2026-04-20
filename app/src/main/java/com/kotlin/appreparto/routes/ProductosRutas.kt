package com.kotlin.appreparto.routes

import com.kotlin.appreparto.models.Categoria
import com.kotlin.appreparto.models.Producto
import com.kotlin.appreparto.models.RespuestaHttp

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

/**
 * Interfaz utilizada para almacenar rutas al servidor.
 */
interface ProductosRutas {

    @GET("products/findByCategory/{id_category}")
    fun findByCategory(
        @Path("id_category") idCategoria: String,
        @Header("Authorization") token: String
    ):Call<ArrayList<Producto>>

    //Los valores aqui deben ser igual al BackEnd (Rutas y Controlador de product)
    @Multipart
    @POST("products/create")
    fun create(
        @Part images: Array<MultipartBody.Part?>,
        @Part("product") product: RequestBody,
        @Header("Authorization") token: String
    ): Call<RespuestaHttp>

}