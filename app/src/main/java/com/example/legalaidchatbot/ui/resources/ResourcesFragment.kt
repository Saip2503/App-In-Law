package com.example.legalaidchatbot.ui.resources

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.legalaidchatbot.R

class ResourcesFragment : Fragment() {

    private lateinit var toolbar: Toolbar
    private lateinit var resourcesRecyclerView: RecyclerView
    private lateinit var resourcesAdapter: ResourcesAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_resources, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        toolbar = view.findViewById(R.id.toolbar_resources)
        resourcesRecyclerView = view.findViewById(R.id.recycler_view_resources)

        // Setup toolbar
        (requireActivity() as AppCompatActivity).setSupportActionBar(toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            // title = "Resources" // Title is already set in fragment_resources.xml
        }

        toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        // Setup RecyclerView
        resourcesRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        
        // Create sample data for resources
        val sampleArticles = listOf(
            ResourceArticle("Understanding Domestic Violence", "Learn about the different forms of domestic violence and your rights."),
            ResourceArticle("Cyber Harassment: What You Need to Know", "A guide to identifying and dealing with online harassment."),
            ResourceArticle("Filing an FIR: A Step-by-Step Guide", "Understand the process of filing a First Information Report (FIR) with the police."),
            ResourceArticle("Marriage and Property Rights", "Learn about your property rights within a marriage and during a divorce."),
            ResourceArticle("Child Custody Laws in India", "An overview of child custody laws and procedures.")
        )

        resourcesAdapter = ResourcesAdapter(sampleArticles)
        resourcesRecyclerView.adapter = resourcesAdapter

        // TODO: Initialize other views (SearchBar)
        // TODO: Implement search and filter logic
    }
}