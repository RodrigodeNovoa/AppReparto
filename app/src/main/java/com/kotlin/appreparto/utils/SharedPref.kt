package com.kotlin.appreparto.utils

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.google.gson.Gson
import java.lang.Exception

/**
 * Clase utilizada para almacenar la sesion del Usuario.
 */
class SharedPref(activity: Activity) {

    private var prefs: SharedPreferences? = null

    init {
        prefs = activity.getSharedPreferences("com.kotlin.appreparto", Context.MODE_PRIVATE)
    }

    /**
     * Guarda la informacion de sesion.
     * *Json-> Objeto que tiene por atributo dos parametos tipo clave valor.
     * {
     *      "KEY": "VALUE"
     * }
     */
    fun saveInfo(key:String, objeto: Any){
        try {
            val gson = Gson()
            val json = gson.toJson(objeto)
            with(prefs?.edit()){
                this?.putString(key, json)
                this?.commit()
            }

        }catch (e: Exception){
            Log.d("ERROR", "Error: ${e.message}")
        }
    }
    /**
     * Obten la informacion de inicio de sesion.
     */
    fun getInfo(key: String): String? {
        val infoDatos = prefs?.getString(key, "")
        return infoDatos
    }

    /**
     * Elimina sesion abierta de Usuario
     */
    fun remove(key: String){
        prefs?.edit()?.remove(key)?.apply()
    }
}