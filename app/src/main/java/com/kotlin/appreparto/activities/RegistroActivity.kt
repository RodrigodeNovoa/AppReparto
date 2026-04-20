package com.kotlin.appreparto.activities

import android.content.Intent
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
import com.kotlin.appreparto.models.RespuestaHttp
import com.kotlin.appreparto.models.Usuario
import com.kotlin.appreparto.provides.UsuarioProvider
import com.kotlin.appreparto.utils.SharedPref
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegistroActivity : AppCompatActivity() {

    var TAG = "RegistroActivity"

    var imageViewGoToLogin: ImageView? = null //Null safety

    var editTextNombre: EditText? = null
    var editTextApellidos: EditText? = null
    var editTextEmail: EditText? = null
    var editTextTelefono: EditText? = null
    var editTextPassword: EditText? = null
    var editTextPasswordConfirm: EditText? = null
    var buttonRegistro: Button? = null

    //Conexion Http
    var usuariosProvider = UsuarioProvider()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        imageViewGoToLogin = findViewById((R.id.imgview_go_to_login))

        //le doy el valor de los campos xml a las variables .kt
        editTextNombre = findViewById(R.id.edit_text_nombre)
        editTextApellidos = findViewById(R.id.edit_text_apellidos)
        editTextEmail = findViewById(R.id.edit_text_email)
        editTextTelefono = findViewById(R.id.edit_text_telefono)
        editTextPassword = findViewById(R.id.edit_text_pass)
        editTextPasswordConfirm = findViewById(R.id.edit_text_pass_confirm)
        buttonRegistro = findViewById(R.id.btn_registro)

        /*el simbolo '?' sustituye a una condicion IF anterior,
         donde comprueba si no es nulo, es decir si ya se ha inicializado*/
        imageViewGoToLogin?.setOnClickListener { goToLogin() }

        //crero funcion al pulsar boton registro
        buttonRegistro?.setOnClickListener{ registro() }
    }

    /**Cambia a la pantalla de login (MainActivity)*/
    private fun goToLogin(){
        val i = Intent(this, MainActivity::class.java)
        startActivity(i)
    }

    /**
     * Cambia a la pantalla Home, del Rol cliente (ClienteHomeActivity)
     */
    private fun goToClienteHome(){
        val i = Intent(this, SaveImageActivity::class.java)
        i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(i)
    }

    /**Recoje los datos introducidos por el user*/
    private fun registro(){
        //constantes que recojen los valores introducidos, si se han introducido !=null
        val nombre = editTextNombre?.text.toString()
        val apellidos = editTextApellidos?.text.toString()
        val email = editTextEmail?.text.toString()
        val telefono = editTextTelefono?.text.toString()
        val pass = editTextPassword?.text.toString()
        val passconf = editTextPasswordConfirm?.text.toString()

        if (esFormularioValido(nombre = nombre,apellidos = apellidos,email = email,telefono = telefono, pass = pass, passconf = passconf)){
            val usuario = Usuario(
                nombre = nombre,
                apellidos = apellidos,
                correo = email,
                telef = telefono,
                pass = pass
            )
            usuariosProvider.register(usuario)?.enqueue(object: Callback<RespuestaHttp>{

                //Metodos que trabajan con las peticiones
                override fun onFailure(call: Call<RespuestaHttp>, t: Throwable) {
                   Log.d(TAG, "Se ha producido un error ${t.message}")
                   Toast.makeText(this@RegistroActivity,"Se ha producido un error en el registro ${t.message}", Toast.LENGTH_LONG).show()
                }

                override fun onResponse(call: Call<RespuestaHttp>, response: Response<RespuestaHttp>) {

                    if(response.body()?.esExitoso == true){
                        //guarda sesion de un user
                        guardaUsuarioEnSesion(response.body()?.info.toString())
                        goToClienteHome()
                    }

                    Log.d(TAG, "Respuesta: ${response}")
                    Log.d(TAG, "Cuerpo: ${response.body()}")
                    Toast.makeText(this@RegistroActivity, response.body()?.mensaje, Toast.LENGTH_LONG).show()
                }


            })
        }
    }

    /**
     * Almacena el usuario en sesion activa.
     * @param infoDatos datos obtenidos en forma se cadena de texto, los convierte a formato json(K,V) y los guarda.
     */
    private fun guardaUsuarioEnSesion(infoDatos: String){
        val sharedPref = SharedPref(this)
        val gson = Gson()
        val usuario = gson.fromJson(infoDatos, Usuario::class.java)
        sharedPref.saveInfo("usuario", usuario)
    }


    /**Valida que la contraseña y los datos no sean vacios ni nulos.
     * @param nombre string recibido de registro()
     * @param apellidos string recibido de registro()
     * @param email string recibido de registro()
     * @param telefono string recibido de registro()
     * @param pass string recibido de registro()
     * @param passconf string recibido de registro()
     * @return boolean verdadero si NO son vacios */
    private fun esFormularioValido(nombre: String, apellidos: String, email: String, telefono: String, pass: String, passconf: String): Boolean{

        if(nombre.isNullOrBlank()){
            Toast.makeText(this, "Introduzca el nombre", Toast.LENGTH_LONG).show()
            return false
        }
        if(apellidos.isNullOrBlank()){
            Toast.makeText(this, "Introduzca los apellidos", Toast.LENGTH_LONG).show()
            return false
        }
        if(email.isNullOrBlank()){
            Toast.makeText(this, "Introduzca el correo electronico", Toast.LENGTH_LONG).show()
            return false
        }
        if(telefono.isNullOrBlank()){
            Toast.makeText(this, "Introduzca el telefono", Toast.LENGTH_LONG).show()
            return false
        }
        if (pass.isNullOrBlank()){
            Toast.makeText(this, "Introduzca la contraseña", Toast.LENGTH_LONG).show()
            return false
        }
        if(passconf.isNullOrBlank()){
            Toast.makeText(this, "Introduzca la contraseña, de nuevo", Toast.LENGTH_LONG).show()
            return false
        }
        if (pass != passconf){
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_LONG).show()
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
}