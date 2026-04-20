package com.kotlin.appreparto.activities.cliente.update

import android.annotation.SuppressLint
import android.app.Activity
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.gson.Gson
import com.kotlin.appreparto.R
import com.kotlin.appreparto.models.RespuestaHttp
import com.kotlin.appreparto.models.Usuario
import com.kotlin.appreparto.provides.UsuarioProvider
import com.kotlin.appreparto.utils.SharedPref
import de.hdodenhof.circleimageview.CircleImageView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

class ClienteUpdateActivity : AppCompatActivity() {

    val TAG = "ClienteUpdateActivity"

    var circleImageUser: CircleImageView? = null
    var editTextNombre: EditText? = null
    var editTextApellidos: EditText? = null
    var editTextTelefono: EditText? = null
    var buttonUpdate: Button? = null

    var sharedPref: SharedPref? = null
    var usuario: Usuario? = null

    var toolbar: Toolbar? = null

    private var imageFile: File? = null
    var usuarioProvider: UsuarioProvider? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cliente_update)

        sharedPref = SharedPref(this)

        toolbar = findViewById(R.id.toolbar)
        toolbar?.title = "Actualizar perfil"
        toolbar?.setTitleTextColor(ContextCompat.getColor(this, R.color.white))
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        circleImageUser = findViewById(R.id.circleimage_user_update)
        editTextNombre = findViewById(R.id.edit_text_nombre)
        editTextApellidos = findViewById(R.id.edit_text_apellidos)
        editTextTelefono = findViewById(R.id.edit_text_telefono)
        buttonUpdate = findViewById(R.id.btn_update_cliente)

        getUsuarioFromSession()
        usuarioProvider = UsuarioProvider(usuario?.sesionToken)

        editTextNombre?.setText(usuario?.nombre)
        editTextApellidos?.setText(usuario?.apellidos)
        editTextTelefono?.setText(usuario?.telef)

        if(!usuario?.imagen.isNullOrBlank()){
            Glide.with(this).load(usuario?.imagen).into(circleImageUser!!)
        }

        circleImageUser?.setOnClickListener { seleccionarImagen() }
        buttonUpdate?.setOnClickListener { actualizarDatos() }

    }

    /**
     * Obtiene los datos de inicio de sesion
     */
    private fun getUsuarioFromSession(){

        val gson = Gson()

        //Si el usuario existe en sesion:
        if(!sharedPref?.getInfo("usuario").isNullOrBlank()){

            usuario = gson.fromJson(sharedPref?.getInfo("usuario"), Usuario::class.java)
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
    }

    /**
     * Metodos para seleccionar una imagen de galeria
     */
    private val startImageForResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()){ result: ActivityResult ->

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

    /**
     * Guardar imagen del usuario
     */
    private fun actualizarDatos(){

        val nombre = editTextNombre?.text.toString()
        val apellidos = editTextApellidos?.text.toString()
        val telefono = editTextTelefono?.text.toString()

        usuario?.nombre = nombre
        usuario?.apellidos = apellidos
        usuario?.telef = telefono

        if (imageFile != null){
            usuarioProvider?.update(imageFile!!, usuario!!)?.enqueue(object: Callback<RespuestaHttp> {

                override fun onResponse(call: Call<RespuestaHttp>, response: Response<RespuestaHttp>) {
                    Log.d(TAG, "Response: $response")
                    Log.d(TAG, "Body: ${response.body()}")

                    Toast.makeText(this@ClienteUpdateActivity, response.body()?.mensaje, Toast.LENGTH_LONG).show()

                    if (response.body()?.esExitoso == true){
                        guardaUsuarioEnSesion(response.body()?.info.toString())
                    }


                }

                override fun onFailure(call: Call<RespuestaHttp>, t: Throwable) {
                    Log.d(TAG, "Error: ${t.message}")
                    Toast.makeText(this@ClienteUpdateActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()

                }
            })
        } else{
            usuarioProvider?.updateSinImagen(usuario!!)?.enqueue(object: Callback<RespuestaHttp> {

                override fun onResponse(call: Call<RespuestaHttp>, response: Response<RespuestaHttp>) {
                    Log.d(TAG, "Response: $response")
                    Log.d(TAG, "Body: ${response.body()}")

                    Toast.makeText(this@ClienteUpdateActivity, response.body()?.mensaje, Toast.LENGTH_LONG).show()

                    if (response.body()?.esExitoso == true){
                        guardaUsuarioEnSesion(response.body()?.info.toString())
                    }


                }

                override fun onFailure(call: Call<RespuestaHttp>, t: Throwable) {
                    Log.d(TAG, "Error: ${t.message}")
                    Toast.makeText(this@ClienteUpdateActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()

                }
            })
        }


    }
}