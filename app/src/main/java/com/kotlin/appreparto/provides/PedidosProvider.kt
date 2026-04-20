package com.kotlin.appreparto.provides

import android.util.Log
import com.kotlin.appreparto.api.ApiRoutes
import com.kotlin.appreparto.models.Categoria
import com.kotlin.appreparto.models.Direccion
import com.kotlin.appreparto.models.Pedido
import com.kotlin.appreparto.models.RespuestaHttp
import com.kotlin.appreparto.routes.CategoriasRutas
import com.kotlin.appreparto.routes.DireccionRutas
import com.kotlin.appreparto.routes.PedidosRutas
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import java.io.File



/**
 * Clase utilizada para almacenar funciones con rutas al BACKEND.
 */
class PedidosProvider(val token: String) {

    //Variables:
    private var pedidosRutas: PedidosRutas? = null

    /** init:
     * Constructor de Kotlin, es el primer metodo que se inicializa.
     */
    init {
        val api = ApiRoutes()
        pedidosRutas = api.getRutasPedidos(token)
    }

    fun getOrdersBySatus(estatus: String): Call<ArrayList<Pedido>>? {
        return pedidosRutas?.getOrdersByStatus(estatus, token)
    }

    fun getOrdersByClientAndSatus(idCliente: String, estatus: String): Call<ArrayList<Pedido>>? {
        return pedidosRutas?.getOrdersByClientAndStatus(idCliente, estatus, token)
    }

    fun getOrdersByDeliveryAndStatus(idRepartidor: String, estatus: String): Call<ArrayList<Pedido>>? {
        return pedidosRutas?.getOrdersByDeliveryAndStatus(idRepartidor, estatus, token)
    }

    fun create(pedido: Pedido): Call<RespuestaHttp>?{

        return pedidosRutas?.create(pedido, token)
    }

    fun updateToDispatched(pedido: Pedido): Call<RespuestaHttp>?{

        return pedidosRutas?.updateToDispatched(pedido, token)
    }

    fun updateToOnRoad(pedido: Pedido): Call<RespuestaHttp>?{

        return pedidosRutas?.updateToOnRoad(pedido, token)
    }

    fun updateToDelivered(pedido: Pedido): Call<RespuestaHttp>?{

        return pedidosRutas?.updateToDelivered(pedido, token)
    }

    fun updateLatLng(pedido: Pedido): Call<RespuestaHttp>?{

        return pedidosRutas?.updateLatLng(pedido, token)
    }

}