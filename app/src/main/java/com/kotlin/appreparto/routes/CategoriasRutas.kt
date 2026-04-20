package com.kotlin.appreparto.routes

import com.kotlin.appreparto.models.Categoria
import com.kotlin.appreparto.models.RespuestaHttp

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

/**
 * Interfaz utilizada para almacenar rutas al servidor.
 */
interface CategoriasRutas {

    @GET("categories/getAll")
    fun getAll(
        @Header("Authorization") token: String
    ):Call<ArrayList<Categoria>>

    @Multipart
    @POST("categories/create")
    fun create(
        @Part image: MultipartBody.Part,
        @Part("category") category: RequestBody,
        @Header("Authorization") token: String
    ): Call<RespuestaHttp>

}