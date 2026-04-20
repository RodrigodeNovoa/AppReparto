package com.kotlin.appreparto.adapters

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


import com.bumptech.glide.Glide
import com.kotlin.appreparto.R
import com.kotlin.appreparto.activities.cliente.productos.detalle.ClienteProductsDetailActivity
import com.kotlin.appreparto.models.Producto
import com.kotlin.appreparto.utils.SharedPref
import java.util.*

class ProductosAdaptador(val context: Activity, val productos: ArrayList<Producto>): RecyclerView.Adapter<ProductosAdaptador.ProductosViewHolder>() {

    val sharedPref = SharedPref(context)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductosViewHolder {

        //instanciamos la vista con la cual trabajamos
        val view = LayoutInflater.from(parent.context).inflate(R.layout.cardview_producto, parent, false)
        return ProductosViewHolder(view)
    }

    override fun getItemCount(): Int {
        return productos.size
    }

    /**
     * Se establecen los datos para cada una de las vistas.
     */
    override fun onBindViewHolder(holder: ProductosViewHolder, position: Int) {

        val producto  = productos[position] //cada rol

        holder.textViewNombreProducto.text = producto.nombre
        holder.textViewPrecioProducto.text = "${producto.precio}€"
        //validacion para las imagenes
        if(!producto?.image1.isNullOrBlank()){
            Glide.with(context).load(producto?.image1).into(holder.imageViewProducto!!)
        }

        holder.itemView.setOnClickListener {  goToDetalle(producto)}
    }

    private fun goToDetalle(producto: Producto){
        val i = Intent(context, ClienteProductsDetailActivity::class.java)
        i.putExtra("producto", producto.toJson())
        context.startActivity(i)
    }



    class ProductosViewHolder(view: View): RecyclerView.ViewHolder(view){

        val textViewNombreProducto: TextView
        val textViewPrecioProducto: TextView
        val imageViewProducto: ImageView

        init {
            textViewNombreProducto = view.findViewById(R.id.textview_nombreProducto)
            textViewPrecioProducto = view.findViewById(R.id.textview_precioProducto)
            imageViewProducto = view.findViewById(R.id.imageview_producto)
        }
    }
}