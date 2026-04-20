package com.kotlin.appreparto.provides

import android.util.Log
import com.kotlin.appreparto.api.ApiRoutes
import com.kotlin.appreparto.models.Categoria
import com.kotlin.appreparto.models.Producto
import com.kotlin.appreparto.models.RespuestaHttp
import com.kotlin.appreparto.routes.CategoriasRutas
import com.kotlin.appreparto.routes.ProductosRutas
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import java.io.File



/**
 * Clase utilizada para almacenar funciones con rutas al BACKEND.
 */
class ProductoProvider(val token: String) {

    //Variables:
    private var productosRutas: ProductosRutas? = null

    /** init:
     * Constructor de Kotlin, es el primer metodo que se inicializa.
     */
    init {
        val api = ApiRoutes()
        productosRutas = api.getRutasProductos(token)
    }

    fun findByCategory(idCategoria: String): Call<ArrayList<Producto>>? {
        return productosRutas?.findByCategory(idCategoria, token)
    }

    fun create(files: List<File>, product: Producto): Call<RespuestaHttp>?{

        val imagenes = arrayOfNulls<MultipartBody.Part>(files.size)

        for (i in 0 until files.size){
            val reqFile = RequestBody.create(MediaType.parse("image/*"), files[i])
            imagenes[i] = MultipartBody.Part.createFormData("image", files[i].name, reqFile)
        }



        Log.d("CATEGORY", product.toJson())

        val requestBody = RequestBody.create(MediaType.parse("text/plain"), product.toJson())

        return productosRutas?.create(imagenes, requestBody, token)
    }

}