package com.kotlin.appreparto.adapters

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.kotlin.appreparto.fragments.client.ClientOrderStatusFragment
import com.kotlin.appreparto.fragments.restaurant.RestaurantOrdersStatusFragment

class RestaurantePestanhasAdaptador(
    fragmentManager: FragmentManager,
    lifeCycle: Lifecycle,
    var numPestanhas: Int
): FragmentStateAdapter(fragmentManager, lifeCycle)
{
    override fun getItemCount(): Int {
        return numPestanhas
    }

    override fun createFragment(posicion: Int): Fragment {

        //switch()
        when(posicion){
            0 -> {
                val bundle = Bundle()
                bundle.putString("estatus", "PAGADO")
                val restauranteEstatusFragment = RestaurantOrdersStatusFragment()
                restauranteEstatusFragment.arguments = bundle
                return restauranteEstatusFragment
            }
            1 -> {
                val bundle = Bundle()
                bundle.putString("estatus", "DESPACHADO")
                val restauranteEstatusFragment = RestaurantOrdersStatusFragment()
                restauranteEstatusFragment.arguments = bundle
                return restauranteEstatusFragment
            }
            2 -> {
                val bundle = Bundle()
                bundle.putString("estatus", "EN CAMINO")
                val restauranteEstatusFragment = RestaurantOrdersStatusFragment()
                restauranteEstatusFragment.arguments = bundle
                return restauranteEstatusFragment
            }
            3 -> {
                val bundle = Bundle()
                bundle.putString("estatus", "ENTREGADO")
                val restauranteEstatusFragment = RestaurantOrdersStatusFragment()
                restauranteEstatusFragment.arguments = bundle
                return restauranteEstatusFragment
            }
            else -> return RestaurantOrdersStatusFragment()
        }
    }
}