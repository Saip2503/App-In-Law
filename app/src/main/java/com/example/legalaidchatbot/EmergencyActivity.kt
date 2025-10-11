package com.example.legalaidchatbot

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.telephony.SmsManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class EmergencyActivity : AppCompatActivity() {

    private val CALL_PERMISSION_REQUEST_CODE = 101
    private val SMS_PERMISSION_REQUEST_CODE = 102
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
            val trustedContactNumber = "1234567890" // In a real app, let user configure this
            val emergencyMessage = "I am in an emergency and need help. This is an automated message from my Legal Aid app."
            attemptSendMessage(trustedContactNumber, emergencyMessage)
        }
    }
    private fun attemptSendMessage(number: String, message: String) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            // Request permission
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.SEND_SMS), SMS_PERMISSION_REQUEST_CODE)
        } else {
            // Permission granted, send the SMS
            try {
                val smsManager = SmsManager.getDefault()
                smsManager.sendTextMessage(number, null, message, null, null)
                Toast.makeText(this, "Emergency message sent to trusted contact.", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Failed to send message. Please check your service.", Toast.LENGTH_LONG).show()
                e.printStackTrace()
            }
        }
    }

    private fun attemptEmergencyCall(number: String) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            // Request permission from the user
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CALL_PHONE), CALL_PERMISSION_REQUEST_CODE)
        } else {
            // Permission already granted, proceed with the call
            val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
            startActivity(intent)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            CALL_PERMISSION_REQUEST_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // User granted permission, attempt call again
                    attemptEmergencyCall("112")
                } else {
                    Toast.makeText(this, "Call permission denied. Cannot make direct calls.", Toast.LENGTH_LONG).show()
                }
            }
            SMS_PERMISSION_REQUEST_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(this, "SMS permission granted. Tap the message button again to send.", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "SMS permission denied. Cannot send messages.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
