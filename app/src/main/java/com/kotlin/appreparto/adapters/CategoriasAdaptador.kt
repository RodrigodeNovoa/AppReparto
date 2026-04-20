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
import com.kotlin.appreparto.activities.cliente.productos.lista.ClienteProductsListActivity
import com.kotlin.appreparto.models.Categoria
import com.kotlin.appreparto.utils.SharedPref
import java.util.*

class CategoriasAdaptador(val context: Activity, val categorias: ArrayList<Categoria>): RecyclerView.Adapter<CategoriasAdaptador.CategoriasViewHolder>() {

    val sharedPref = SharedPref(context)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoriasViewHolder {

        //instanciamos la vista con la cual trabajamos
        val view = LayoutInflater.from(parent.context).inflate(R.layout.cardview_categories, parent, false)
        return CategoriasViewHolder(view)
    }

    override fun getItemCount(): Int {
        return categorias.size
    }

    /**
     * Se establecen los datos para cada una de las vistas.
     */
    override fun onBindViewHolder(holder: CategoriasViewHolder, position: Int) {

        val categoria  = categorias[position] //cada rol

        holder.textViewCategoria.text = categoria.nombre
        //validacion para las imagenes
        if(!categoria?.image.isNullOrBlank()){
            Glide.with(context).load(categoria?.image).into(holder.imageViewCategoria!!)
        }


        holder.itemView.setOnClickListener {  goToProductos(categoria)}
    }

    private fun goToProductos(categoria: Categoria){
        val i = Intent(context, ClienteProductsListActivity::class.java)
        i.putExtra("idCategoria", categoria.id)
        context.startActivity(i)

    }



    class CategoriasViewHolder(view: View): RecyclerView.ViewHolder(view){

        val textViewCategoria: TextView
        val imageViewCategoria: ImageView

        init {
            textViewCategoria = view.findViewById(R.id.textview_categoria)
            imageViewCategoria = view.findViewById(R.id.imageview_categoria)
        }
    }
}