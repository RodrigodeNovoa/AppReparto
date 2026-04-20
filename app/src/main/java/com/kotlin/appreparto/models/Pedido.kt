package com.kotlin.appreparto.models

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName

class Pedido(
    @SerializedName("id") val id: String? = null,
    @SerializedName("id_cliente") val id_cliente: String,
    @SerializedName("id_repartidor") var id_repartidor: String? = null,
    @SerializedName("id_direccion") val id_direccion: String,
    @SerializedName("estatus") val estatus: String? = null,
    @SerializedName("timestamp") val timestamp: String? = null,
    @SerializedName("productos") val productos: ArrayList<Producto>,
    @SerializedName("cliente") val cliente: Usuario? = null,
    @SerializedName("repartidor") val repartidor: Usuario? = null,
    @SerializedName("direccion") val direccion: Direccion? = null,
    @SerializedName("latitud") var latitud: Double? = null,
    @SerializedName("longitud") var longitud: Double? = null
) {

    fun toJson(): String{
        return Gson().toJson(this)
    }

    override fun toString(): String {
        return "Pedido(id=$id, id_cliente='$id_cliente', id_repartidor=$id_repartidor, id_direccion='$id_direccion', estatus=$estatus, timestamp=$timestamp, productos=$productos, cliente=$cliente, repartidor=$repartidor, direccion=$direccion, latitud=$latitud, longitud=$longitud)"
    }


}