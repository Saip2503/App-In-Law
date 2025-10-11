package com.example.legalaidchatbot

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

// The FaqItem data class was removed from here to fix the redeclaration error.
// It now lives in its own file, FaqItem.kt.

class FaqAdapter(private val items: List<FaqItem>) : RecyclerView.Adapter<FaqAdapter.FaqViewHolder>() {

    class FaqViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val questionTextView: TextView = view.findViewById(R.id.tv_faq_question)
        // Add a reference to the answer TextView
        val answerTextView: TextView = view.findViewById(R.id.tv_faq_answer)
        val rootLayout: View = view // The root view of the item
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FaqViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_faq, parent, false)
        return FaqViewHolder(view)
    }

    override fun onBindViewHolder(holder: FaqViewHolder, position: Int) {
        val item = items[position]
        holder.questionTextView.text = item.question
        holder.answerTextView.text = item.answer

        // Set an onClickListener to toggle visibility
        holder.rootLayout.setOnClickListener {
            val isVisible = holder.answerTextView.visibility == View.VISIBLE
            holder.answerTextView.visibility = if (isVisible) View.GONE else View.VISIBLE
        }
    }

    override fun getItemCount() = items.size
}

class FaqFragment : Fragment() {

    private lateinit var faqRecyclerView: RecyclerView
    private lateinit var faqAdapter: FaqAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_faq, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar(view)

        faqRecyclerView = view.findViewById(R.id.faq_recycler_view)
        faqRecyclerView.layoutManager = LinearLayoutManager(context)

        // Load data and set up the adapter
        val repository = FAQRepository(requireContext())
        val faqList = repository.loadFaqData()
        faqAdapter = FaqAdapter(faqList)
        faqRecyclerView.adapter = faqAdapter
    }

    private fun setupToolbar(view: View) {
        val toolbar: Toolbar = view.findViewById(R.id.toolbar_faq)
        (activity as? AppCompatActivity)?.setSupportActionBar(toolbar)
        (activity as? AppCompatActivity)?.supportActionBar?.title = "Frequently Asked Questions"
        (activity as? AppCompatActivity)?.supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
    }
}
