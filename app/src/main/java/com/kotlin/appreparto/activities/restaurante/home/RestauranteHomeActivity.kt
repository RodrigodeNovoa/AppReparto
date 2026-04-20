package com.kotlin.appreparto.activities.restaurante.home

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.gson.Gson
import com.kotlin.appreparto.R
import com.kotlin.appreparto.activities.MainActivity
import com.kotlin.appreparto.fragments.client.ClientCategoriesFragment
import com.kotlin.appreparto.fragments.client.ClientOrdersFragment
import com.kotlin.appreparto.fragments.client.ClientProfileFragment
import com.kotlin.appreparto.fragments.restaurant.RestaurantCategoryFragment
import com.kotlin.appreparto.fragments.restaurant.RestaurantOrdersFragment
import com.kotlin.appreparto.fragments.restaurant.RestaurantProductFragment
import com.kotlin.appreparto.models.Usuario
import com.kotlin.appreparto.utils.SharedPref

class RestauranteHomeActivity : AppCompatActivity() {
    private val TAG = "RestauranteHomeActivity"
    //    var buttonLogout: Button? = null
    var sharedPref: SharedPref? = null

    var buttonNavegacion: BottomNavigationView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_restaurante_home)
        //sesion abierta?
        sharedPref = SharedPref(this)

        //logout
//        buttonLogout = findViewById(R.id.btn_logout)
//        buttonLogout?.setOnClickListener { logout() }

        //fragment por defecto
        abrirFragment(RestaurantOrdersFragment())

        buttonNavegacion = findViewById(R.id.bottom_navigation)
        buttonNavegacion?.setOnItemSelectedListener {

            //switch en kotlin
            when (it.itemId){

                R.id.item_home -> {
                    abrirFragment(RestaurantOrdersFragment())
                    true
                }
                R.id.item_pedidos -> {
                    abrirFragment(RestaurantCategoryFragment())
                    true
                }
                R.id.item_productos -> {
                    abrirFragment(RestaurantProductFragment())
                    true
                }
                R.id.item_perfil -> {
                    abrirFragment(ClientProfileFragment())
                    true
                }
                else -> false
            }
        }

        getUsuarioFromSession()
    }

    /**
     * Abre un 'Fragment' u otro dependiendo de la opcion elegida.
     * @param fragment: Boton de la barra de navegacion
     */
    private fun abrirFragment(fragment: Fragment){

        val transaccion = supportFragmentManager.beginTransaction()
        //container: id de la barra de navegacion del act_cliente_home
        transaccion.replace(R.id.container, fragment)
        transaccion.addToBackStack(null)
        transaccion.commit()
    }


    /**
     * Obtiene los datos de inicio de sesion
     */
    private fun getUsuarioFromSession(){
        val sharedPref = SharedPref(this)
        val gson = Gson()

        //Si el usuario existe en sesion:
        if(!sharedPref?.getInfo("usuario").isNullOrBlank()){
            val usuario = gson.fromJson(sharedPref?.getInfo("usuario"), Usuario::class.java)
            Log.d(TAG, "Usuario: ${usuario}")
        }
    }

    /**
     * Metodo logout, cierra sesion del cliente.
     */
    private fun logout(){
        sharedPref?.remove("usuario")

        val i = Intent(this, MainActivity::class.java)
        startActivity(i)
    }

}