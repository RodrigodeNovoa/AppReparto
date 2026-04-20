package com.kotlin.appreparto.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.kotlin.appreparto.R
import com.kotlin.appreparto.adapters.RolesAdaptador
import com.kotlin.appreparto.models.Usuario
import com.kotlin.appreparto.utils.SharedPref

class SelectRolesActivity : AppCompatActivity() {

    var recyclerViewRoles: RecyclerView? = null
    var usuario: Usuario? = null
    var adaptador: RolesAdaptador? = null

    /**
     * Se "Crea o activa" la pantalla de roles en android
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_roles)

        recyclerViewRoles = findViewById(R.id.recyclerview_roles)
        recyclerViewRoles?.layoutManager = LinearLayoutManager(this)

        getUsuarioFromSession()

        //Como el parametro 'roles' puede venir nulo debemos especificar con la doble exclamacion
        adaptador = RolesAdaptador(this, usuario?.roles!!)
        recyclerViewRoles?.adapter = adaptador
    }

    /**
     * Obtiene los datos de inicio de sesion
     */
    private fun getUsuarioFromSession(){
        val sharedPref = SharedPref(this)
        val gson = Gson()

        //Si el usuario existe en sesion:
        if(!sharedPref.getInfo("usuario").isNullOrBlank()){
          usuario = gson.fromJson(sharedPref.getInfo("usuario"), Usuario::class.java)

        }
    }
}