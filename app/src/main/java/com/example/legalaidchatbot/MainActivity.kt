package com.example.legalaidchatbot

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.libraries.places.api.Places

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize all app-wide services from the MainActivity.

        initializePlaces()

        // The NavHostFragment in activity_main.xml handles displaying the HomeFragment.
    }

    /**
     * Initializes the Supabase client using the SupabaseManager singleton.
     * The required URL and Key are pulled from the app's BuildConfig fields.
     */


    /**
     * Initializes the Google Places SDK.
     * This check ensures it only runs once.
     */
    private fun initializePlaces() {
        val apiKey = getString(R.string.google_maps_key)
        if (!Places.isInitialized()) {
            Places.initialize(applicationContext, apiKey)
        }
    }
}

