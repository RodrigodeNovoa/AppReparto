package com.kotlin.appreparto.activities.cliente.direccion.map

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.kotlin.appreparto.R
import java.lang.Exception


class ClienteDireccionMapActivity : AppCompatActivity(), OnMapReadyCallback {

    val TAG = "DireccionMap"
    val PERMISION_ID = 33

    var googleMap: GoogleMap? = null
    var fusedLocationClient: FusedLocationProviderClient? = null

    var textViewDireccion: TextView? = null
    var botonAceptar: Button? = null

    var ciudad = ""
    var pais = ""
    var direccion = ""
    var latitudLongitud: LatLng? = null



    private val locationCallback = object : LocationCallback() {

        override fun onLocationResult(locationResult: LocationResult) {

            var lastLocation = locationResult.lastLocation
            Log.d("Localizacion ", "Callback: $lastLocation")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cliente_direccion_map)

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as? SupportMapFragment
        mapFragment?.getMapAsync(this)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        textViewDireccion = findViewById(R.id.textview_direcion)
        botonAceptar = findViewById(R.id.btn_aceptar)

        getLastLocation()

        botonAceptar?.setOnClickListener { goToDireccionCreate() }

    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        camaraEnMovimiento()
    }

    /**
     * Conjunto de metodos de configuracion del Mapa y sus propiedades principales.
     * 1. getLastLocation, hace las comprobaciones con el resto de metodos creados, y
     * responde en consecuencia, si la ubicacion no esta activada, nos enviara a la pantalla para
     * activarla.
     */
    private fun getLastLocation() {
        if (checkPermission()){
            if (isLocationEnabled()){
                fusedLocationClient?.lastLocation?.addOnCompleteListener { task ->

                    //obtiene la locaalizacion
                    var location = task.result
                    //validamos si la localizacion viene como nulo
                    if (location == null){
                        requestNewLocationData()
                    }
                    else{
                        googleMap?.moveCamera(CameraUpdateFactory.newCameraPosition(
                            CameraPosition.builder().target(
                                LatLng(location.latitude, location.longitude)
                            ).zoom(15f).build()
                        ))
                    }
                }
            }
            else{
                Toast.makeText(this, "Habilite la localizacion", Toast.LENGTH_LONG).show()
                val i = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                startActivity(i)
            }
        }
        else {
            requestPermissions()
        }
    }

    /**
     * 2. Funcionalidad para el tiempo de actualizacion del mapa
     */
    private fun requestNewLocationData() {
        val locationRequest = LocationRequest.create().apply {

            //intervalo de tiempo que tarda en actualizarse nuestra posicion,
            //cambiar si hay exceso en el consumo de bateria.
            interval = 100
            fastestInterval = 50
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        }

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        fusedLocationClient?.requestLocationUpdates(locationRequest, locationCallback, Looper.myLooper())
    }

    /**
     * 3. Metodo para conocer si la localizacion esta habilitada
     * @return True , False
     */
    private fun isLocationEnabled(): Boolean{
        var locationManager: LocationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    /**
     * 4. Metodo para validar que los permisos existan y sean aceptados
     * @return True , False
     */
    private fun checkPermission(): Boolean{
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        ){
            return true
        }
        return false
    }

    /**
     * 5. Configuracion del manifest
     */
    private fun requestPermissions(){
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION),
            PERMISION_ID)
    }
    /**
     * 6. Metodo ovverride
     */
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == PERMISION_ID){
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                getLastLocation()
            }
        }
    }

    /**
     * Permite que al desplazar el mapa, el punto de referencia establecido en el centro de la
     * pantalla, indique la latitud y la longitud a la app, y poder escrir automaticamente
     * el numero, la calle, la ciudad y el pais.
     */
    private fun camaraEnMovimiento(){

        googleMap?.setOnCameraIdleListener {
            try {
                val geocoder = Geocoder(this)
                latitudLongitud = googleMap?.cameraPosition?.target
                val listaDirecciones = geocoder.getFromLocation(latitudLongitud?.latitude!!, latitudLongitud?.longitude!!, 1)
                ciudad = listaDirecciones[0].locality
                pais = listaDirecciones[0].countryName
                direccion = listaDirecciones[0].getAddressLine(0)

                textViewDireccion?.text = "$direccion"

            } catch (e: Exception){
                Log.d(TAG, "Error: ${e.message}")
            }
        }
    }

    /**
     * Nos envia de retorno a la pantalla padre (ClienteDireccionCreateActivity)
     * al aceptar la ubicacion
     */
    private fun goToDireccionCreate(){
        val i = Intent()
        i.putExtra("ciudad", ciudad)
        i.putExtra("pais", pais)
        i.putExtra("direccion", direccion)
        i.putExtra("lat", latitudLongitud?.latitude)
        i.putExtra("lng", latitudLongitud?.longitude)
        setResult(RESULT_OK, i)
        finish() //volver hacia atras
    }

}