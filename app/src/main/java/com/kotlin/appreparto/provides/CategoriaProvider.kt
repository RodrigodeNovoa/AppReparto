package com.kotlin.appreparto.provides

import android.util.Log
import com.kotlin.appreparto.api.ApiRoutes
import com.kotlin.appreparto.models.Categoria
import com.kotlin.appreparto.models.RespuestaHttp
import com.kotlin.appreparto.routes.CategoriasRutas
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import java.io.File



/**
 * Clase utilizada para almacenar funciones con rutas al BACKEND.
 */
class CategoriaProvider(val token: String) {

    //Variables:
    private var categoriasRutas: CategoriasRutas? = null

    /** init:
     * Constructor de Kotlin, es el primer metodo que se inicializa.
     */
    init {
        val api = ApiRoutes()
        categoriasRutas = api.getRutasCategorias(token)
    }

    fun getAll(): Call<ArrayList<Categoria>>? {
        return categoriasRutas?.getAll(token)
    }

    fun create(file: File, category: Categoria): Call<RespuestaHttp>?{
        val reqFile = RequestBody.create(MediaType.parse("image/*"), file)
        val image = MultipartBody.Part.createFormData("image", file.name, reqFile)

        Log.d("CATEGORY", category.toJson())

        val requestBody = RequestBody.create(MediaType.parse("text/plain"), category.toJson())

        return categoriasRutas?.create(image, requestBody, token)
    }

}