package com.kotlin.appreparto.adapters

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


import com.google.gson.Gson
import com.kotlin.appreparto.R
import com.kotlin.appreparto.activities.cliente.direccion.lista.ClienteDireccionListaActivity
import com.kotlin.appreparto.models.Direccion
import com.kotlin.appreparto.utils.SharedPref
import java.util.*

class DireccionAdaptador(val context: Activity, val direcciones: ArrayList<Direccion>): RecyclerView.Adapter<DireccionAdaptador.DireccionViewHolder>() {

    val sharedPref = SharedPref(context)
    val gson = Gson()
    var prev = 0
    var posicionSesionDir = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DireccionViewHolder {

        //instanciamos la vista con la cual trabajamos
        val view = LayoutInflater.from(parent.context).inflate(R.layout.cardview_direcciones, parent, false)
        return DireccionViewHolder(view)
    }

    override fun getItemCount(): Int {
        return direcciones.size
    }

    /**
     * Se establecen los datos para cada una de las vistas.
     */
    override fun onBindViewHolder(holder: DireccionViewHolder, position: Int) {

        val direccion  = direcciones[position] //cada direccion

        //¿el usuario eleigio una direccion de la lista?
        if (!sharedPref.getInfo("direccion").isNullOrBlank()){
            val direc = gson.fromJson(sharedPref.getInfo("direccion"), Direccion::class.java)

            if (direc.id == direccion.id){
                posicionSesionDir = position
                holder.imageViewCheck.visibility = View.VISIBLE
            }
        }

        holder.textViewDireccion.text = direccion.direccion
        holder.textViewBarrio.text = direccion.barrio

        holder.itemView.setOnClickListener{
            (context as ClienteDireccionListaActivity).resetValor(prev)
            (context as ClienteDireccionListaActivity).resetValor(posicionSesionDir)
            prev = position
            holder.imageViewCheck.visibility = View.VISIBLE
            guardarDireccion(direccion.toJson())
        }
    }


    /***
     * La direccion que elija el user se almacena en sharedPref
     * @param data String que contiene la informacion sobre nuestra direccion escogida en formato Json.
     */
    private fun guardarDireccion(data: String){
        val dir = gson.fromJson(data, Direccion::class.java)
        sharedPref.saveInfo("direccion", dir)
    }

    class DireccionViewHolder(view: View): RecyclerView.ViewHolder(view){

        val textViewDireccion: TextView
        val textViewBarrio: TextView
        val imageViewCheck: ImageView

        init {
            textViewDireccion = view.findViewById(R.id.textview_direc)
            textViewBarrio = view.findViewById(R.id.textview_barrio)
            imageViewCheck = view.findViewById(R.id.imageview_check)
        }
    }
}