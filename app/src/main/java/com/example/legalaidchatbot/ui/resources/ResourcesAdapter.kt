package com.example.legalaidchatbot.ui.resources

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.legalaidchatbot.R

class ResourcesAdapter(private val resources: List<ResourceArticle>) :
    RecyclerView.Adapter<ResourcesAdapter.ResourceViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResourceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_resource_article, parent, false)
        return ResourceViewHolder(view)
    }

    override fun onBindViewHolder(holder: ResourceViewHolder, position: Int) {
        val resource = resources[position]
        holder.bind(resource)
    }

    override fun getItemCount(): Int = resources.size

    inner class ResourceViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleTextView: TextView = itemView.findViewById(R.id.tv_article_title)
        private val descriptionTextView: TextView = itemView.findViewById(R.id.tv_article_description)
        private val readIcon: ImageView = itemView.findViewById(R.id.iv_read_article)

        fun bind(resource: ResourceArticle) {
            titleTextView.text = resource.title
            descriptionTextView.text = resource.description

            itemView.setOnClickListener {
                // Handle item click, e.g., navigate to a detailed view or show a Toast
                Toast.makeText(itemView.context, "Clicked on: ${resource.title}", Toast.LENGTH_SHORT).show()
                // TODO: Implement navigation to a detailed article screen if needed
            }
            
            readIcon.setOnClickListener {
                 // Also handle icon click, could be the same as item click or different
                Toast.makeText(itemView.context, "Read: ${resource.title}", Toast.LENGTH_SHORT).show()
                // TODO: Implement navigation to a detailed article screen if needed
            }
        }
    }
}