package com.kotlin.appreparto.routes

import com.kotlin.appreparto.models.Categoria
import com.kotlin.appreparto.models.Direccion
import com.kotlin.appreparto.models.Pedido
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
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

/**
 * Interfaz utilizada para almacenar rutas al servidor.
 */
interface PedidosRutas {

    @GET("orders/findByStatus/{status}")
    fun getOrdersByStatus(
        @Path("status") estatus: String,
        @Header("Authorization") token: String
    ):Call<ArrayList<Pedido>>

    @GET("orders/findByClientAndStatus/{id_client}/{status}")
    fun getOrdersByClientAndStatus(
        @Path("id_client") idCliente: String,
        @Path("status") estatus: String,
        @Header("Authorization") token: String
    ):Call<ArrayList<Pedido>>

    @GET("orders/findByDeliveryAndStatus/{id_delivery}/{status}")
    fun getOrdersByDeliveryAndStatus(
        @Path("id_delivery") idRepartidor: String,
        @Path("status") estatus: String,
        @Header("Authorization") token: String
    ):Call<ArrayList<Pedido>>

    @POST("orders/create")
    fun create(
        @Body order: Pedido,
        @Header("Authorization") token: String
    ): Call<RespuestaHttp>

    @PUT("orders/updateToDispatched")
    fun updateToDispatched(
        @Body order: Pedido,
        @Header("Authorization") token: String
    ): Call<RespuestaHttp>

    @PUT("orders/updateToOnRoad")
    fun updateToOnRoad(
        @Body order: Pedido,
        @Header("Authorization") token: String
    ): Call<RespuestaHttp>

    @PUT("orders/updateToDelivered")
    fun updateToDelivered(
        @Body order: Pedido,
        @Header("Authorization") token: String
    ): Call<RespuestaHttp>

    @PUT("orders/updateLatLng")
    fun updateLatLng(
        @Body order: Pedido,
        @Header("Authorization") token: String
    ): Call<RespuestaHttp>
}
