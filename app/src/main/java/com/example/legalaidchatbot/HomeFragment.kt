package com.example.legalaidchatbot

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Use the UserManager to get the user's display name
        val userName = UserManager.getUserDisplayName()
        val tvWelcome = view.findViewById<TextView>(R.id.tv_welcome_name)
        tvWelcome.text = "Welcome, $userName"

        // --- Navigation for Core Action Cards ---
        view.findViewById<CardView>(R.id.card_start_chat).setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_chatFragment)
        }

        view.findViewById<CardView>(R.id.card_access_resources).setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_resourcesFragment)
        }

        view.findViewById<CardView>(R.id.card_find_institutions).setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_institutionsFragment)
        }

        view.findViewById<CardView>(R.id.card_emergency_sos).setOnClickListener {
            startActivity(Intent(requireContext(), EmergencyActivity::class.java))
        }

        // --- Navigation for Profile/Settings Button ---
        view.findViewById<ImageView>(R.id.btn_settings).setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_settingsFragment)
        }
    }
}
