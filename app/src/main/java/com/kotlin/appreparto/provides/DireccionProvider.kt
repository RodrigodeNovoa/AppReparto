package com.kotlin.appreparto.provides

import android.util.Log
import com.kotlin.appreparto.api.ApiRoutes
import com.kotlin.appreparto.models.Categoria
import com.kotlin.appreparto.models.Direccion
import com.kotlin.appreparto.models.RespuestaHttp
import com.kotlin.appreparto.routes.CategoriasRutas
import com.kotlin.appreparto.routes.DireccionRutas
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import java.io.File



/**
 * Clase utilizada para almacenar funciones con rutas al BACKEND.
 */
class DireccionProvider(val token: String) {

    //Variables:
    private var direccionRutas: DireccionRutas? = null

    /** init:
     * Constructor de Kotlin, es el primer metodo que se inicializa.
     */
    init {
        val api = ApiRoutes()
        direccionRutas = api.getRutasDireccion(token)
    }

    fun getAddress(idUsuario: String): Call<ArrayList<Direccion>>? {
        return direccionRutas?.getAddress(idUsuario, token)
    }

    fun create(direccion: Direccion): Call<RespuestaHttp>?{

        return direccionRutas?.create(direccion, token)
    }

}