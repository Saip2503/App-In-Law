package com.example.legalaidchatbot

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.button.MaterialButton

class SettingsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar(view)
        setupClickListeners(view)

        view.findViewById<TextView>(R.id.tv_user_name).text = "Sarah Smith"
        view.findViewById<TextView>(R.id.tv_user_email).text = "sarah.smith@example.com"
    }

    private fun setupToolbar(view: View) {
        val toolbar: Toolbar = view.findViewById(R.id.toolbar_settings)
        (activity as? AppCompatActivity)?.setSupportActionBar(toolbar)
        (activity as? AppCompatActivity)?.supportActionBar?.title = "Settings"
        (activity as? AppCompatActivity)?.supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun setupClickListeners(view: View) {
        view.findViewById<ImageView>(R.id.setting_edit_profile).setOnClickListener {
            Toast.makeText(context, "Navigating to Edit Profile...", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<LinearLayout>(R.id.setting_emergency_contacts).setOnClickListener {
            Toast.makeText(context, "Opening Emergency Contacts Manager...", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<LinearLayout>(R.id.setting_saved_chats).setOnClickListener {
            findNavController().navigate(R.id.action_settingsFragment_to_savedChatsFragment)
        }

        view.findViewById<LinearLayout>(R.id.setting_language).setOnClickListener {
            Toast.makeText(context, "Opening Language Selector...", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<LinearLayout>(R.id.setting_notifications).setOnClickListener {
            Toast.makeText(context, "Managing Notification Preferences...", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<LinearLayout>(R.id.setting_faq).setOnClickListener {
            findNavController().navigate(R.id.action_settingsFragment_to_faqFragment)
        }

        view.findViewById<LinearLayout>(R.id.setting_privacy).setOnClickListener {
            Toast.makeText(context, "Viewing Privacy Policy...", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<LinearLayout>(R.id.setting_about).setOnClickListener {
            Toast.makeText(context, "Viewing App Version and Info...", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<MaterialButton>(R.id.btn_logout).setOnClickListener {
            Toast.makeText(context, "Logging out...", Toast.LENGTH_LONG).show()

            val intent = Intent(requireActivity(), AuthActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
        }
    }
}
