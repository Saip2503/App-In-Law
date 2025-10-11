package com.example.legalaidchatbot.ui.resources

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.legalaidchatbot.R

class ResourcesAdapter(
    private var resources: List<ResourceArticle>, // Changed to 'var' to allow modification
    private val onItemClicked: (String) -> Unit
) : RecyclerView.Adapter<ResourcesAdapter.ResourceViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResourceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_resource_article, parent, false)
        return ResourceViewHolder(view)
    }

    override fun onBindViewHolder(holder: ResourceViewHolder, position: Int) {
        holder.bind(resources[position])
    }

    override fun getItemCount(): Int = resources.size

    inner class ResourceViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleTextView: TextView = itemView.findViewById(R.id.tv_article_title)
        private val descriptionTextView: TextView = itemView.findViewById(R.id.tv_article_description)

        fun bind(resource: ResourceArticle) {
            titleTextView.text = resource.title
            descriptionTextView.text = resource.description
            itemView.setOnClickListener { onItemClicked(resource.url) }
        }
    }

    // New method to update the adapter's data with search results
    @SuppressLint("NotifyDataSetChanged")
    fun filterList(filteredList: List<ResourceArticle>) {
        resources = filteredList
        notifyDataSetChanged()
    }
}