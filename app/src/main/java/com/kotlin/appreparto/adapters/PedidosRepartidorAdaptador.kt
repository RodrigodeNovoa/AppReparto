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
import com.kotlin.appreparto.activities.repartidor.pedidos.detalle.RepartidorPedidosDetalleActivity
import com.kotlin.appreparto.activities.restaurante.pedidos.detalle.RestaurantePedidosDetalleActivity
import com.kotlin.appreparto.models.Pedido
import com.kotlin.appreparto.utils.SharedPref
import java.util.*

class PedidosRepartidorAdaptador(val context: Activity, val pedidos: ArrayList<Pedido>): RecyclerView.Adapter<PedidosRepartidorAdaptador.PedidosViewHolder>() {

    val sharedPref = SharedPref(context)
    val gson = Gson()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PedidosViewHolder {

        //instanciamos la vista con la cual trabajamos
        val view = LayoutInflater.from(parent.context).inflate(R.layout.cardview_pedidos_restaurante, parent, false)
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
        holder.textViewNombreCliente.text = "${pedido.cliente?.nombre} ${pedido.cliente?.apellidos}"

        holder.itemView.setOnClickListener { goToPedidoDetalle(pedido) }
    }

    /**
     * Nos envia al detalle de cada pedido, al presionar el ticket.
     */
    private fun goToPedidoDetalle(pedido: Pedido) {
        val i = Intent(context, RepartidorPedidosDetalleActivity::class.java)
        i.putExtra("pedido", pedido.toJson())
        context.startActivity(i)
    }


    class PedidosViewHolder(view: View): RecyclerView.ViewHolder(view){

        val textViewPedidoId: TextView
        val textViewFecha: TextView
        val textViewDireccion: TextView
        val textViewNombreCliente: TextView


        init {
            textViewPedidoId = view.findViewById(R.id.textview_pedido_id_re)
            textViewFecha = view.findViewById(R.id.textview_fecha_re)
            textViewDireccion = view.findViewById(R.id.textview_direcion_pedido_re)
            textViewNombreCliente = view.findViewById(R.id.textview_cliente_nombre_re)
        }
    }
}