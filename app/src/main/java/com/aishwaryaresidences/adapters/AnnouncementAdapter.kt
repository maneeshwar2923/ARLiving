package com.aishwaryaresidences.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.aishwaryaresidences.R
import com.aishwaryaresidences.models.Announcement

/**
 * Custom RecyclerView Adapter for announcements list.
 * MAD Unit 5: Custom Adapter with CardView items in RecyclerView.
 */
class AnnouncementAdapter(
    private var announcements: List<Announcement> = emptyList()
) : RecyclerView.Adapter<AnnouncementAdapter.AnnouncementViewHolder>() {

    inner class AnnouncementViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardAnnouncement)
        val tvTitle: TextView = itemView.findViewById(R.id.tvAnnouncementTitle)
        val tvMessage: TextView = itemView.findViewById(R.id.tvAnnouncementMessage)
        val tvPriority: TextView = itemView.findViewById(R.id.tvAnnouncementPriority)
        val tvDate: TextView = itemView.findViewById(R.id.tvAnnouncementDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnnouncementViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_announcement, parent, false)
        return AnnouncementViewHolder(view)
    }

    override fun onBindViewHolder(holder: AnnouncementViewHolder, position: Int) {
        val announcement = announcements[position]
        holder.tvTitle.text = announcement.title
        holder.tvMessage.text = announcement.message
        holder.tvPriority.text = announcement.priority.uppercase()
        holder.tvDate.text = announcement.createdAt

        // Priority color coding
        val priorityColor = when (announcement.priority) {
            "urgent" -> android.graphics.Color.parseColor("#F44336")
            "important" -> android.graphics.Color.parseColor("#FF9800")
            else -> android.graphics.Color.parseColor("#4CAF50")
        }
        holder.tvPriority.setTextColor(priorityColor)
    }

    override fun getItemCount(): Int = announcements.size

    fun updateAnnouncements(newAnnouncements: List<Announcement>) {
        announcements = newAnnouncements
        notifyDataSetChanged()
    }
}
