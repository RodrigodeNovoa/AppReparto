package com.kotlin.appreparto.activities.cliente.direccion.lista

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.kotlin.appreparto.R
import com.kotlin.appreparto.activities.cliente.direccion.create.ClienteDireccionCreateActivity
import com.kotlin.appreparto.activities.cliente.pagos.formulario.ClientePagosFormularioActivity
import com.kotlin.appreparto.adapters.CarritoCompraAdaptador
import com.kotlin.appreparto.adapters.DireccionAdaptador
import com.kotlin.appreparto.models.Direccion
import com.kotlin.appreparto.models.Pedido
import com.kotlin.appreparto.models.Producto
import com.kotlin.appreparto.models.RespuestaHttp
import com.kotlin.appreparto.models.Usuario
import com.kotlin.appreparto.provides.DireccionProvider
import com.kotlin.appreparto.provides.PedidosProvider
import com.kotlin.appreparto.utils.SharedPref
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ClienteDireccionListaActivity : AppCompatActivity() {


    var fabCreateDireccion: FloatingActionButton? = null
    var toolbar: Toolbar? = null

    var recyclerViewDireccion: RecyclerView? = null
    var adaptador: DireccionAdaptador? = null
    var direccionProvider: DireccionProvider? = null
    var pedidosProvider: PedidosProvider? = null
    var sharedPref: SharedPref? = null
    var usuario: Usuario? = null
    var listaDirecciones = ArrayList<Direccion>()
    var botonNextDir: Button? = null
    var productosSeleccionados = ArrayList<Producto>()
    val gson = Gson()




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cliente_direccion_lista)

        sharedPref = SharedPref(this)

        getProductosFromSharedPref()

        fabCreateDireccion = findViewById(R.id.fab_direccion_create)
        toolbar = findViewById(R.id.toolbar)
        recyclerViewDireccion = findViewById(R.id.recyclerview_direccion)
        botonNextDir = findViewById(R.id.btn_next_direccion)
        recyclerViewDireccion?.layoutManager = LinearLayoutManager(this)
        toolbar?.setTitleTextColor(ContextCompat.getColor(this, R.color.black))
        toolbar?.title = "Mis direcciones"
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        getUsuarioFromSession()
        direccionProvider = DireccionProvider(usuario?.sesionToken!!)
        pedidosProvider = PedidosProvider(usuario?.sesionToken!!)

        fabCreateDireccion?.setOnClickListener { goToDireccionCreate() }

        getDirecciones()

        botonNextDir?.setOnClickListener { getDireccionFromSession() }
    }

    /**
     * Crea el pedido
     */
    private fun createPedido(idDireccion: String) {
        val pedido = Pedido(
            productos = productosSeleccionados,
            id_cliente = usuario?.id!!,
            id_direccion = idDireccion
        )

        pedidosProvider?.create(pedido)?.enqueue(object : Callback<RespuestaHttp>{
            override fun onResponse(call: Call<RespuestaHttp>, response: Response<RespuestaHttp>) {

                if (response.body() != null){
                    Toast.makeText(this@ClienteDireccionListaActivity, "${response.body()?.mensaje}", Toast.LENGTH_LONG).show()
                }
                else{
                    Toast.makeText(this@ClienteDireccionListaActivity, "Ha ocurrido un error en la peticion", Toast.LENGTH_LONG).show()
                }

            }

            override fun onFailure(call: Call<RespuestaHttp>, t: Throwable) {
                Toast.makeText(this@ClienteDireccionListaActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()
            }

        })
    }

    /**
     * Nos lleva a la pasarela de pagos
     */
    private fun goToFormularioPagos(){
        val i = Intent(this, ClientePagosFormularioActivity::class.java)
        startActivity(i)
    }
    /**
     * Valido que el usuario ya haya escogido una direccion
     */
    private fun getDireccionFromSession(){

        if (!sharedPref?.getInfo("direccion").isNullOrBlank()){
            val direc = gson.fromJson(sharedPref?.getInfo("direccion"), Direccion::class.java)

            createPedido(direc.id!!)
           // goToFormularioPagos()
        }
        else{
            Toast.makeText(this, "Selecciona una direccion para continuar", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Resetea los valores del cardwiew para que al elegir sobre un objeto y luego otro diferente,
     * no aparezca un check en ambas opciones.
     * @param posicion indica que la direccion asociada a ese numero debe pasar a invisible su check
     */
    fun resetValor(posicion: Int){
        //obtengo una direccion
        val viewHolder = recyclerViewDireccion?.findViewHolderForAdapterPosition(posicion)
        val view = viewHolder?.itemView
        val imageViewCheck = view?.findViewById<ImageView>(R.id.imageview_check)
        imageViewCheck?.visibility = View.GONE
    }

    /**
     * Obtiene las direcciones
     */
    private fun getDirecciones() {
        direccionProvider?.getAddress(usuario?.id!!)?.enqueue(object: Callback<ArrayList<Direccion>> {
            override fun onResponse(call: Call<ArrayList<Direccion>>, response: Response<ArrayList<Direccion>>) {

                if (response.body() != null){
                    listaDirecciones = response.body()!!
                    adaptador = DireccionAdaptador(this@ClienteDireccionListaActivity, listaDirecciones)
                    recyclerViewDireccion?.adapter = adaptador

                }
            }

            override fun onFailure(call: Call<ArrayList<Direccion>>, t: Throwable) {
                Toast.makeText(this@ClienteDireccionListaActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()
            }

        })
    }

    /**
     * Nos lleva a la pantalla para introducir la direccion
     */
    private fun goToDireccionCreate(){
        val i = Intent(this, ClienteDireccionCreateActivity::class.java)
        startActivity(i)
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
     * Obtiene el carrito de compra del usuario, y muestra los productos de distintas categorias o no,
     * seleccionados por el usuario.
     */
    private fun getProductosFromSharedPref(){

        if (!sharedPref?.getInfo("orden").isNullOrBlank()){
            //constante que transforma objetos tipo json a un array list tipo producto
            val type = object: TypeToken<ArrayList<Producto>>(){}.type
            productosSeleccionados = gson.fromJson(sharedPref?.getInfo("orden"), type)
        }
    }


}