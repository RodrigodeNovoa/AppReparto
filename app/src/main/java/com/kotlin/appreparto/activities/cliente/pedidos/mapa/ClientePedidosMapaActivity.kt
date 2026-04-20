package com.kotlin.appreparto.activities.cliente.pedidos.mapa

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import com.bumptech.glide.Glide
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.gson.Gson
import com.kotlin.appreparto.R
import com.kotlin.appreparto.activities.repartidor.home.RepartidorHomeActivity
import com.kotlin.appreparto.models.Pedido
import com.kotlin.appreparto.models.RespuestaHttp
import com.kotlin.appreparto.models.Usuario
import com.kotlin.appreparto.provides.PedidosProvider
import com.kotlin.appreparto.utils.SharedPref
import com.maps.route.extensions.drawRouteOnMap
import de.hdodenhof.circleimageview.CircleImageView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.Exception


class ClientePedidosMapaActivity : AppCompatActivity(), OnMapReadyCallback {

    val TAG = "ReparPedidosMapa"
    val PERMISION_ID = 33

    var googleMap: GoogleMap? = null
    var fusedLocationClient: FusedLocationProviderClient? = null

    var ciudad = ""
    var pais = ""
    var direccion = ""
    var latitudLongitud: LatLng? = null

    var marcadorRepartidor: Marker? = null
    var marcadorDireccion: Marker? = null
    var miLocalizacionLatLong: LatLng? = null
    var repartidorLatLong: LatLng? = null

    var pedido: Pedido? = null
    var gson = Gson()

    var textViewBarrio: TextView? = null
    var textViewDireccion: TextView? = null
    var textViewRepartidor: TextView? = null
    var circleImageCliente: CircleImageView? = null
    var imageViewLlamar: ImageView? = null


    val REQUEST_PHONE_CALL = 30

    var pedidosProvider: PedidosProvider? = null
    var sharedPref: SharedPref? = null
    var usuario: Usuario? = null


