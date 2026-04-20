package com.kotlin.appreparto.routes

import android.util.JsonToken
import com.kotlin.appreparto.models.Categoria
import com.kotlin.appreparto.models.RespuestaHttp
import com.kotlin.appreparto.models.Usuario
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part

/**
 * Interfaz utilizada para almacenar rutas al servidor.
 */
interface UsuarioRutas {

    @GET("users/findDeliveryMen")
    fun getRepartidores(
        @Header("Authorization") token: String
    ):Call<ArrayList<Usuario>>

    @POST("users/create")
    fun register(@Body user: Usuario):Call<RespuestaHttp>

    @FormUrlEncoded
    @POST("users/login")
    fun login(@Field("email") email: String, @Field("contrasenha") contrasenha: String):Call<RespuestaHttp>

    @Multipart
    @PUT("users/update")
    fun update(
        @Part image: MultipartBody.Part,
        @Part("user") user: RequestBody,
        @Header("Authorization") token: String
    ): Call<RespuestaHttp>

    @PUT("users/updateSinImagen")
    fun updateSinImagen(
        @Body user: Usuario,
        @Header("Authorization") token: String
    ): Call<RespuestaHttp>

}