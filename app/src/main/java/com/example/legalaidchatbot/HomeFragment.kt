package com.example.legalaidchatbot

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.cardview.widget.CardView
import androidx.navigation.fragment.findNavController

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        // Assume the user's name is "Sarah" (from the screenshot)
        val tvWelcome = view.findViewById<TextView>(R.id.tv_welcome_name)
        tvWelcome.text = "Welcome, Sarah" // You might want to get this dynamically later

        // Handle card clicks
        view.findViewById<CardView>(R.id.card_start_chat).setOnClickListener { 
            // Navigate to ChatFragment using the defined action
            findNavController().navigate(R.id.action_homeFragment_to_chatFragment) 
        }
        
        view.findViewById<CardView>(R.id.card_access_resources).setOnClickListener { 
            findNavController().navigate(R.id.action_homeFragment_to_resourcesFragment)
        }

        view.findViewById<CardView>(R.id.card_emergency_sos).setOnClickListener { 
            // Navigate to Emergency Activity/Fragment
            startActivity(Intent(requireContext(), EmergencyActivity::class.java))
        }

        // TODO: Add click listeners for other cards (e.g., Institutions) here...

        return view
    }
}