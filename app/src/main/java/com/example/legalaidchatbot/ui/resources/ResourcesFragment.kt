package com.example.legalaidchatbot.ui.resources

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.legalaidchatbot.R
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.InputStreamReader
import java.util.Locale

class ResourcesFragment : Fragment() {

    private lateinit var toolbar: Toolbar
    private lateinit var resourcesRecyclerView: RecyclerView
    private lateinit var resourcesAdapter: ResourcesAdapter
    private lateinit var searchView: SearchView
    private var allArticles: List<ResourceArticle> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_resources, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        toolbar = view.findViewById(R.id.toolbar_resources)
        resourcesRecyclerView = view.findViewById(R.id.recycler_view_resources)
        searchView = view.findViewById(R.id.search_view_resources)

        // Load articles from JSON
        allArticles = loadArticlesFromJson()

        // Setup toolbar
        (requireActivity() as AppCompatActivity).setSupportActionBar(toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { findNavController().popBackStack() }

        // Setup RecyclerView
        resourcesRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        resourcesAdapter = ResourcesAdapter(allArticles) { articleUrl ->
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(articleUrl))
            startActivity(intent)
        }
        resourcesRecyclerView.adapter = resourcesAdapter

        // Activate the search functionality
        setupSearch()
    }

    private fun loadArticlesFromJson(): List<ResourceArticle> {
        try {
            // Open the resource stream for the JSON file in res/raw
            val inputStream = requireContext().resources.openRawResource(R.raw.resource_articles)
            val reader = InputStreamReader(inputStream)

            // Define the type of the list we expect from JSON
            val articleListType = object : TypeToken<List<ResourceArticle>>() {}.type

            // Use Gson to parse the JSON into a list of ResourceArticle objects
            return Gson().fromJson(reader, articleListType)
        } catch (e: Exception) {
            // Log an error if the file can't be read or parsed
            Log.e("ResourcesFragment", "Error reading or parsing resource_articles.json", e)
            return emptyList() // Return an empty list on failure
        }
    }

    private fun setupSearch() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                filter(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filter(newText)
                return true
            }
        })
    }

    private fun filter(text: String?) {
        val filteredList = mutableListOf<ResourceArticle>()
        if (text.isNullOrBlank()) {
            filteredList.addAll(allArticles)
        } else {
            val query = text.lowercase(Locale.getDefault())
            for (article in allArticles) {
                if (article.title.lowercase(Locale.getDefault()).contains(query) ||
                    article.description.lowercase(Locale.getDefault()).contains(query)) {
                    filteredList.add(article)
                }
            }
        }
        resourcesAdapter.filterList(filteredList)
    }
}
