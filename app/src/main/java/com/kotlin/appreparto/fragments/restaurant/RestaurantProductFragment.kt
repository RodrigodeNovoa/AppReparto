package com.kotlin.appreparto.fragments.restaurant

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.gson.Gson
import com.kotlin.appreparto.R
import com.kotlin.appreparto.adapters.CategoriasAdaptador
import com.kotlin.appreparto.models.Categoria
import com.kotlin.appreparto.models.Producto
import com.kotlin.appreparto.models.RespuestaHttp
import com.kotlin.appreparto.models.Usuario
import com.kotlin.appreparto.provides.CategoriaProvider
import com.kotlin.appreparto.provides.ProductoProvider
import com.kotlin.appreparto.utils.SharedPref
import com.tommasoberlose.progressdialog.ProgressDialogFragment
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

class RestaurantProductFragment : Fragment() {

    val TAG = "ProductFragment"

    var myView: View? = null
    var editTextNombre: EditText? = null
    var editTextDescripcion: EditText? = null
    var editTextPrecio: EditText? = null
    var imageViewProducto1: ImageView? = null
    var imageViewProducto2: ImageView? = null
    var imageViewProducto3: ImageView? = null
    var botonCrear: Button? = null
    var spiner: Spinner? = null

    var imageFile1: File? = null
    var imageFile2: File? = null
    var imageFile3: File? = null

    var categoriasProvedor: CategoriaProvider? = null
    var productosProvedor: ProductoProvider? = null
    var usuario: Usuario? = null
    var sharedPref: SharedPref? = null
    var categorias = ArrayList<Categoria>()
    var idCategoria = ""


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        myView =  inflater.inflate(R.layout.fragment_restaurant_product, container, false)

        //instanciamos
        editTextNombre = myView?.findViewById(R.id.edit_text_prod_nombre)
        editTextDescripcion = myView?.findViewById(R.id.edit_text_prod_descripcion)
        editTextPrecio = myView?.findViewById(R.id.edit_text_prod_precio)
        imageViewProducto1 = myView?.findViewById(R.id.imageview_prod_image1)
        imageViewProducto2 = myView?.findViewById(R.id.imageview_prod_image2)
        imageViewProducto3 = myView?.findViewById(R.id.imageview_prod_image3)
        botonCrear = myView?.findViewById(R.id.btn_crear_producto)
        spiner = myView?.findViewById(R.id.spiner_categorias)

        botonCrear?.setOnClickListener { crearProducto() }

        /*
         * Me invento un codigo unico para cada imagen, para saber cual ha
         * pulsado el ususario y hacer la busqueda en galeria  o la foto.
         */
        imageViewProducto1?.setOnClickListener { seleccionarImagen(101) }
        imageViewProducto2?.setOnClickListener { seleccionarImagen(102) }
        imageViewProducto3?.setOnClickListener { seleccionarImagen(103) }


        sharedPref = SharedPref(requireActivity())

        getUsuarioFromSession()

