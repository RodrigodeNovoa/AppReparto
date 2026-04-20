package com.kotlin.appreparto.activities

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.gson.Gson
import com.kotlin.appreparto.R
import com.kotlin.appreparto.activities.cliente.home.ClienteHomeActivity
import com.kotlin.appreparto.models.RespuestaHttp
import com.kotlin.appreparto.models.Usuario
import com.kotlin.appreparto.provides.UsuarioProvider
import com.kotlin.appreparto.utils.SharedPref
import de.hdodenhof.circleimageview.CircleImageView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

class SaveImageActivity : AppCompatActivity() {

    val TAG = "SaveImageActivity"
    var circleImageUser : CircleImageView? = null
    var botonNext: Button? = null
    var botonConfirmar: Button? = null
    var usuarioProvider: UsuarioProvider? = null
    var usuario: Usuario? = null
    var sharedPref: SharedPref? = null

    private var imageFile: File? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_save_image)

        sharedPref = SharedPref(this)
        getUsuarioFromSession()
        usuarioProvider = UsuarioProvider(usuario?.sesionToken)

        circleImageUser = findViewById(R.id.circleimage_user)
        botonNext = findViewById(R.id.btn_next)
        botonConfirmar = findViewById(R.id.btn_confirmar)


        //evento on-click
        circleImageUser?.setOnClickListener { seleccionarImagen() }

        /**
         * Boton saltar paso
         */
        botonNext?.setOnClickListener { goToClienteHome() }

        /**
         * Boton saltar confirmar
         */
        botonConfirmar?.setOnClickListener { saveImage() }
    }

    /**
     * Guardar imagen del usuario
     */
    private fun saveImage(){

        if (imageFile != null && usuario != null){

            usuarioProvider?.update(imageFile!!, usuario!!)?.enqueue(object: Callback<RespuestaHttp>{
                override fun onResponse(call: Call<RespuestaHttp>, response: Response<RespuestaHttp>) {
                    Log.d(TAG, "Response: $response")
                    Log.d(TAG, "Body: ${response.body()}")

                    guardaUsuarioEnSesion(response.body()?.info.toString())

                }

                override fun onFailure(call: Call<RespuestaHttp>, t: Throwable) {
                    Log.d(TAG, "Error: ${t.message}")
                    Toast.makeText(this@SaveImageActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()

                }

            })
        }else{
            Toast.makeText(this, "La imagen y el usuario no pueden ser nulos", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Almacena el usuario en sesion activa.
     * @param info datos obtenidos en forma se cadena de texto, los convierte a formato json(K,V) y los guarda.
     */
    private fun guardaUsuarioEnSesion(info: String){
        val gson = Gson()
        val usuario = gson.fromJson(info, Usuario::class.java)
        sharedPref?.saveInfo("usuario", usuario)
        goToClienteHome()

    }

    /**
     * Cambia a la pantalla Home, del Rol Cliente (ClienteHomeActivity)
     */
    private fun goToClienteHome(){
        val i = Intent(this, ClienteHomeActivity::class.java)
        //eliminar el historial de pantallas
        i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(i)
    }

    /**
     * Obtiene los datos de inicio de sesion
     */
    private fun getUsuarioFromSession(){
        val sharedPref = SharedPref(this)
        val gson = Gson()

        //Si el usuario existe en sesion:
        if(!sharedPref?.getInfo("usuario").isNullOrBlank()){
            usuario = gson.fromJson(sharedPref?.getInfo("usuario"), Usuario::class.java)

        }
    }

    //Constante
    private val startImageForResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()){result: ActivityResult ->

            val resultCode = result.resultCode
            //capturamos la data que nos devulve el metodo createIntent
            val data = result.data

            if (resultCode == Activity.RESULT_OK){
                val fileUri = data?.data
                //Archivo que guardo como imagen en el servidor
                imageFile = File(fileUri?.path)

                circleImageUser?.setImageURI(fileUri)
            }else if (resultCode == ImagePicker.RESULT_ERROR){
                Toast.makeText(this, ImagePicker.getError(data), Toast.LENGTH_LONG).show()
            }else{
                Toast.makeText(this, "La tarea se ha cancelado", Toast.LENGTH_LONG).show()
            }


    }

    private fun seleccionarImagen(){

        ImagePicker.with(this)
            .crop()
            .compress(1024)
            .maxResultSize(1080, 1080)
            .createIntent { intent ->
                startImageForResult.launch(intent)
            }

    }
}