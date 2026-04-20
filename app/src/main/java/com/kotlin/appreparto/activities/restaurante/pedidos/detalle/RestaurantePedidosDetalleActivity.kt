package com.kotlin.appreparto.activities.restaurante.pedidos.detalle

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

class RestaurantePedidosDetalleActivity : AppCompatActivity() {

    val TAG = "RestaurantePedidosDet"
    val gson = Gson()

    var pedido: Pedido? = null
    var toolbar: Toolbar? = null
    var textViewCliente: TextView? = null
    var textViewDireccion: TextView? = null
    var textViewFecha: TextView? = null
    var textViewEstatus: TextView? = null
    var textViewTotal: TextView? = null
    var textViewSoloTexto: TextView? = null
    var textViewRepartidor: TextView? = null
    var textViewNombreRep: TextView? = null
    var recyclerViewProductos: RecyclerView? = null
    var botonAsignar: Button? = null
    var spiner: Spinner? = null
    var idRepartidor = ""

    var adaptador: PedidosProductosAdaptador? = null
    var usuario: Usuario? = null
    var usuarioProvider: UsuarioProvider? = null
    var pedidosProvider: PedidosProvider? = null
    var sharedPref: SharedPref? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_restaurante_pedidos_detalle)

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

        textViewCliente = findViewById(R.id.textview_nomCliente_detalle)
        textViewDireccion = findViewById(R.id.textview_direccion_detalle)
        textViewFecha = findViewById(R.id.textview_fecha_detalle)
        textViewEstatus = findViewById(R.id.textview_estado_detalle)
        textViewTotal = findViewById(R.id.textview_total_detalle)
        textViewSoloTexto = findViewById(R.id.textview_solo_texto)
        textViewRepartidor = findViewById(R.id.textview_repartidor_detalle)
        textViewNombreRep = findViewById(R.id.textview_texto_nombre_rep)
        spiner = findViewById(R.id.spinner_repartidores)
        botonAsignar = findViewById(R.id.btn_asig_repartidor)

        recyclerViewProductos = findViewById(R.id.recyclerview_productos_detalle)
        recyclerViewProductos?.layoutManager = LinearLayoutManager(this)

        adaptador = PedidosProductosAdaptador(this, pedido?.productos!!)
        recyclerViewProductos?.adapter = adaptador

        textViewCliente?.text = "${pedido?.cliente?.nombre} ${pedido?.cliente?.apellidos}"
        textViewDireccion?.text = pedido?.direccion?.direccion
        textViewFecha?.text = "${pedido?.timestamp}"
        textViewEstatus?.text = pedido?.estatus
        textViewRepartidor?.text = "${pedido?.repartidor?.nombre} ${pedido?.repartidor?.apellidos}"

        getTotal()
        getRepartidor()

        Log.d(TAG, "Pedido: ${pedido.toString()}")

        if (pedido?.estatus == "PAGADO"){
            botonAsignar?.visibility = View.VISIBLE
            spiner?.visibility = View.VISIBLE
            textViewSoloTexto?.visibility = View.VISIBLE
        }

        if (pedido?.estatus != "PAGADO"){
            textViewRepartidor?.visibility = View.VISIBLE
            textViewNombreRep?.visibility = View.VISIBLE
        }

        botonAsignar?.setOnClickListener { asignarRepartidor() }

    }

    /**
     * Metodo para asignar repartidor, seleccionado en el spinner.
     * utilizo el modelo de pedidos, pues ya tiene el pedido al completo y solo
     * se anhade el repartidor.
     */
    private fun asignarRepartidor(){

        pedido?.id_repartidor = idRepartidor

        pedidosProvider?.updateToDispatched(pedido!!)?.enqueue(object: Callback<RespuestaHttp> {

            override fun onResponse(call: Call<RespuestaHttp>, response: Response<RespuestaHttp>) {

                if (response.body() != null){
                    if (response.body()?.esExitoso == true){
                        Toast.makeText(this@RestaurantePedidosDetalleActivity, "Repartidor asignado correctamente", Toast.LENGTH_SHORT).show()
                        goToPantallaAnterior()
                    }
                    else {
                        Toast.makeText(this@RestaurantePedidosDetalleActivity, "No se pudo asignar el repartidor", Toast.LENGTH_SHORT).show()
                    }
                }
                else {
                    Toast.makeText(this@RestaurantePedidosDetalleActivity, "No ha habido respuesta del servidor", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<RespuestaHttp>, t: Throwable) {

                Toast.makeText(this@RestaurantePedidosDetalleActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()
            }

        })
    }
    /**
     * Intent -> para enviar al usuario a la pantalla anterior,
     * despues de realizar una accion de seleccion.
     * La pantalla anterior a RestaurantePedidosDetalleActivity es:
     * *  RestauranteHomeActivity
     */
    private fun goToPantallaAnterior() {
        val i = Intent(this, RestauranteHomeActivity::class.java)
        i.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(i)
    }

    /**
     * Metodo para obtener los repartidores
     * Llamada al provider de Usuario
     */
    private fun getRepartidor(){
        usuarioProvider?.getRepartidores()?.enqueue(object: Callback<ArrayList<Usuario>> {
            override fun onResponse(call: Call<ArrayList<Usuario>>, response: Response<ArrayList<Usuario>>) {

                if (response.body() != null){
                    val repartidores = response.body()

                    val arrayAdapter = ArrayAdapter<Usuario>(this@RestaurantePedidosDetalleActivity, android.R.layout.simple_dropdown_item_1line, repartidores!!)
                    spiner?.adapter = arrayAdapter
                    spiner?.onItemSelectedListener = object: AdapterView.OnItemSelectedListener{
                        override fun onItemSelected(adapterView: AdapterView<*>?, view: View?, position: Int, l: Long)
                        {
                            idRepartidor = repartidores[position].id!! //Seleccionando del spinner el idRepartidor
                            Log.d(TAG, "Id categoria: $idRepartidor")
                        }

                        override fun onNothingSelected(p0: AdapterView<*>?) {
                            TODO("Not yet implemented")
                        }

                    }
                }
            }

            override fun onFailure(call: Call<ArrayList<Usuario>>, t: Throwable) {

                Toast.makeText(this@RestaurantePedidosDetalleActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()
            }

        })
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