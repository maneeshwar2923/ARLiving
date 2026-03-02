package com.aishwaryaresidences.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.aishwaryaresidences.R
import com.aishwaryaresidences.models.Suggestion
import com.aishwaryaresidences.utils.ValidationUtils

/**
 * Custom RecyclerView Adapter for suggestions list.
 * MAD Unit 5: Custom Adapter with RecyclerView.
 */
class SuggestionAdapter(
    private var suggestions: List<Suggestion> = emptyList()
) : RecyclerView.Adapter<SuggestionAdapter.SuggestionViewHolder>() {

    inner class SuggestionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvSuggestion: TextView = itemView.findViewById(R.id.tvSuggestionText)
        val tvCategory: TextView = itemView.findViewById(R.id.tvSuggestionCategory)
        val tvStatus: TextView = itemView.findViewById(R.id.tvSuggestionStatus)
        val tvDate: TextView = itemView.findViewById(R.id.tvSuggestionDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SuggestionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_suggestion, parent, false)
        return SuggestionViewHolder(view)
    }

    override fun onBindViewHolder(holder: SuggestionViewHolder, position: Int) {
        val suggestion = suggestions[position]
        holder.tvSuggestion.text = suggestion.suggestionText
        holder.tvCategory.text = suggestion.category
        holder.tvStatus.text = ValidationUtils.formatStatus(suggestion.status)
        holder.tvDate.text = suggestion.createdAt
    }

    override fun getItemCount(): Int = suggestions.size

    fun updateSuggestions(newSuggestions: List<Suggestion>) {
        suggestions = newSuggestions
        notifyDataSetChanged()
    }
}
