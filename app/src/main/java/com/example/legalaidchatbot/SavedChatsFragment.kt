package com.example.legalaidchatbot

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView

class SavedChatsFragment : Fragment() {

    // You will need to create a SavedChatAdapter and a layout for its items.
    // private lateinit var savedChatsRecyclerView: RecyclerView
    // private lateinit var savedChatsAdapter: SavedChatAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_saved_chats, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar(view)

        // savedChatsRecyclerView = view.findViewById(R.id.saved_chats_recycler_view)
        // ... setup for RecyclerView ...

        view.findViewById<Button>(R.id.btn_clear_history).setOnClickListener {
            Toast.makeText(context, "Clearing chat history...", Toast.LENGTH_SHORT).show()
            // TODO: Implement logic to clear saved chats from database/storage
        }
    }

    private fun setupToolbar(view: View) {
        val toolbar: Toolbar = view.findViewById(R.id.toolbar_saved_chats)
        (activity as? AppCompatActivity)?.setSupportActionBar(toolbar)
        (activity as? AppCompatActivity)?.supportActionBar?.title = "Saved Chats"
        (activity as? AppCompatActivity)?.supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
    }
}
