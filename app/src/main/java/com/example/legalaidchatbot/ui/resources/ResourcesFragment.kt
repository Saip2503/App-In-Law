package com.example.legalaidchatbot.ui.resources

import android.content.Intent
import android.net.Uri
import android.os.Bundle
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
import java.util.Locale

class ResourcesFragment : Fragment() {

    private lateinit var toolbar: Toolbar
    private lateinit var resourcesRecyclerView: RecyclerView
    private lateinit var resourcesAdapter: ResourcesAdapter
    private lateinit var searchView: SearchView // Add a reference for the SearchView

    // Keep the original, full list of articles
    private val allArticles = listOf(
        ResourceArticle(
            title = "The Protection of Women from Domestic Violence Act, 2005",
            description = "Official government PDF outlining the full act, your rights, and protection orders.",
            url = "https://legislative.gov.in/sites/default/files/A2005-43.pdf"
        ),
        ResourceArticle(
            title = "Cybercrime: A Handbook for Policymakers",
            description = "A UN guide covering cyber harassment, online threats, and digital safety.",
            url = "https://www.unodc.org/documents/e4j/Cybercrime/Cybercrime_Handbook_for_Policymakers.pdf"
        ),
        ResourceArticle(
            title = "Filing an FIR: Your Rights",
            description = "A guide from the Commonwealth Human Rights Initiative on the process of filing a First Information Report.",
            url = "https://www.humanrightsinitiative.org/publications/police/fir.pdf"
        ),
        ResourceArticle(
            title = "Property Rights of Women in India",
            description = "An overview from the National Commission for Women on property and inheritance rights.",
            url = "http://ncw.nic.in/important-links/property-rights-women"
        ),
        ResourceArticle(
            title = "Child Custody in India: All You Need to Know",
            description = "A detailed article explaining the types of custody and the laws governing them.",
            url = "https://www.legalserviceindia.com/legal/article-72-child-custody-in-india.html"
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_resources, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        toolbar = view.findViewById(R.id.toolbar_resources)
        resourcesRecyclerView = view.findViewById(R.id.recycler_view_resources)
        searchView = view.findViewById(R.id.search_view_resources) // Initialize the SearchView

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

    private fun setupSearch() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            // This method is called when the user hits "enter" or the search button.
            override fun onQueryTextSubmit(query: String?): Boolean {
                filter(query)
                return true
            }

            // This method is called every time the text in the search bar changes.
            override fun onQueryTextChange(newText: String?): Boolean {
                filter(newText)
                return true
            }
        })
    }

    private fun filter(text: String?) {
        val filteredList = mutableListOf<ResourceArticle>()

        // If the search text is empty, show all articles
        if (text.isNullOrBlank()) {
            filteredList.addAll(allArticles)
        } else {
            // Otherwise, filter the list
            val query = text.lowercase(Locale.getDefault())
            for (article in allArticles) {
                // Check if the title or description contains the search query
                if (article.title.lowercase(Locale.getDefault()).contains(query) ||
                    article.description.lowercase(Locale.getDefault()).contains(query)) {
                    filteredList.add(article)
                }
            }
        }
        // Update the adapter with the new, filtered list
        resourcesAdapter.filterList(filteredList)
    }
}