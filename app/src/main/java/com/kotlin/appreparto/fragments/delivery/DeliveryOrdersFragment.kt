package com.kotlin.appreparto.fragments.delivery

import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.kotlin.appreparto.R
import com.kotlin.appreparto.adapters.PestanhasAdaptador
import com.kotlin.appreparto.adapters.RepartidorPestanhasAdaptador
import com.kotlin.appreparto.adapters.RestaurantePestanhasAdaptador

class DeliveryOrdersFragment : Fragment() {

    val TAG = "DeliveryOrdersF"

    var myView: View? = null

    var viewpager: ViewPager2? = null
    var tabLayout: TabLayout? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        myView = inflater.inflate(R.layout.fragment_delivery_orders, container, false)

        viewpager = myView?.findViewById(R.id.viewpager)
        tabLayout = myView?.findViewById(R.id.tab_layout)

        tabLayout?.setSelectedTabIndicatorColor(Color.BLACK)
        tabLayout?.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.blancoCrema))
        tabLayout?.tabTextColors = ContextCompat.getColorStateList(requireContext(), R.color.rojoFerrari)
//        tabLayout?.tabMode = TabLayout.MODE_SCROLLABLE
//        tabLayout?.isInlineLabel = true

        var numPestanhas = 3
        val adapter = RepartidorPestanhasAdaptador(requireActivity().supportFragmentManager, lifecycle, numPestanhas)

        viewpager?.adapter = adapter
        viewpager?.isUserInputEnabled = true

        TabLayoutMediator(tabLayout!!, viewpager!!){ tab, posicion ->

            when(posicion){
                0 -> {
                    tab.text = "DESPACHADO"
                }
                1 -> {
                    tab.text = "EN CAMINO"
                }
                2 -> {
                    tab.text = "ENTREGADO"
                }
            }

        }.attach()



        return myView
    }

}