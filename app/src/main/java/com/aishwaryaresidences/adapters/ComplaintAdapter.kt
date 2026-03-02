package com.aishwaryaresidences.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.aishwaryaresidences.R
import com.aishwaryaresidences.models.Complaint
import com.aishwaryaresidences.utils.ValidationUtils

/**
 * Custom RecyclerView Adapter for complaints list.
 *
 * MAD Unit 5: Custom Adapter pattern with RecyclerView.
 * MAD Unit 4: Supports Context Menu for deleting complaints (long press).
 */
class ComplaintAdapter(
    private var complaints: List<Complaint> = emptyList(),
    private val onLongClick: ((Complaint) -> Unit)? = null
) : RecyclerView.Adapter<ComplaintAdapter.ComplaintViewHolder>() {

    /** Track the complaint selected via long press for Context Menu */
    var selectedComplaint: Complaint? = null

    inner class ComplaintViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardComplaint)
        val tvTitle: TextView = itemView.findViewById(R.id.tvComplaintTitle)
        val tvDescription: TextView = itemView.findViewById(R.id.tvComplaintDescription)
        val tvCategory: TextView = itemView.findViewById(R.id.tvComplaintCategory)
        val tvStatus: TextView = itemView.findViewById(R.id.tvComplaintStatus)
        val tvDate: TextView = itemView.findViewById(R.id.tvComplaintDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComplaintViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_complaint, parent, false)
        return ComplaintViewHolder(view)
    }

    override fun onBindViewHolder(holder: ComplaintViewHolder, position: Int) {
        val complaint = complaints[position]

        holder.tvTitle.text = complaint.title
        holder.tvDescription.text = complaint.description
        holder.tvCategory.text = complaint.category
        holder.tvStatus.text = ValidationUtils.formatStatus(complaint.status)
        holder.tvDate.text = complaint.createdAt

        // Status color coding
        val statusColor = when (complaint.status) {
            "open" -> android.graphics.Color.parseColor("#F44336")
            "in_progress" -> android.graphics.Color.parseColor("#FF9800")
            "resolved" -> android.graphics.Color.parseColor("#4CAF50")
            else -> android.graphics.Color.parseColor("#9E9E9E")
        }
        holder.tvStatus.setTextColor(statusColor)

        // Unit 4: Long press for Context Menu
        holder.cardView.setOnLongClickListener {
            selectedComplaint = complaint
            onLongClick?.invoke(complaint)
            false // return false to allow context menu to show
        }
    }

    override fun getItemCount(): Int = complaints.size

    fun updateComplaints(newComplaints: List<Complaint>) {
        complaints = newComplaints
        notifyDataSetChanged()
    }
}
