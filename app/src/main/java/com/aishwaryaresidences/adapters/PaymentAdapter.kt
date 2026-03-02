package com.aishwaryaresidences.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.aishwaryaresidences.R
import com.aishwaryaresidences.models.Payment
import com.aishwaryaresidences.utils.ValidationUtils

/**
 * Custom RecyclerView Adapter for payment history list.
 *
 * MAD Unit 5: Custom Adapter with RecyclerView and CardView items.
 * MAD Unit 3: Uses CardView for each payment item.
 */
class PaymentAdapter(
    private var payments: List<Payment> = emptyList()
) : RecyclerView.Adapter<PaymentAdapter.PaymentViewHolder>() {

    /** ViewHolder using ViewBinding-style manual binding */
    inner class PaymentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardPayment)
        val tvMonth: TextView = itemView.findViewById(R.id.tvPaymentMonth)
        val tvAmount: TextView = itemView.findViewById(R.id.tvPaymentAmount)
        val tvStatus: TextView = itemView.findViewById(R.id.tvPaymentStatus)
        val tvDate: TextView = itemView.findViewById(R.id.tvPaymentDate)
        val tvMethod: TextView = itemView.findViewById(R.id.tvPaymentMethod)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaymentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_payment, parent, false)
        return PaymentViewHolder(view)
    }

    override fun onBindViewHolder(holder: PaymentViewHolder, position: Int) {
        val payment = payments[position]

        // Unit 1: setText() usage for displaying data
        holder.tvMonth.text = "${payment.month} ${payment.year}"
        holder.tvAmount.text = ValidationUtils.formatCurrency(payment.amount)
        holder.tvStatus.text = ValidationUtils.formatStatus(payment.status)
        holder.tvDate.text = payment.paymentDate
        holder.tvMethod.text = payment.paymentMethod

        // Color-code status indicator
        val statusColor = when (payment.status) {
            "completed" -> android.graphics.Color.parseColor("#4CAF50")
            "pending" -> android.graphics.Color.parseColor("#FF9800")
            "failed" -> android.graphics.Color.parseColor("#F44336")
            else -> android.graphics.Color.parseColor("#9E9E9E")
        }
        holder.tvStatus.setTextColor(statusColor)
    }

    override fun getItemCount(): Int = payments.size

    /** Update adapter data and refresh list */
    fun updatePayments(newPayments: List<Payment>) {
        payments = newPayments
        notifyDataSetChanged()
    }
}
