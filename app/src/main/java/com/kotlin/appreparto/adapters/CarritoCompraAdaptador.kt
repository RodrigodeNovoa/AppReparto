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
import com.kotlin.appreparto.activities.cliente.carrito_compra.ClienteCarritoCompraActivity
import com.kotlin.appreparto.activities.cliente.productos.detalle.ClienteProductsDetailActivity
import com.kotlin.appreparto.models.Producto
import com.kotlin.appreparto.utils.SharedPref
import java.util.*

class CarritoCompraAdaptador(val context: Activity, val productos: ArrayList<Producto>): RecyclerView.Adapter<CarritoCompraAdaptador.CarritoCompraViewHolder>() {

    val sharedPref = SharedPref(context)

    init {
        (context as ClienteCarritoCompraActivity).setTotal(getTotal())
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarritoCompraViewHolder {

        //instanciamos la vista con la cual trabajamos
        val view = LayoutInflater.from(parent.context).inflate(R.layout.cardview_carrito_compra, parent, false)
        return CarritoCompraViewHolder(view)
    }

    override fun getItemCount(): Int {
        return productos.size
    }

    /**
     * Se establecen los datos para cada una de las vistas.
     */
    override fun onBindViewHolder(holder: CarritoCompraViewHolder, position: Int) {

        val producto  = productos[position] //cada rol

        holder.textViewNombreCc.text = producto.nombre
        holder.textViewContadorCc.text = "${producto.cantidad}"

        if (producto.cantidad != null){
            holder.textViewPrecioCc.text = "${producto.precio * producto.cantidad!!}€"
        }


        //validacion para las imagenes
        if(!producto?.image1.isNullOrBlank()){
            Glide.with(context).load(producto?.image1).into(holder.imageViewProductoCc!!)
        }

        holder.imageViewAddCc.setOnClickListener { addItem(producto, holder) }
        holder.imageViewRemoveCc.setOnClickListener { removeItem(producto, holder) }
        holder.imageViewDeleteCc.setOnClickListener { deleteItem(position) }

       // holder.itemView.setOnClickListener {  goToDetalle(producto)}
    }

    /**
     * Obtener el total de todos los precios,
     * de todos los productos seleccionados, y sumarlo.
     */
    private fun getTotal(): Double {
        var total = 0.0
        for (prod in productos){
            if (prod.cantidad != null){
                total =  total + (prod.cantidad!! * prod.precio)
            }

        }
        return total
    }

    /**
     * Compara si un producto ya existe en sharedPref, y si existe, edita la cantidad.
     * Para no tener que crear 2 productos del mismo tipo.
     */
    private fun getIndexOf(idProducto: String): Int {
        var pos = 0

        for (prod in productos){
            if (prod.id == idProducto){
                return pos
            }
            pos++
        }
        return -1
    }

    /**
     * Elimina definitivamente un Item, no importando la cantidad
     */
    private fun deleteItem(position: Int){

        productos.removeAt(position)
        notifyItemRemoved(position)
        notifyItemRangeRemoved(position, productos.size)

        sharedPref.saveInfo("orden", productos)
        (context as ClienteCarritoCompraActivity).setTotal(getTotal())
    }

    /**
     * Multiplica el precio de los productos por la cantidad seleccionada,
     * a la vez que suma 1 a dicha cantidad, cada vez que pulsamos el boton +.
     */
    private fun addItem(producto: Producto, holder: CarritoCompraViewHolder){

        val index = getIndexOf(producto.id!!)
        producto.cantidad = producto.cantidad!! + 1
        productos[index].cantidad = producto.cantidad

        holder.textViewContadorCc.text = "${producto.cantidad}"
        holder.textViewPrecioCc.text = "${producto.cantidad!! * producto.precio}€"

        sharedPref.saveInfo("orden", productos)
        (context as ClienteCarritoCompraActivity).setTotal(getTotal())
    }

    /**
     * Multiplica el precio de los productos por la cantidad seleccionada,
     * a la vez que resta 1 a dicha cantidad, cada vez que pulsamos el boton -.
     */
    private fun removeItem(producto: Producto, holder: CarritoCompraViewHolder){
        //validamos que haya al menos 1 item.
        if (producto.cantidad!! > 1){
            val index = getIndexOf(producto.id!!)
            producto.cantidad = producto.cantidad!! - 1
            productos[index].cantidad = producto.cantidad

            holder.textViewContadorCc.text = "${producto.cantidad}"
            holder.textViewPrecioCc.text = "${producto.cantidad!! * producto.precio}€"

            sharedPref.saveInfo("orden", productos)
            (context as ClienteCarritoCompraActivity).setTotal(getTotal())

        }


    }

    private fun goToDetalle(producto: Producto){
        val i = Intent(context, ClienteProductsDetailActivity::class.java)
        i.putExtra("producto", producto.toJson())
        context.startActivity(i)
    }



    class CarritoCompraViewHolder(view: View): RecyclerView.ViewHolder(view){

        val textViewNombreCc: TextView
        val textViewPrecioCc: TextView
        val textViewContadorCc: TextView

        val imageViewProductoCc: ImageView
        val imageViewAddCc: ImageView
        val imageViewRemoveCc: ImageView
        val imageViewDeleteCc: ImageView

        init {
            textViewNombreCc = view.findViewById(R.id.textview_nombrecc)
            textViewPrecioCc = view.findViewById(R.id.textview_preciocc)
            textViewContadorCc = view.findViewById(R.id.textview_contadorcc)
            imageViewProductoCc = view.findViewById(R.id.imageview_productocc)
            imageViewAddCc = view.findViewById(R.id.imageview_addcc)
            imageViewRemoveCc = view.findViewById(R.id.imageview_removecc)
            imageViewDeleteCc = view.findViewById(R.id.imageview_deletecc)
        }
    }
}