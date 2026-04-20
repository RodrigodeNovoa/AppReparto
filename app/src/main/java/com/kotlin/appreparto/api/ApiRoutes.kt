package com.kotlin.appreparto.api

import com.kotlin.appreparto.routes.CategoriasRutas
import com.kotlin.appreparto.routes.DireccionRutas
import com.kotlin.appreparto.routes.PedidosRutas
import com.kotlin.appreparto.routes.ProductosRutas
import com.kotlin.appreparto.routes.UsuarioRutas

class ApiRoutes {

    val API_URL = "http://192.168.1.33:3000/api/"
    val retrofit = RetrofitClient()

    fun getRutasUsuario(): UsuarioRutas{
        return retrofit.getClient(API_URL).create(UsuarioRutas::class.java)
    }

    fun getRutasUsuarioConToken(token: String): UsuarioRutas{
        return retrofit.getClientWithToken(API_URL, token).create(UsuarioRutas::class.java)
    }

    fun getRutasCategorias(token: String): CategoriasRutas{
        return retrofit.getClientWithToken(API_URL, token).create(CategoriasRutas::class.java)
    }
    fun getRutasDireccion(token: String): DireccionRutas{
        return retrofit.getClientWithToken(API_URL, token).create(DireccionRutas::class.java)
    }

    fun getRutasPedidos(token: String): PedidosRutas{
        return retrofit.getClientWithToken(API_URL, token).create(PedidosRutas::class.java)
    }

    fun getRutasProductos(token: String): ProductosRutas{
        return retrofit.getClientWithToken(API_URL, token).create(ProductosRutas::class.java)
    }
}