package com.example.legalaidchatbot.ui.institutions

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.legalaidchatbot.R
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.model.RectangularBounds
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.android.libraries.places.api.net.SearchByTextRequest

class InstitutionsFragment : Fragment(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var placesClient: PlacesClient
    private var lastKnownLocation: Location? = null

    private lateinit var etRadius: EditText

    private val LOCATION_PERMISSION_REQUEST_CODE = 1
    private val TAG = "InstitutionsFragment"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        placesClient = Places.createClient(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_institutions, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        etRadius = view.findViewById(R.id.et_radius)

        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        view.findViewById<Button>(R.id.btn_find_courts).setOnClickListener {
            searchNearby("Courts", BitmapDescriptorFactory.HUE_RED)
        }

        view.findViewById<Button>(R.id.btn_find_lawyers).setOnClickListener {
            searchNearby("Lawyers", BitmapDescriptorFactory.HUE_BLUE)
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap.uiSettings.isZoomControlsEnabled = true
        enableMyLocation()
    }

    private fun enableMyLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.isMyLocationEnabled = true
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    lastKnownLocation = location
                    val currentLatLng = LatLng(location.latitude, location.longitude)
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 12f)) // Zoom out a bit initially
                } else {
                    Toast.makeText(requireContext(), "Could not get current location. Please ensure location is enabled.", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST_CODE)
        }
    }

    private fun searchNearby(query: String, markerColor: Float) {
        if (lastKnownLocation == null) {
            Toast.makeText(requireContext(), "Cannot get your location for search.", Toast.LENGTH_SHORT).show()
            return
        }

        mMap.clear()
        val radiusInMeters = etRadius.text.toString().toDoubleOrNull() ?: 5000.0

        // Define the fields to return
        val placeFields = listOf(Place.Field.NAME, Place.Field.LAT_LNG, Place.Field.ADDRESS)

        val center = LatLng(lastKnownLocation!!.latitude, lastKnownLocation!!.longitude)
        val northEast = com.google.maps.android.SphericalUtil.computeOffset(center, radiusInMeters, 45.0)
        val southWest = com.google.maps.android.SphericalUtil.computeOffset(center, radiusInMeters, 225.0)
        val bounds = RectangularBounds.newInstance(southWest, northEast)


        // Build the Text Search request
        val searchByTextRequest = SearchByTextRequest.builder(query, placeFields)
            .setMaxResultCount(20) // Get up to 20 results
            .setLocationBias(bounds)
            .build()

        placesClient.searchByText(searchByTextRequest).addOnSuccessListener { response ->
            val places = response.places
            if (places.isEmpty()) {
                Toast.makeText(requireContext(), "No nearby $query found.", Toast.LENGTH_SHORT).show()
            } else {
                for (place in places) {
                    place.latLng?.let { latLng ->
                        mMap.addMarker(
                            MarkerOptions()
                                .position(latLng)
                                .title(place.name)
                                .snippet(place.address) // Add address to the marker
                                .icon(BitmapDescriptorFactory.defaultMarker(markerColor))
                        )
                    }
                }
            }
        }.addOnFailureListener { exception ->
            Log.e(TAG, "Place search failed: ${exception.message}")
            Toast.makeText(requireContext(), "Error finding places: ${exception.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation()
            } else {
                Toast.makeText(requireContext(), "Location permission is required to use the map.", Toast.LENGTH_LONG).show()
            }
        }
    }
}