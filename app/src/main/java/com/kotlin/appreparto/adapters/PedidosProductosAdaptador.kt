package com.kotlin.appreparto.adapters

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


import com.bumptech.glide.Glide
import com.kotlin.appreparto.R
import com.kotlin.appreparto.models.Producto
import com.kotlin.appreparto.utils.SharedPref
import java.util.*

class PedidosProductosAdaptador(val context: Activity, val productos: ArrayList<Producto>): RecyclerView.Adapter<PedidosProductosAdaptador.PedidosProductosViewHolder>() {

    val sharedPref = SharedPref(context)


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PedidosProductosViewHolder {

        //instanciamos la vista con la cual trabajamos
        val view = LayoutInflater.from(parent.context).inflate(R.layout.cardview_pedidos_productos, parent, false)
        return PedidosProductosViewHolder(view)
    }

    override fun getItemCount(): Int {
        return productos.size
    }

    /**
     * Se establecen los datos para cada una de las vistas.
     */
    override fun onBindViewHolder(holder: PedidosProductosViewHolder, position: Int) {

        val producto  = productos[position] //cada rol

        holder.textViewNombrePe.text = producto.nombre


        if (producto.cantidad != null){
            holder.textViewCantidadPe.text = "${producto.cantidad!!}"
        }


        //validacion para las imagenes
        if(!producto?.image1.isNullOrBlank()){
            Glide.with(context).load(producto?.image1).into(holder.imageViewProductoPe!!)
        }

    }




    class PedidosProductosViewHolder(view: View): RecyclerView.ViewHolder(view){

        val imageViewProductoPe: ImageView
        val textViewNombrePe: TextView
        val textViewCantidadPe: TextView





        init {

            imageViewProductoPe = view.findViewById(R.id.imageview_producto_pe)
            textViewNombrePe = view.findViewById(R.id.textview_nombre_pe)
            textViewCantidadPe = view.findViewById(R.id.textview_cantidad_pe)

        }
    }
}