package com.kotlin.appreparto.activities.cliente.carrito_compra

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.kotlin.appreparto.R
import com.kotlin.appreparto.activities.cliente.direccion.create.ClienteDireccionCreateActivity
import com.kotlin.appreparto.activities.cliente.direccion.lista.ClienteDireccionListaActivity
import com.kotlin.appreparto.adapters.CarritoCompraAdaptador
import com.kotlin.appreparto.models.Producto
import com.kotlin.appreparto.utils.SharedPref


class ClienteCarritoCompraActivity : AppCompatActivity() {


    var recyclerViewCarritoCompra: RecyclerView? = null
    var textViewTotal: TextView? = null
    var buttonContinuar: Button? = null
    var toolbar: Toolbar? = null

    var adaptador: CarritoCompraAdaptador? = null
    var sharedPref: SharedPref? = null
    var gson = Gson()
    var productosSeleccionados = ArrayList<Producto>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cliente_carrito_compra)

        sharedPref = SharedPref(this)

        recyclerViewCarritoCompra = findViewById(R.id.recyclerview_carrito_compra)
        textViewTotal = findViewById(R.id.textview_total)
        buttonContinuar = findViewById(R.id.btn_continuar)
        toolbar = findViewById(R.id.toolbar)
        toolbar?.setTitleTextColor(ContextCompat.getColor(this, R.color.black))
        toolbar?.title = "Su Pedido"

        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)


        recyclerViewCarritoCompra?.layoutManager =LinearLayoutManager(this)

        getProductosFromSharedPref()

        buttonContinuar?.setOnClickListener { goToDireccionLista() }

    }

    /**
     * Nos lleva a la pantalla para introducir la direccion
     */
    private fun goToDireccionLista(){
        val i = Intent(this, ClienteDireccionListaActivity::class.java)
        startActivity(i)
    }

    /**
     * Metodo publico para poder obtener el total desde otras clases.
     */
    fun setTotal(total: Double){
        textViewTotal?.text = "${total}€"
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

            adaptador = CarritoCompraAdaptador(this, productosSeleccionados)
            recyclerViewCarritoCompra?.adapter = adaptador
        }
    }
}