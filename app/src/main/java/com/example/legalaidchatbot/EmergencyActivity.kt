package com.example.legalaidchatbot

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class EmergencyActivity : AppCompatActivity() {

    private val CALL_PERMISSION_REQUEST_CODE = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_emergency)

        // Find the CardViews (or buttons) from XML
        val callButton = findViewById<androidx.cardview.widget.CardView>(R.id.card_call_helpline)
        val messageButton = findViewById<androidx.cardview.widget.CardView>(R.id.card_send_message)

        callButton.setOnClickListener {
            // Initiate the emergency call process
            attemptEmergencyCall("112") // Use local national emergency number
        }

        messageButton.setOnClickListener {
            // Placeholder for sending a message
            Toast.makeText(this, "Sending emergency message to trusted contacts...", Toast.LENGTH_SHORT).show()
            // In a real app, this would use SMSManager or an API call.
        }
    }

    private fun attemptEmergencyCall(number: String) {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            // Request permission from the user
            ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.CALL_PHONE), CALL_PERMISSION_REQUEST_CODE)
        } else {
            // Permission already granted, proceed with the call
            val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
            startActivity(intent)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CALL_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // User granted permission, attempt call again
                attemptEmergencyCall("112")
            } else {
                Toast.makeText(this, "Call permission denied. Cannot make direct calls.", Toast.LENGTH_LONG).show()
            }
        }
    }
}