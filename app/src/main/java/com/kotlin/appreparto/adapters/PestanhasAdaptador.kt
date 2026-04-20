package com.kotlin.appreparto.adapters

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.kotlin.appreparto.fragments.client.ClientOrderStatusFragment

class PestanhasAdaptador(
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
                val clienteEstatusFragment = ClientOrderStatusFragment()
                clienteEstatusFragment.arguments = bundle
                return clienteEstatusFragment
            }
            1 -> {
                val bundle = Bundle()
                bundle.putString("estatus", "DESPACHADO")
                val clienteEstatusFragment = ClientOrderStatusFragment()
                clienteEstatusFragment.arguments = bundle
                return clienteEstatusFragment
            }
            2 -> {
                val bundle = Bundle()
                bundle.putString("estatus", "EN CAMINO")
                val clienteEstatusFragment = ClientOrderStatusFragment()
                clienteEstatusFragment.arguments = bundle
                return clienteEstatusFragment
            }
            3 -> {
                val bundle = Bundle()
                bundle.putString("estatus", "ENTREGADO")
                val clienteEstatusFragment = ClientOrderStatusFragment()
                clienteEstatusFragment.arguments = bundle
                return clienteEstatusFragment
            }
            else -> return ClientOrderStatusFragment()
        }
    }
}