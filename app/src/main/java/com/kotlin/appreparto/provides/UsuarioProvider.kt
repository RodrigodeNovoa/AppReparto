package com.kotlin.appreparto.provides

import com.kotlin.appreparto.api.ApiRoutes
import com.kotlin.appreparto.models.Categoria
import com.kotlin.appreparto.models.RespuestaHttp
import com.kotlin.appreparto.models.Usuario
import com.kotlin.appreparto.routes.UsuarioRutas
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import java.io.File

/**
 * Clase utilizada para almacenar funciones con rutas al BACKEND.
 */
class UsuarioProvider(val token: String? = null) {
    //Variables:
    private var usersRoutes: UsuarioRutas? = null
    private var usersRoutesToken: UsuarioRutas? = null

    /** init:
     * Constructor de Kotlin, es el primer metodo que se inicializa.
     */
    init {
        val api = ApiRoutes()
        usersRoutes = api.getRutasUsuario()

        if (token != null){
            usersRoutesToken = api.getRutasUsuarioConToken(token!!)
        }

    }

    fun getRepartidores(): Call<ArrayList<Usuario>>? {
        return usersRoutesToken?.getRepartidores(token!!)
    }

    fun register(user: Usuario): Call<RespuestaHttp>?{
        return usersRoutes?.register(user)
    }

    fun login(email: String, contrasenha: String): Call<RespuestaHttp>?{
        return usersRoutes?.login(email, contrasenha)
    }

    fun updateSinImagen(user: Usuario): Call<RespuestaHttp>?{
        return usersRoutesToken?.updateSinImagen(user, token!!)
    }

    fun update(file: File, user: Usuario): Call<RespuestaHttp>?{
        val reqFile = RequestBody.create(MediaType.parse("image/*"), file)
        val image = MultipartBody.Part.createFormData("image", file.name, reqFile)
        val requestBody = RequestBody.create(MediaType.parse("text/plain"), user.toJson())

        return usersRoutesToken?.update(image, requestBody, token!!)
    }
}