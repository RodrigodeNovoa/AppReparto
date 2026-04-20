package com.kotlin.appreparto.activities.cliente.productos.lista

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.kotlin.appreparto.R
import com.kotlin.appreparto.adapters.ProductosAdaptador
import com.kotlin.appreparto.models.Producto
import com.kotlin.appreparto.models.Usuario
import com.kotlin.appreparto.provides.ProductoProvider
import com.kotlin.appreparto.utils.SharedPref
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ClienteProductsListActivity : AppCompatActivity() {

    val TAG = "ProductsList"
    var recyclerViewProductos: RecyclerView? = null
    var adapter: ProductosAdaptador? = null
    var usuario: Usuario? = null
    var productosProvider: ProductoProvider? = null
    var productsList: ArrayList<Producto> = ArrayList()
    var idCategoria: String? = null
    var sharedPref: SharedPref? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cliente_products_list)

        sharedPref = SharedPref(this)

        idCategoria = intent.getStringExtra("idCategoria")

        getUsuarioFromSession()
        productosProvider = ProductoProvider(usuario?.sesionToken!!)

        recyclerViewProductos = findViewById(R.id.recyclerview_productos)
        recyclerViewProductos?.layoutManager = GridLayoutManager(this,2) //numero de columnas en pantalla

        getProducto()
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

    private fun getProducto(){
        productosProvider?.findByCategory(idCategoria!!)?.enqueue(object : Callback<ArrayList<Producto>>{
            override fun onResponse(
                call: Call<ArrayList<Producto>>,
                response: Response<ArrayList<Producto>>
            ) {

                if (response.body() != null){
                    productsList = response.body()!!
                    adapter = ProductosAdaptador(this@ClienteProductsListActivity, productsList)
                    recyclerViewProductos?.adapter = adapter
                }
            }

            override fun onFailure(call: Call<ArrayList<Producto>>, t: Throwable) {
                Toast.makeText(this@ClienteProductsListActivity, t.message, Toast.LENGTH_LONG).show()
                Log.d(TAG, "Error: ${t.message}")
            }

        })
    }
}