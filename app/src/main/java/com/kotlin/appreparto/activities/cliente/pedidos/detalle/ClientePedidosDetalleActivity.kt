package com.kotlin.appreparto.activities.cliente.pedidos.detalle

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.kotlin.appreparto.R
import com.kotlin.appreparto.activities.cliente.pedidos.mapa.ClientePedidosMapaActivity
import com.kotlin.appreparto.activities.repartidor.pedidos.mapa.RepartidorPedidosMapaActivity
import com.kotlin.appreparto.adapters.PedidosClienteAdaptador
import com.kotlin.appreparto.adapters.PedidosProductosAdaptador
import com.kotlin.appreparto.models.Pedido

class ClientePedidosDetalleActivity : AppCompatActivity() {

    val TAG = "PedidosDetalle"
    val gson = Gson()

    var pedido: Pedido? = null
    var toolbar: Toolbar? = null
    var textViewCliente: TextView? = null
    var textViewDireccion: TextView? = null
    var textViewFecha: TextView? = null
    var textViewEstatus: TextView? = null
    var textViewTotal: TextView? = null
    var botonIrMapa: Button? = null
    var recyclerViewProductos: RecyclerView? = null


    var adaptador: PedidosProductosAdaptador? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cliente_pedidos_detalle)

        pedido = gson.fromJson(intent.getStringExtra("pedido"), Pedido::class.java)

        toolbar = findViewById(R.id.toolbar)
        toolbar?.setTitleTextColor(ContextCompat.getColor(this, R.color.black))
        toolbar?.title = "Pedido #${pedido?.id}"
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        textViewCliente = findViewById(R.id.textview_nomCliente_detalle)
        textViewDireccion = findViewById(R.id.textview_direccion_detalle)
        textViewFecha = findViewById(R.id.textview_fecha_detalle)
        textViewEstatus = findViewById(R.id.textview_estado_detalle)
        textViewTotal = findViewById(R.id.textview_total_detalle)
        botonIrMapa = findViewById(R.id.btn_go_to_mapa_cli)

        recyclerViewProductos = findViewById(R.id.recyclerview_productos_detalle)
        recyclerViewProductos?.layoutManager = LinearLayoutManager(this)

        adaptador = PedidosProductosAdaptador(this, pedido?.productos!!)
        recyclerViewProductos?.adapter = adaptador

        textViewCliente?.text = "${pedido?.cliente?.nombre} ${pedido?.cliente?.apellidos}"
        textViewDireccion?.text = pedido?.direccion?.direccion
        textViewFecha?.text = "${pedido?.timestamp}"
        textViewEstatus?.text = pedido?.estatus

        Log.d(TAG, "Pedido: ${pedido.toString()}")
        getTotal()

        if (pedido?.estatus == "EN CAMINO"){
            botonIrMapa?.visibility = View.VISIBLE
        }

        botonIrMapa?.setOnClickListener { goToMapa() }

    }

    /**
     * Calcula el total
     */
    private fun getTotal() {
        var total = 0.0

        for (producto in pedido?.productos!!) {
            total += producto.precio * producto.cantidad!!
        }
        textViewTotal?.text = "${total}€"
    }

    /**
     * Intent -> para enviar al usuario a la pantalla anterior,
     * despues de realizar una accion de seleccion.
     * La pantalla anterior a RepartidorPedidosDetalleActivity es:
     * *  RepartidorHomeActivity
     */
    private fun goToMapa() {
        val i = Intent(this, ClientePedidosMapaActivity::class.java)
        i.putExtra("pedido", pedido?.toJson())
        startActivity(i)
    }
}