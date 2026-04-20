package com.kotlin.appreparto.activities

import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import com.google.gson.Gson
import com.kotlin.appreparto.R
import com.kotlin.appreparto.activities.cliente.home.ClienteHomeActivity
import com.kotlin.appreparto.activities.repartidor.home.RepartidorHomeActivity
import com.kotlin.appreparto.activities.restaurante.home.RestauranteHomeActivity
import com.kotlin.appreparto.models.RespuestaHttp
import com.kotlin.appreparto.models.Usuario
import com.kotlin.appreparto.provides.UsuarioProvider
import com.kotlin.appreparto.utils.SharedPref
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    var TAG = "MainActivity"

    var imageViewGoToRegister: ImageView? = null //Null safety
    var editTextEmail: EditText? = null
    var editTextPassword: EditText? = null
    var buttonLogin: Button? = null
    //Conex. Http
    var usuariosProvider = UsuarioProvider()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        //instancio flecha para registrarse
        imageViewGoToRegister = findViewById(R.id.imgview_go_to_registro)
        //instancio los datos para loguearse
        editTextEmail = findViewById(R.id.edit_text_email)
        editTextPassword = findViewById(R.id.edit_text_pass)
        buttonLogin = findViewById(R.id.btn_login)

        /*el simbolo '?' sustituye a una condicion IF anterior,
         donde comprueba si no es nulo, es decir si ya se ha inicializado.
         Si se ha inicializado, es decir, se ha echo click, procede a crear la funcion*/
        imageViewGoToRegister?.setOnClickListener { goToRegistro() }

        //crero funcion al pulsar boton login
        buttonLogin?.setOnClickListener{ login() }

        //Si el usuario ya ha iniciado sesion lo manda a su Home
        getUsuarioFromSession()
    }

    /**Cambia a la pantalla de registro (RegistroActivity)*/
    private fun goToRegistro(){
        val i = Intent(this, RegistroActivity::class.java)
        startActivity(i)
    }
    /**
     * Cambia a la pantalla Home, del Rol Cliente (ClienteHomeActivity)
     */
    private fun goToClienteHome(){
        val i = Intent(this, ClienteHomeActivity::class.java)
        //eliminar el historial de pantallas
        i.flags = FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TASK
        startActivity(i)
    }

    /**
     * Cambia a la pantalla Home, del Rol Restaurante (RestauranteHomeActivity)
     */
    private fun goToRestauranteHome(){
        val i = Intent(this, RestauranteHomeActivity::class.java)
        //eliminar el historial de pantallas
        i.flags = FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TASK
        startActivity(i)
    }

    /**
     * Cambia a la pantalla Home, del Rol Repartidor (RepartidorHomeActivity)
     */
    private fun goToRepartidorHome(){
        val i = Intent(this, RepartidorHomeActivity::class.java)
        //eliminar el historial de pantallas
        i.flags = FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TASK
        startActivity(i)
    }

    /**
     * Cambia a una pantalla de seleccion del Rol, para ususarios con mas de 1 Rol
     */
    private fun goToSelectRol(){
        val i = Intent(this, SelectRolesActivity::class.java)
        //eliminar el historial de pantallas
        i.flags = FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TASK
        startActivity(i)
    }

    /**
     * Recoje los datos introducidos por el usuario.
     */
    private fun login(){
        //constantes que recojen los valores introducidos, si se han introducido !=null
        val email = editTextEmail?.text.toString()
        val pass = editTextPassword?.text.toString()

        if (esFormularioValido(email, pass)){

            usuariosProvider.login(email, pass)?.enqueue(object: Callback<RespuestaHttp>{

                override fun onFailure(call: Call<RespuestaHttp>, t: Throwable) {
                    Log.d("MainActivity", "Se ha producido un error ${t.message}")
                    Toast.makeText(this@MainActivity,"Se ha producido un error en el login${t.message}", Toast.LENGTH_LONG).show()
                }

                override fun onResponse(call: Call<RespuestaHttp>, response: Response<RespuestaHttp>) {

                    Log.d("MainActivity", "Respuesta: ${response.body()}")
                    if(response.body()?.esExitoso == true) {
                        Toast.makeText(this@MainActivity, response.body()?.mensaje, Toast.LENGTH_LONG).show()
                        //guarda sesion de un user
                        guardaUsuarioEnSesion(response.body()?.info.toString())
                        //nos mueve a ubicacion por rol


                    }else{
                        Toast.makeText(this@MainActivity, "Los datos no son correctos.", Toast.LENGTH_LONG).show()
                    }
                }

            })
            Toast.makeText(this, "Bienvenido", Toast.LENGTH_LONG).show()

        }else{
            Toast.makeText(this, "Algo ha ido mal!", Toast.LENGTH_LONG).show()
        }

    }
    /**
     * Almacena el usuario en sesion activa.
     * @param info datos obtenidos en forma se cadena de texto, los convierte a formato json(K,V) y los guarda.
     */
    private fun guardaUsuarioEnSesion(info: String){
        val sharedPref = SharedPref(this)
        val gson = Gson()
        val usuario = gson.fromJson(info, Usuario::class.java)
        sharedPref.saveInfo("usuario", usuario)

        //el usuario tiene mas de un rol
        if (usuario.roles?.size!! > 1){
            goToSelectRol()
        }else{
            //solo 1 rol
            goToClienteHome()
        }
    }

    /**Valida que la contraseña y los datos no sean vacios ni nulos.
     * @param email string recibido de login()
     * @param pass string recibido de login()
     * @return boolean verdadero si NO son vacios */
    private fun esFormularioValido(email: String, pass: String): Boolean{

        if(email.isNullOrBlank()){
            Toast.makeText(this, "Introduzca el correo electronico", Toast.LENGTH_LONG).show()
            return false
        }
        if (pass.isNullOrBlank()){
            Toast.makeText(this, "Introduzca la contraseña", Toast.LENGTH_LONG).show()
            return false
        }
        if(!email.isEmailValid()){
            Toast.makeText(this, "El correo electronico no es valido", Toast.LENGTH_LONG).show()
            return false
        }

        return true
    }
    /** Verifica si el formato en el que ha sido introducido el email es coreecto
     * @return true si el email es correto*/
    //Se pone String. seguido del metodo para poder aplicarlo a cualquier String
    private fun String.isEmailValid(): Boolean{
        return !TextUtils.isEmpty(this) && android.util.Patterns.EMAIL_ADDRESS.matcher(this).matches()
    }

    /**
     * Obtiene los datos de inicio de sesion
     */
    private fun getUsuarioFromSession(){
        val sharedPref = SharedPref(this)
        val gson = Gson()

        //Si el usuario existe en sesion:
        if(!sharedPref.getInfo("usuario").isNullOrBlank()){
            val usuario = gson.fromJson(sharedPref.getInfo("usuario"), Usuario::class.java)

            //si el usuario selecciono el rol
            if(!sharedPref.getInfo("rol").isNullOrBlank()) {
                val rol = sharedPref.getInfo("rol")?.replace("\"","")

                if (rol == "RESTAURANTE"){
                    goToRestauranteHome()
                }
                else if (rol == "CLIENTE"){
                    goToClienteHome()
                }
                else if (rol == "REPARTIDOR"){
                    goToRepartidorHome()
                }
            }else{
                goToClienteHome()
            }


        }
    }

    /** Logs de refuerzo:
     * salida de consola (building)
     * Log.d("MainActivity", "El correo es: $email")
     * Log.d("MainActivity", "La contraseña es: $pass")
     */

}