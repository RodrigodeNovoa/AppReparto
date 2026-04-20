package com.kotlin.appreparto.adapters

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.kotlin.appreparto.fragments.client.ClientOrderStatusFragment
import com.kotlin.appreparto.fragments.delivery.DeliveryOrdersStatusFragment
import com.kotlin.appreparto.fragments.restaurant.RestaurantOrdersStatusFragment

class RepartidorPestanhasAdaptador(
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
                bundle.putString("estatus", "DESPACHADO")
                val fragment = DeliveryOrdersStatusFragment()
                fragment.arguments = bundle
                return fragment
            }
            1 -> {
                val bundle = Bundle()
                bundle.putString("estatus", "EN CAMINO")
                val fragment = DeliveryOrdersStatusFragment()
                fragment.arguments = bundle
                return fragment
            }
            2 -> {
                val bundle = Bundle()
                bundle.putString("estatus", "ENTREGADO")
                val fragment = DeliveryOrdersStatusFragment()
                fragment.arguments = bundle
                return fragment
            }
            else -> return DeliveryOrdersStatusFragment()
        }
    }
}