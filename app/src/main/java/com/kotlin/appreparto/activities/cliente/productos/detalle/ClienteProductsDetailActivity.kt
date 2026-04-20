package com.kotlin.appreparto.activities.cliente.productos.detalle

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.denzcoskun.imageslider.ImageSlider
import com.denzcoskun.imageslider.constants.ScaleTypes
import com.denzcoskun.imageslider.models.SlideModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.kotlin.appreparto.R
import com.kotlin.appreparto.models.Producto
import com.kotlin.appreparto.utils.SharedPref

class ClienteProductsDetailActivity : AppCompatActivity() {

    val TAG = "ProductsDetail"
    var producto: Producto? = null
    val gson = Gson()

    var imageSlider: ImageSlider? = null

    var textViewNombre: TextView? = null
    var textViewDescripcion: TextView? = null
    var textViewPrecio: TextView? = null
    var textViewContador: TextView? = null

    var imageViewAdd: ImageView? = null
    var imageViewRemove: ImageView? = null
    var buttonAdd: Button? = null

    var contador = 1
    var precioProducto = 0.0

    var sharedPref: SharedPref? = null
    var productosSeleccionados = ArrayList<Producto>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cliente_products_detail)

        producto = gson.fromJson(intent.getStringExtra("producto"), Producto::class.java)
        sharedPref = SharedPref(this)

        imageSlider = findViewById(R.id.imageslider)

        textViewNombre = findViewById(R.id.textview_NomProDetallado)
        textViewDescripcion = findViewById(R.id.textview_DesProDetallado)
        textViewPrecio = findViewById(R.id.textview_precioDetalle)
        textViewContador = findViewById(R.id.textview_contador)

        imageViewAdd = findViewById(R.id.imageview_add)
        imageViewRemove = findViewById(R.id.imageview_remove)
        buttonAdd = findViewById(R.id.btn_add_producto)

        //Establecemos valores a las variables ya inicializadas

        val imageList = ArrayList<SlideModel>()
        imageList.add(SlideModel(producto?.image1, ScaleTypes.CENTER_CROP))
        imageList.add(SlideModel(producto?.image2, ScaleTypes.CENTER_CROP))
        imageList.add(SlideModel(producto?.image3, ScaleTypes.CENTER_CROP))

        imageSlider?.setImageList(imageList)

        textViewNombre?.text = producto?.nombre
        textViewDescripcion?.text = producto?.descripcion
        textViewPrecio?.text = "${producto?.precio}€"

        imageViewAdd?.setOnClickListener { addItem() }
        imageViewRemove?.setOnClickListener { removeItem() }

        buttonAdd?.setOnClickListener { addToBag() }

        getProductosFromSharedPref()

    }

    /**
     * Al pulsar el boton crea una lista con los productos seleccionados
     * y la guarda en sharedPref junto a una clave.
     */
    private fun addToBag(){
        //obtengo indice del producto si es que existe en sharedPref
        val index = getIndexOf(producto?.id!!)

        if (index == -1){
            //este producto aun no existe en sharedPref
            if (producto?.cantidad == null){
                //para que la cantidad nunca sea null, y poder sumar numeros.
                producto?.cantidad = 1
            }
            productosSeleccionados.add(producto!!)
        }
        else {
            //Ya existe el producto, debemos editar la cantidad
            productosSeleccionados[index].cantidad = contador
        }

        sharedPref?.saveInfo("orden", productosSeleccionados)

        Toast.makeText(this, "Producto agregado", Toast.LENGTH_LONG).show()
    }
    /**
     * Obtiene el carrito de compra del usuario, y muestra los productos de distintas categorias o no,
     * seleccionados por el usuario.
     */
    private fun getProductosFromSharedPref(){
        if (!sharedPref?.getInfo("orden").isNullOrBlank()){
            //constante que transforma objetos tipo json a un array list tipo producto
            val type = object: TypeToken<ArrayList<Producto>>(){}.type
            productosSeleccionados = gson.fromJson(sharedPref?.getInfo("orden"), type)

            val index = getIndexOf(producto?.id!!)

            if (index != -1){
                producto?.cantidad = productosSeleccionados[index].cantidad
                textViewContador?.text = "${producto?.cantidad}"

                //Si me vuelve a dar error de null pointer, revisar esto:
                //precioProducto = (producto?.precio!!) * (producto?.cantidad ?:0)
                precioProducto = producto?.precio!! * producto?.cantidad!!
                textViewPrecio?.text = "${precioProducto}€"

                buttonAdd?.setText("Actualizar Producto")
            }


            for(prod in productosSeleccionados){
                Log.d(TAG, "Shared pref: $prod")
            }
        }
    }

    /**
     * Compara si un producto ya existe en sharedPref, y si existe, edita la cantidad.
     * Para no tener que crear 2 productos del mismo tipo.
     */
    private fun getIndexOf(idProducto: String): Int {
        var pos = 0

        for (prod in productosSeleccionados){
            if (prod.id == idProducto){
                return pos
            }
            pos++
        }
        return -1
    }

    /**
     * Multiplica el precio de los productos por la cantidad seleccionada,
     * a la vez que suma 1 a dicha cantidad, cada vez que pulsamos el boton +.
     */
    private fun addItem(){
        contador++
        precioProducto = producto?.precio!! * contador
        producto?.cantidad = contador

        textViewContador?.text = "${producto?.cantidad}"
        textViewPrecio?.text = "${precioProducto}€"
    }

    /**
     * Multiplica el precio de los productos por la cantidad seleccionada,
     * a la vez que resta 1 a dicha cantidad, cada vez que pulsamos el boton -.
     */
    private fun removeItem(){
        //validamos que haya al menos 1 item.
        if (contador > 1){

            contador--
            precioProducto = producto?.precio!! * contador
            producto?.cantidad = contador

            textViewContador?.text = "${producto?.cantidad}"
            textViewPrecio?.text = "${precioProducto}€"
        }


    }

}