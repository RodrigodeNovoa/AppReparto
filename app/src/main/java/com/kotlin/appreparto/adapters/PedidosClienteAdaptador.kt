package com.kotlin.appreparto.adapters

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


import com.google.gson.Gson
import com.kotlin.appreparto.R
import com.kotlin.appreparto.activities.cliente.pedidos.detalle.ClientePedidosDetalleActivity
import com.kotlin.appreparto.models.Pedido
import com.kotlin.appreparto.utils.SharedPref
import java.util.*

class PedidosClienteAdaptador(val context: Activity, val pedidos: ArrayList<Pedido>): RecyclerView.Adapter<PedidosClienteAdaptador.PedidosViewHolder>() {

    val sharedPref = SharedPref(context)
    val gson = Gson()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PedidosViewHolder {

        //instanciamos la vista con la cual trabajamos
        val view = LayoutInflater.from(parent.context).inflate(R.layout.cardview_pedidos, parent, false)
        return PedidosViewHolder(view)
    }

    override fun getItemCount(): Int {
        return pedidos.size
    }

    /**
     * Se establecen los datos para cada una de las vistas.
     */
    override fun onBindViewHolder(holder: PedidosViewHolder, position: Int) {

        val pedido  = pedidos[position] //cada direccion



        holder.textViewPedidoId.text = "Pedido #${pedido.id}"
        holder.textViewFecha.text = "${pedido.timestamp}"
        holder.textViewDireccion.text = "${pedido.direccion?.direccion}"

        holder.itemView.setOnClickListener { goToPedidoDetalle(pedido) }
    }

    /**
     * Nos envia al detalle de cada pedido, al presionar el ticket.
     */
    private fun goToPedidoDetalle(pedido: Pedido) {
        val i = Intent(context, ClientePedidosDetalleActivity::class.java)
        i.putExtra("pedido", pedido.toJson())
        context.startActivity(i)
    }


    class PedidosViewHolder(view: View): RecyclerView.ViewHolder(view){

        val textViewPedidoId: TextView
        val textViewFecha: TextView
        val textViewDireccion: TextView


        init {
            textViewPedidoId = view.findViewById(R.id.textview_pedido_id)
            textViewFecha = view.findViewById(R.id.textview_fecha)
            textViewDireccion = view.findViewById(R.id.textview_direcion_pedido)
        }
    }
}