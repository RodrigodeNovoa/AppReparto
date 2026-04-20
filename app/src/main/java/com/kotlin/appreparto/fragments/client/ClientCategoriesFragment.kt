package com.kotlin.appreparto.fragments.client

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.kotlin.appreparto.R
import com.kotlin.appreparto.activities.cliente.carrito_compra.ClienteCarritoCompraActivity
import com.kotlin.appreparto.adapters.CategoriasAdaptador
import com.kotlin.appreparto.models.Categoria
import com.kotlin.appreparto.models.Usuario
import com.kotlin.appreparto.provides.CategoriaProvider
import com.kotlin.appreparto.utils.SharedPref
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class ClientCategoriesFragment : Fragment() {

    val TAG = "CategoriesFragment"

    var myView: View? = null
    var recyclerViewCategories: RecyclerView? = null
    var categoriasProvedor: CategoriaProvider? = null
    var adaptador: CategoriasAdaptador? = null
    var usuario: Usuario? = null
    var sharedPref: SharedPref? = null
    var categorias = ArrayList<Categoria>()
    var toolbar: Toolbar? = null



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        myView = inflater.inflate(R.layout.fragment_client_categories, container, false)

        //habilita opciones del menu
        setHasOptionsMenu(true)

        toolbar = myView?.findViewById(R.id.toolbar)
        toolbar?.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        toolbar?.title = "Categorias"
        (activity as AppCompatActivity).setSupportActionBar(toolbar)

        recyclerViewCategories = myView?.findViewById(R.id.recyclerview_categorias)
        //Los elementos se mostraran de manera vertical
        recyclerViewCategories?.layoutManager = LinearLayoutManager(requireContext())

        sharedPref = SharedPref(requireActivity())

        getUsuarioFromSession()

        categoriasProvedor = CategoriaProvider(usuario?.sesionToken!!)

        getCategorias()


        return myView
    }
    /**
     * 2 metodos necesarios para trabajar con el menu
     */
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.menu_shopping_car, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        if (item.itemId == R.id.item_shopping_car){
            goToCarritoCompra()
        }

        return super.onOptionsItemSelected(item)
    }

    /**
     * Nos envia al carrito de compra, usando la informacion almacenada en sharedPref.
     */
    private fun goToCarritoCompra() {
        val i = Intent(requireContext(), ClienteCarritoCompraActivity::class.java)
        startActivity(i)
    }

    /**
     * Obtener todas la categorias creadas por el restaurante
     */
    private fun getCategorias(){
        categoriasProvedor?.getAll()?.enqueue(object: Callback<ArrayList<Categoria>>{

            override fun onResponse(call: Call<ArrayList<Categoria>>, response: Response<ArrayList<Categoria>>
            ) {
                if (response.body() != null){
                    categorias = response?.body()!!
                    adaptador = CategoriasAdaptador(requireActivity(), categorias)
                    recyclerViewCategories?.adapter = adaptador
                }
            }

            override fun onFailure(call: Call<ArrayList<Categoria>>, t: Throwable) {

                Log.d(TAG, "Error: ${t.message}")
                Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_LONG).show()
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