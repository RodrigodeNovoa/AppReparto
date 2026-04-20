package com.kotlin.appreparto.fragments.client

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.kotlin.appreparto.R
import com.kotlin.appreparto.activities.MainActivity
import com.kotlin.appreparto.activities.SelectRolesActivity
import com.kotlin.appreparto.activities.cliente.update.ClienteUpdateActivity
import com.kotlin.appreparto.models.Usuario
import com.kotlin.appreparto.utils.SharedPref
import de.hdodenhof.circleimageview.CircleImageView


class ClientProfileFragment : Fragment() {

    var myView: View? = null
    var buttonSelectRol: Button? = null
    var buttonUpdateProfile: Button? = null
    var circleImageUserProfile: CircleImageView? = null
    var textViewNombre: TextView? = null
    var textViewEmail: TextView? = null
    var textViewTelefono: TextView? = null
    var desconectarImageView: ImageView? = null

    var sharedPref: SharedPref? = null
    var usuario: Usuario? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        myView = inflater.inflate(R.layout.fragment_client_profile, container, false)

        //Le pasamos el contexto a shared preference, no se le puede pasar this por que esto no es un activity es un fragment
        sharedPref = SharedPref(requireActivity())

        buttonSelectRol = myView?.findViewById(R.id.btn_seleccionar_rol)
        buttonUpdateProfile = myView?.findViewById(R.id.btn_actualizar_perfil)
        textViewNombre = myView?.findViewById(R.id.textview_nombre)
        textViewEmail = myView?.findViewById(R.id.textview_email)
        textViewTelefono = myView?.findViewById(R.id.textview_telefono)
        circleImageUserProfile = myView?.findViewById(R.id.circleimage_user_profile)
        desconectarImageView = myView?.findViewById(R.id.imageview_cerrar_sesion)

        buttonSelectRol?.setOnClickListener { goToSelectRol() }
        desconectarImageView?.setOnClickListener { logout() }
        buttonUpdateProfile?.setOnClickListener { goToUpdate() }

        getUsuarioFromSession()

        //Obtenemos nombre del usuario para mostrar en el layout
        textViewNombre?.text = "${usuario?.nombre} ${usuario?.apellidos}"
        textViewEmail?.text = usuario?.correo
        textViewTelefono?.text = usuario?.telef

        //validacion para mostrar la imagen
        if(!usuario?.imagen.isNullOrBlank()){
            Glide.with(requireContext()).load(usuario?.imagen).into(circleImageUserProfile!!)
        }


        return myView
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

    /**
     * Cambia a una pantalla de actualizacion de perfil, para todo tipo de ususarios
     */
    private fun goToUpdate(){
        val i = Intent(requireContext(), ClienteUpdateActivity::class.java)

        startActivity(i)
    }

    /**
     * Cambia a una pantalla de seleccion del Rol, para ususarios con mas de 1 Rol
     */
    private fun goToSelectRol(){
        val i = Intent(requireContext(), SelectRolesActivity::class.java)
        //eliminar el historial de pantallas
        i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(i)
    }

    /**
     * Metodo logout, cierra sesion del cliente.
     */
    private fun logout(){
        sharedPref?.remove("usuario")

        val i = Intent(requireContext(), MainActivity::class.java)
        startActivity(i)
    }
}