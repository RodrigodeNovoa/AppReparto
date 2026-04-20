package com.kotlin.appreparto.fragments.restaurant

import android.app.Activity
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.gson.Gson
import com.kotlin.appreparto.R
import com.kotlin.appreparto.models.Categoria
import com.kotlin.appreparto.models.RespuestaHttp
import com.kotlin.appreparto.models.Usuario
import com.kotlin.appreparto.provides.CategoriaProvider
import com.kotlin.appreparto.utils.SharedPref
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File


class RestaurantCategoryFragment : Fragment() {

    val TAG = "CategoryFragment"

    var myView: View? = null
    var imageViewCategory: ImageView? = null
    var editTextCategory: EditText? = null
    var buttonCreate: Button? = null
    private var imageFile: File? = null

    var categoriaProvider: CategoriaProvider? = null
    var sharedPref: SharedPref? = null
    var usuario: Usuario? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        myView= inflater.inflate(R.layout.fragment_restaurant_category, container, false)

        sharedPref = SharedPref(requireActivity())

        imageViewCategory = myView?.findViewById(R.id.imageview_rest_catego)
        editTextCategory = myView?.findViewById(R.id.edit_text_rest_catego)
        buttonCreate = myView?.findViewById(R.id.btn_crear_catego)

        imageViewCategory?.setOnClickListener { seleccionarImagen() }
        buttonCreate?.setOnClickListener { crearCategoria() }

        getUsuarioFromSession()
        categoriaProvider = CategoriaProvider(usuario?.sesionToken!!)

        return myView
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
     * Captura el nombre de la categoria introducida por el usuario
     */
    private fun crearCategoria(){
        val nombre = editTextCategory?.text.toString()

        if (imageFile != null){

            val categoria = Categoria(nombre = nombre)

            categoriaProvider?.create(imageFile!!, categoria)?.enqueue(object: Callback<RespuestaHttp> {

                override fun onResponse(call: Call<RespuestaHttp>, response: Response<RespuestaHttp>) {
                    Log.d(TAG, "Response: $response")
                    Log.d(TAG, "Body: ${response.body()}")

                    Toast.makeText(requireContext(), response.body()?.mensaje, Toast.LENGTH_LONG).show()

                    if (response.body()?.esExitoso == true){
                        limpiarFormulario()
                    }
                }

                override fun onFailure(call: Call<RespuestaHttp>, t: Throwable) {
                    Log.d(TAG, "Error: ${t.message}")
                    Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
        }else{
            Toast.makeText(requireContext(), "Selecciona una imagen", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Limpiar formulario
     */
    private fun limpiarFormulario(){
        editTextCategory?.setText("")
        imageFile = null
        imageViewCategory?.setImageResource(R.drawable.ic_imagen)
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
                imageViewCategory?.setImageURI(fileUri)

            }else if (resultCode == ImagePicker.RESULT_ERROR){
                Toast.makeText(requireContext(), ImagePicker.getError(data), Toast.LENGTH_LONG).show()
            }else{
                Toast.makeText(requireContext(), "La tarea se ha cancelado", Toast.LENGTH_LONG).show()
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