    private val locationCallback = object : LocationCallback() {

        override fun onLocationResult(locationResult: LocationResult) {

            //obtiene la localizacion EN TIEMPO REAL.
            var lastLocation = locationResult.lastLocation
            miLocalizacionLatLong = LatLng(lastLocation.latitude, lastLocation.longitude)

            //LA CAMARA SIGUE AL REPARTIDOR (O UNO U OTRO)
//            googleMap?.moveCamera(CameraUpdateFactory.newCameraPosition(
//                CameraPosition.builder().target(
//                    LatLng(miLocalizacionLatLong?.latitude!!, miLocalizacionLatLong?.longitude!!)
//                ).zoom(15f).build()
//            ))



            eliminarMarcaRepartidor()
            addMarcaRepartidor()

            Log.d("Localizacion ", "Callback: $lastLocation")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cliente_pedidos_mapa)

        sharedPref = SharedPref(this)
        getUsuarioFromSession()
        pedidosProvider = PedidosProvider(usuario?.sesionToken!!)

        pedido = gson.fromJson(intent.getStringExtra("pedido"), Pedido::class.java)

        if (pedido?.latitud != null && pedido?.longitud != null){
            repartidorLatLong = LatLng(pedido?.latitud!!, pedido?.longitud!!)
        }


        latitudLongitud = LatLng(pedido?.direccion?.latitud!!, pedido?.direccion?.longitud!!)

        val mapFragment = supportFragmentManager.findFragmentById(R.id.mapa) as? SupportMapFragment
        mapFragment?.getMapAsync(this)

        //no para de actualizar hasta que se destruye
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        textViewBarrio = findViewById(R.id.textview_nom_cli_bar)
        textViewDireccion = findViewById(R.id.textview_nom_cli_dir)
        textViewRepartidor = findViewById(R.id.textview_nom_cli_repart)
        circleImageCliente = findViewById(R.id.circleimage_cara_cli)
        imageViewLlamar = findViewById(R.id.imageview_llamar_rep)


        getLastLocation()

        textViewBarrio?.text = pedido?.direccion?.barrio
        textViewDireccion?.text = pedido?.direccion?.direccion
        textViewRepartidor?.text = "${pedido?.repartidor?.nombre} ${pedido?.repartidor?.apellidos}"

        if (!pedido?.cliente?.imagen.isNullOrBlank()){
            Glide.with(this).load(pedido?.cliente?.imagen).into(circleImageCliente!!)
        }


        imageViewLlamar?.setOnClickListener {

            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED){
                ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.CALL_PHONE), REQUEST_PHONE_CALL)
            }
            else{
                llamar()
            }
        }


    }

    override fun onDestroy() {
        super.onDestroy()

        if (locationCallback != null && fusedLocationClient != null){
            fusedLocationClient?.removeLocationUpdates(locationCallback)
        }

    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        googleMap?.uiSettings?.isZoomControlsEnabled = true

    }

    /**
     * Nos envia al Home del repartidor
     */
    private fun goToHome() {
        val i = Intent(this, RepartidorHomeActivity::class.java)
        i.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(i)
    }

    /**
     * Realiza la llamada al pulsar la imagen del telefono
     */
    private fun llamar(){
        val i = Intent(Intent.ACTION_CALL)
        i.data = Uri.parse("tel:${pedido?.repartidor?.telef}")

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED){
            Toast.makeText(this, "Permiso denegado para realizar la llamada.", Toast.LENGTH_LONG).show()
            return
        }

        startActivity(i)
    }

    /**
     * Pinta la ruta en el mapa "DrawRoute"
     */
    private fun pintarRuta(){
        if (repartidorLatLong != null){

            val direccionLocalizacion = LatLng(pedido?.direccion?.latitud!!, pedido?.direccion?.longitud!!)

            googleMap?.drawRouteOnMap(
                getString(R.string.google_map_api_key),
                source = repartidorLatLong!!,
                destination = direccionLocalizacion,
                context = this,
                color = Color.BLUE,
                polygonWidth = 10,
                boundMarkers = false,
                markers = false
            )
        }


    }


    /**
     * Elimino marcador del repartidor para que no aparezcan multiples
     * imagenes del repartidor en pantalla.
     */
    private fun eliminarMarcaRepartidor(){
        marcadorRepartidor?.remove()
    }

    /**
     * Anhade un marcador al repartidor, con su lat y long actuales
     */
    private fun  addMarcaRepartidor(){

        if (repartidorLatLong != null){
            marcadorRepartidor = googleMap?.addMarker(
                MarkerOptions()
                    .position(repartidorLatLong)
                    .title("Posicion del repartidor")
                    .icon(BitmapDescriptorFactory.fromResource(R.drawable.repartidor1))
            )
        }

    }

    /**
     * Anhade el destino del pedido para el repartidor.
     */
    private fun  addMarcaDireccion(){

        val direccionLocalizacion =LatLng(pedido?.direccion?.latitud!!, pedido?.direccion?.longitud!!)

        marcadorDireccion = googleMap?.addMarker(
            MarkerOptions()
                .position(direccionLocalizacion)
                .title("Entregar aqui")
                .icon(BitmapDescriptorFactory.fromResource(R.drawable.casa))
        )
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

                    //obtiene la localizacion UNA SOLA VEZ.
                    var location = task.result

                    if (location != null){

                        //guardo la localizacion actual en la que me encuentro
                        miLocalizacionLatLong = LatLng(location.latitude, location.longitude)

                        eliminarMarcaRepartidor()
                        addMarcaRepartidor()
                        addMarcaDireccion()
                        pintarRuta()

                        if (repartidorLatLong != null){
                            //LA CAMARA NO SIGUE AL REPARTIDOR (O UNO U OTRO)
                            googleMap?.moveCamera(CameraUpdateFactory.newCameraPosition(
                                CameraPosition.builder().target(
                                    LatLng(repartidorLatLong?.latitude!!, repartidorLatLong?.longitude!!)
                                ).zoom(15f).build()
                            ))
                        }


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
        //inicializa la posicion en tiempo real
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

        if(requestCode == REQUEST_PHONE_CALL) {
            llamar()
        }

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