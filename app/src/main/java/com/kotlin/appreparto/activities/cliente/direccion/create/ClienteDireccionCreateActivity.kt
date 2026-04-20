package com.kotlin.appreparto.activities.cliente.direccion.create

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.kotlin.appreparto.R
import com.kotlin.appreparto.activities.cliente.direccion.lista.ClienteDireccionListaActivity
import com.kotlin.appreparto.activities.cliente.direccion.map.ClienteDireccionMapActivity
import com.kotlin.appreparto.models.Direccion
import com.kotlin.appreparto.models.RespuestaHttp
import com.kotlin.appreparto.models.Usuario
import com.kotlin.appreparto.provides.DireccionProvider
import com.kotlin.appreparto.utils.SharedPref
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ClienteDireccionCreateActivity : AppCompatActivity() {

    val TAG = "DireccionCreate"
    var toolbar: Toolbar? = null
    var editTextRefPoint: EditText? = null
    var editTextDireccion: EditText? = null
    var editTextBarrio: EditText? = null
    var botonCrearDireccion: Button? = null

    var latitud = 0.0
    var longitud = 0.0

    var direccionProvider: DireccionProvider? = null
    var sharedPref: SharedPref? = null
    var usuario: Usuario? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cliente_direccion_create)

        sharedPref = SharedPref(this)
        getUsuarioFromSession()
        direccionProvider = DireccionProvider(usuario?.sesionToken!!)

        toolbar = findViewById(R.id.toolbar)
        editTextRefPoint = findViewById(R.id.edit_text_ref_point)
        editTextDireccion = findViewById(R.id.edit_text_direccion)
        editTextBarrio = findViewById(R.id.edit_text_barrio)
        botonCrearDireccion = findViewById(R.id.btn_create_direccion)

        toolbar?.setTitleTextColor(ContextCompat.getColor(this, R.color.black))
        toolbar?.title = "Nueva dirección"
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)


        editTextRefPoint?.setOnClickListener { goToDireccionMapa() }

        botonCrearDireccion?.setOnClickListener { createDireccion() }
    }

    var resultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){ result ->

        if (result.resultCode == Activity.RESULT_OK){
            val datos = result.data
            val ciudad = datos?.getStringExtra("ciudad")
            val pais = datos?.getStringExtra("pais")
            val direccion = datos?.getStringExtra("direccion")
            latitud = datos?.getDoubleExtra("lat", 0.0)!!
            longitud = datos?.getDoubleExtra("lng", 0.0)!!

            editTextRefPoint?.setText("$direccion")

            Log.d(TAG, "Ciudad: $ciudad")
            Log.d(TAG, "Direccion: $direccion")
            Log.d(TAG, "Pais: $pais")
            Log.d(TAG, "Latitud: $latitud")
            Log.d(TAG, "Longitud: $longitud")

        }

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
     * Metodo para ir a la pantalla Mapa
     */
    private fun goToDireccionMapa(){
        val i = Intent(this, ClienteDireccionMapActivity::class.java)
        resultLauncher.launch(i)
    }
    /**
     * Recopila los datos y crea la direccion
     */
    private fun createDireccion(){

        val direccion = editTextDireccion?.text.toString()
        val barrio = editTextBarrio?.text.toString()

        if (esFormularioValido(direccion, barrio)){

            val modeloDireccion = Direccion(
                direccion = direccion,
                barrio = barrio,
                idUsuario = usuario?.id!!,
                latitud = latitud,
                longitud = longitud
            )
            direccionProvider?.create(modeloDireccion)?.enqueue(object: Callback<RespuestaHttp>{
                override fun onResponse(call: Call<RespuestaHttp>, response: Response<RespuestaHttp>) {

                    if (response.body() != null){
                        Toast.makeText(this@ClienteDireccionCreateActivity, response.body()?.mensaje, Toast.LENGTH_LONG).show()
                        goToDireccionLista()
                    }
                    else{
                        Toast.makeText(this@ClienteDireccionCreateActivity, "Ocurrio un error en la peticion", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<RespuestaHttp>, t: Throwable) {

                    Toast.makeText(this@ClienteDireccionCreateActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()
                }

            })
        }

    }

    /**
     * Volver a la pantalla anterior a esta
     */
    private fun goToDireccionLista(){
        val i = Intent(this, ClienteDireccionListaActivity::class.java)
        startActivity(i)
    }

    /**
     * Valida el formulario con tu localizacion
     * @param direccion
     * @param barrio
     * @return True, False
     */
    private fun esFormularioValido(direccion: String, barrio: String): Boolean{

        if (direccion.isNullOrBlank()){
            Toast.makeText(this, "Introduce la direccion", Toast.LENGTH_LONG).show()
            return false
        }
        if (barrio.isNullOrBlank()){
            Toast.makeText(this, "Introduce el barrio", Toast.LENGTH_LONG).show()
            return false
        }
        if (latitud == 0.0){
            Toast.makeText(this, "Selecciona la ubicacion", Toast.LENGTH_LONG).show()
            return false
        }
        if (longitud == 0.0){
            Toast.makeText(this, "Selecciona la ubicacion", Toast.LENGTH_LONG).show()
            return false
        }
        return true
    }

}