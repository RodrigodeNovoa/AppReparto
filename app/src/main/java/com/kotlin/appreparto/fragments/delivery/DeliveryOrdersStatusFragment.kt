package com.kotlin.appreparto.fragments.delivery

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.kotlin.appreparto.R
import com.kotlin.appreparto.adapters.PedidosClienteAdaptador
import com.kotlin.appreparto.adapters.PedidosRepartidorAdaptador
import com.kotlin.appreparto.adapters.PedidosRestauranteAdaptador
import com.kotlin.appreparto.models.Pedido
import com.kotlin.appreparto.models.Usuario
import com.kotlin.appreparto.provides.PedidosProvider
import com.kotlin.appreparto.utils.SharedPref
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DeliveryOrdersStatusFragment : Fragment() {

    val TAG = "DeliveryOrdersStatusF"

    var myView: View? = null
    var pedidosProvider: PedidosProvider? = null
    var usuario: Usuario? = null
    var sharedPref: SharedPref? = null
    var recyclerViewPedidos: RecyclerView? = null
    var adaptador: PedidosRepartidorAdaptador? = null
    var estatus = ""


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        myView = inflater.inflate(R.layout.fragment_delivery_orders_status, container, false)

        sharedPref = SharedPref(requireActivity())

        estatus = arguments?.getString("estatus")!!

        getUsuarioFromSession()
        pedidosProvider = PedidosProvider(usuario?.sesionToken!!)

        recyclerViewPedidos = myView?.findViewById(R.id.recyclerview_pedidos)
        recyclerViewPedidos?.layoutManager = LinearLayoutManager(requireContext())

        getPedidos()


        return myView
    }


    /**
     * Obtengo los pedidos
     */
    private fun getPedidos() {
        pedidosProvider?.getOrdersByDeliveryAndStatus(usuario?.id!!, estatus)?.enqueue(object: Callback<ArrayList<Pedido>> {
            override fun onResponse(call: Call<ArrayList<Pedido>>, response: Response<ArrayList<Pedido>>) {

                if (response.body() != null){

                    val pedidos = response.body()

                    adaptador = PedidosRepartidorAdaptador(requireActivity(), pedidos!!)
                    recyclerViewPedidos?.adapter = adaptador
                }
            }

            override fun onFailure(call: Call<ArrayList<Pedido>>, t: Throwable) {
                Toast.makeText(requireActivity(), "Error: ${t.message}", Toast.LENGTH_LONG).show()
            }

        })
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