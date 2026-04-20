package com.kotlin.appreparto.adapters

import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


import com.bumptech.glide.Glide
import com.kotlin.appreparto.R
import com.kotlin.appreparto.activities.cliente.home.ClienteHomeActivity
import com.kotlin.appreparto.activities.repartidor.home.RepartidorHomeActivity
import com.kotlin.appreparto.activities.restaurante.home.RestauranteHomeActivity
import com.kotlin.appreparto.models.Rol
import com.kotlin.appreparto.utils.SharedPref
import java.util.*

class RolesAdaptador( val context: Activity, val roles: ArrayList<Rol>): RecyclerView.Adapter<RolesAdaptador.RolesViewHolder>() {

    val sharedPref = SharedPref(context)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RolesViewHolder {

        //instanciamos la vista con la cual trabajamos
        val view = LayoutInflater.from(parent.context).inflate(R.layout.cardview_roles, parent, false)
        return RolesViewHolder(view)
    }

    override fun getItemCount(): Int {
        return roles.size
    }

    /**
     * Se establecen los datos para cada una de las vistas.
     */
    override fun onBindViewHolder(holder: RolesViewHolder, position: Int) {

        val rol  = roles[position] //cada rol

        holder.textViewRol.text = rol.nombre
        //validacion para las imagenes
        if(!rol?.imagen.isNullOrBlank()){
            Glide.with(context).load(rol?.imagen).into(holder.imageViewRol!!)
        }


        holder.itemView.setOnClickListener {  goToRol(rol)}
    }

    /**
     * var Rol
     * return Rol
     */
    private fun goToRol(rol: Rol){
        if (rol.nombre == "RESTAURANTE"){

            sharedPref.saveInfo("rol", "RESTAURANTE")

            val i = Intent(context, RestauranteHomeActivity::class.java)
            context.startActivity(i)
        }
        else if (rol.nombre == "CLIENTE"){

            sharedPref.saveInfo("rol", "CLIENTE")
            val i = Intent(context, ClienteHomeActivity::class.java)
            context.startActivity(i)
        }
        else if (rol.nombre == "REPARTIDOR"){

            sharedPref.saveInfo("rol", "REPARTIDOR")
            val i = Intent(context, RepartidorHomeActivity::class.java)
            context.startActivity(i)
        }
    }

    class RolesViewHolder(view: View): RecyclerView.ViewHolder(view){

        val textViewRol: TextView
        val imageViewRol: ImageView

        init {
            textViewRol = view.findViewById(R.id.textview_rol)
            imageViewRol = view.findViewById(R.id.imageview_rol)
        }
    }
}