        categoriasProvedor = CategoriaProvider(usuario?.sesionToken!!)
        productosProvedor = ProductoProvider(usuario?.sesionToken!!)
        getCategorias()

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
     * Obtener todas la categorias creadas por el restaurante
     */
    private fun getCategorias(){
        categoriasProvedor?.getAll()?.enqueue(object: Callback<ArrayList<Categoria>> {

            override fun onResponse(call: Call<ArrayList<Categoria>>, response: Response<ArrayList<Categoria>>
            ) {
                if (response.body() != null){
                    categorias = response?.body()!!

                    val arrayAdapter = ArrayAdapter<Categoria>(requireActivity(), android.R.layout.simple_dropdown_item_1line, categorias)
                    spiner?.adapter = arrayAdapter
                    spiner?.onItemSelectedListener = object: AdapterView.OnItemSelectedListener{
                        override fun onItemSelected(adapterView: AdapterView<*>?, view: View?, position: Int, l: Long)
                        {
                            idCategoria = categorias[position].id!!
                            Log.d(TAG, "Id categoria: $idCategoria")
                        }

                        override fun onNothingSelected(p0: AdapterView<*>?) {
                            TODO("Not yet implemented")
                        }

                    }
                }
            }

            override fun onFailure(call: Call<ArrayList<Categoria>>, t: Throwable) {
                Log.d(TAG, "Error: ${t.message}")
                Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_LONG).show()
            }

        })
    }

    /**
     * Crea producto al pulsar el boton
     */
    private fun crearProducto() {
        val nombre = editTextNombre?.text.toString()
        val descripcion = editTextDescripcion?.text.toString()
        val precioTexto = editTextPrecio?.text.toString()

        val files = ArrayList<File>()

        if (esFormularioValido(nombre, descripcion, precioTexto)){
            val producto = Producto(
                nombre = nombre,
                descripcion = descripcion,
                precio = precioTexto.toDouble(),
                idCategoria = idCategoria
            )

            files.add(imageFile1!!)
            files.add(imageFile2!!)
            files.add(imageFile3!!)

            //Progres dialog
            ProgressDialogFragment.showProgressBar(requireActivity())

            productosProvedor?.create(files, producto)?.enqueue(object: Callback<RespuestaHttp>{

                override fun onResponse(call: Call<RespuestaHttp>, response: Response<RespuestaHttp>) {

                    ProgressDialogFragment.hideProgressBar(requireActivity())

                    Log.d(TAG, "Response: $response")
                    Log.d(TAG, "Body: ${response.body()}")
                    Toast.makeText(requireContext(), response.body()?.mensaje, Toast.LENGTH_LONG).show()

                    if (response.body()?.esExitoso == true){
                        resetFormulario()
                    }
                }

                override fun onFailure(call: Call<RespuestaHttp>, t: Throwable) {
                    ProgressDialogFragment.hideProgressBar(requireActivity())

                    Log.d(TAG, "Error: ${t.message}")
                    Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_LONG).show()
                }

            })
        }
    }

    /**
     * Limpia el formulario
     */
    private fun resetFormulario() {
        editTextNombre?.setText("")
        editTextDescripcion?.setText("")
        editTextPrecio?.setText("")
        imageFile1 = null
        imageFile2 = null
        imageFile3 = null
        imageViewProducto1?.setImageResource(R.drawable.ic_imagen)
        imageViewProducto2?.setImageResource(R.drawable.ic_imagen)
        imageViewProducto3?.setImageResource(R.drawable.ic_imagen)
    }

    /**
     * Valida formulario, 3 campos de texto pero solo una imagen
     * @param nomb, Nombre que se le dara al producto
     * @param descrip, Descripcion del producto
     * @param price, Precio del producto, numerico
     */
    private fun esFormularioValido(nomb: String, descrip: String, price: String): Boolean{
        if (nomb.isNullOrBlank()){
            Toast.makeText(requireContext(), "Introduce el nombre del producto", Toast.LENGTH_LONG).show()
            return false
        }
        if (descrip.isNullOrBlank()){
            Toast.makeText(requireContext(), "Introduce la descripción del producto", Toast.LENGTH_LONG).show()
            return false
        }
        if (price.isNullOrBlank()){
            Toast.makeText(requireContext(), "Introduce el precio del producto", Toast.LENGTH_LONG).show()
            return false
        }
        if (imageFile1 == null){
            Toast.makeText(requireContext(), "Introduce, al menos, la primera imagen", Toast.LENGTH_LONG).show()
            return false
        }
        if (imageFile2 == null){
            Toast.makeText(requireContext(), "Introduce la segunda imagen", Toast.LENGTH_LONG).show()
            return false
        }
        if (imageFile3 == null){
            Toast.makeText(requireContext(), "Introduce la tercera imagen", Toast.LENGTH_LONG).show()
            return false
        }
        if (idCategoria.isNullOrBlank()){
            Toast.makeText(requireContext(), "Selecciona la categoría", Toast.LENGTH_LONG).show()
            return false
        }
        return true
    }


    /**
     * Metodos para seleccionar una imagen de galeria
     * -> https://github.com/Dhaval2404/ImagePicker
     */
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {

            val fileUri = data?.data

            if (requestCode == 101){
                //Archivo que guardo como imagen en el servidor
                imageFile1 = File(fileUri?.path)
                imageViewProducto1?.setImageURI(fileUri)
            }else if (requestCode == 102){
                //Archivo que guardo como imagen en el servidor
                imageFile2 = File(fileUri?.path)
                imageViewProducto2?.setImageURI(fileUri)
            }else if (requestCode == 103){
                //Archivo que guardo como imagen en el servidor
                imageFile3 = File(fileUri?.path)
                imageViewProducto3?.setImageURI(fileUri)
            }
        } else if (resultCode == ImagePicker.RESULT_ERROR) {
            Toast.makeText(requireContext(), ImagePicker.getError(data), Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(requireContext(), "Task Cancelled", Toast.LENGTH_LONG).show()
        }
    }

    private fun seleccionarImagen(requestCode: Int){
        ImagePicker.with(this)
            .crop()
            .compress(1024)
            .maxResultSize(1080, 1080)
            .start(requestCode)

    }

}