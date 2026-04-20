package com.kotlin.appreparto.activities.repartidor.pedidos.detalle

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.kotlin.appreparto.R
import com.kotlin.appreparto.activities.repartidor.home.RepartidorHomeActivity
import com.kotlin.appreparto.activities.repartidor.pedidos.mapa.RepartidorPedidosMapaActivity
import com.kotlin.appreparto.activities.restaurante.home.RestauranteHomeActivity
import com.kotlin.appreparto.adapters.PedidosClienteAdaptador
import com.kotlin.appreparto.adapters.PedidosProductosAdaptador
import com.kotlin.appreparto.models.Categoria
import com.kotlin.appreparto.models.Pedido
import com.kotlin.appreparto.models.RespuestaHttp
import com.kotlin.appreparto.models.Usuario
import com.kotlin.appreparto.provides.PedidosProvider
import com.kotlin.appreparto.provides.UsuarioProvider
import com.kotlin.appreparto.utils.SharedPref
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RepartidorPedidosDetalleActivity : AppCompatActivity() {
    val TAG = "RepartidorPedidosDet"
    val gson = Gson()

    var pedido: Pedido? = null
    var toolbar: Toolbar? = null
    var textViewCliente: TextView? = null
    var textViewDireccion: TextView? = null
    var textViewFecha: TextView? = null
    var textViewEstatus: TextView? = null
    var textViewTotal: TextView? = null

    var recyclerViewProductos: RecyclerView? = null
    var botonIniciarEntrega: Button? = null
    var botonVolverMapa: Button? = null
    var idRepartidor = ""

    var adaptador: PedidosProductosAdaptador? = null
    var usuario: Usuario? = null
    var usuarioProvider: UsuarioProvider? = null
    var pedidosProvider: PedidosProvider? = null
    var sharedPref: SharedPref? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_repartidor_pedidos_detalle)

        sharedPref = SharedPref(this)

        pedido = gson.fromJson(intent.getStringExtra("pedido"), Pedido::class.java)

        getUsuarioFromSession()

        usuarioProvider = UsuarioProvider(usuario?.sesionToken!!)
        pedidosProvider = PedidosProvider(usuario?.sesionToken!!)

        toolbar = findViewById(R.id.toolbar)
        toolbar?.setTitleTextColor(ContextCompat.getColor(this, R.color.black))
        toolbar?.title = "Pedido #${pedido?.id}"
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        textViewCliente = findViewById(R.id.textview_nomCliente_det)
        textViewDireccion = findViewById(R.id.textview_direccion_det)
        textViewFecha = findViewById(R.id.textview_fecha_det)
        textViewEstatus = findViewById(R.id.textview_estado_det)
        textViewTotal = findViewById(R.id.textview_total_det)

        botonIniciarEntrega = findViewById(R.id.btn_asig_repar_det)
        botonVolverMapa = findViewById(R.id.btn_volver_mapa)

        recyclerViewProductos = findViewById(R.id.recyclerview_productos_det)
        recyclerViewProductos?.layoutManager = LinearLayoutManager(this)

        adaptador = PedidosProductosAdaptador(this, pedido?.productos!!)
        recyclerViewProductos?.adapter = adaptador

        textViewCliente?.text = "${pedido?.cliente?.nombre} ${pedido?.cliente?.apellidos}"
        textViewDireccion?.text = pedido?.direccion?.direccion
        textViewFecha?.text = "${pedido?.timestamp}"
        textViewEstatus?.text = pedido?.estatus

        getTotal()


        Log.d(TAG, "Pedido: ${pedido.toString()}")

        if (pedido?.estatus == "DESPACHADO"){
            botonIniciarEntrega?.visibility = View.VISIBLE
        }

        if (pedido?.estatus == "EN CAMINO"){
            botonVolverMapa?.visibility = View.VISIBLE
        }

        botonIniciarEntrega?.setOnClickListener { iniciarEntrega() }

        botonVolverMapa?.setOnClickListener { goToMapa() }

    }

    /**
     * Metodo para asignar repartidor, seleccionado en el spinner.
     * utilizo el modelo de pedidos, pues ya tiene el pedido al completo y solo
     * se anhade el repartidor.
     */
    private fun iniciarEntrega(){

        pedidosProvider?.updateToOnRoad(pedido!!)?.enqueue(object: Callback<RespuestaHttp> {

            override fun onResponse(call: Call<RespuestaHttp>, response: Response<RespuestaHttp>) {

                if (response.body() != null){
                    if (response.body()?.esExitoso == true){
                        Toast.makeText(this@RepartidorPedidosDetalleActivity, "Entrega iniciada", Toast.LENGTH_SHORT).show()
                        goToMapa()
                    }
                    else {
                        Toast.makeText(this@RepartidorPedidosDetalleActivity, "No se pudo asignar el repartidor", Toast.LENGTH_SHORT).show()
                    }
                }
                else {
                    Toast.makeText(this@RepartidorPedidosDetalleActivity, "No ha habido respuesta del servidor", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<RespuestaHttp>, t: Throwable) {

                Toast.makeText(this@RepartidorPedidosDetalleActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()
            }

        })
    }
    /**
     * Intent -> para enviar al usuario a la pantalla anterior,
     * despues de realizar una accion de seleccion.
     * La pantalla anterior a RepartidorPedidosDetalleActivity es:
     * *  RepartidorHomeActivity
     */
    private fun goToMapa() {
        val i = Intent(this, RepartidorPedidosMapaActivity::class.java)
        i.putExtra("pedido", pedido?.toJson())
        startActivity(i)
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
     * Obtiene los datos de inicio de sesion
     */
    private fun getUsuarioFromSession(){

        val gson = Gson()

        //Si el usuario existe en sesion:
        if(!sharedPref?.getInfo("usuario").isNullOrBlank()){

            usuario = gson.fromJson(sharedPref?.getInfo("usuario"), Usuario::class.java)
        }
    }

}