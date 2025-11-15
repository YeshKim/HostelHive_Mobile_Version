package com.example.hostelhive

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class BookingsAdapter(
    private var bookings: List<BookingResponse>
) : RecyclerView.Adapter<BookingsAdapter.BookingViewHolder>() {

    class BookingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val hostelNameText: TextView = view.findViewById(R.id.hostelNameText)
        val bookingIdText: TextView = view.findViewById(R.id.bookingIdText)
        val roomNumberText: TextView = view.findViewById(R.id.roomNumberText)
        val checkInDateText: TextView = view.findViewById(R.id.checkInDateText)
        val checkOutDateText: TextView = view.findViewById(R.id.checkOutDateText)
        val statusBadge: TextView = view.findViewById(R.id.statusBadge)
        val statusIndicator: View = view.findViewById(R.id.statusIndicator)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val booking = bookings[position]

        holder.bookingIdText.text = "Booking #${booking.id}"
        holder.hostelNameText.text = "Hostel ID: ${booking.hostelId}" // You'll replace this later with real name
        holder.roomNumberText.text = "Room ${booking.roomId}"

        // Beautiful formatted dates
        holder.checkInDateText.text = formatDate(booking.checkInDate)
        holder.checkOutDateText.text = formatDate(booking.checkOutDate)

        // Optional: Show duration in one line (you can keep both or use this)
        // holder.checkInDateText.text = "${formatDate(booking.checkInDate)} – ${formatDate(booking.checkOutDate)}"

        // Status handling
        when (booking.status?.uppercase()) {
            "ACTIVE", "CONFIRMED" -> {
                holder.statusBadge.text = "Active"
                holder.statusBadge.setBackgroundResource(R.drawable.status_badge_active)
                holder.statusIndicator.setBackgroundResource(R.drawable.status_success)
            }
            "PENDING" -> {
                holder.statusBadge.text = "Pending Approval"
                holder.statusBadge.setBackgroundResource(R.drawable.status_badge_pending)
                holder.statusIndicator.setBackgroundResource(R.drawable.status_pending)
            }
            "CANCELLED" -> {
                holder.statusBadge.text = "Cancelled"
                holder.statusBadge.setBackgroundResource(R.drawable.status_badge_cancelled)
                holder.statusIndicator.setBackgroundResource(R.drawable.status_failed)
            }
            "COMPLETED" -> {
                holder.statusBadge.text = "Completed"
                holder.statusBadge.setBackgroundResource(R.drawable.status_badge_completed)
                holder.statusIndicator.setBackgroundResource(R.drawable.status_success)
            }
            else -> {
                holder.statusBadge.text = booking.status?.replaceFirstChar { it.uppercase() } ?: "Unknown"
                holder.statusBadge.setBackgroundResource(R.drawable.status_badge_pending)
                holder.statusIndicator.setBackgroundResource(R.drawable.status_pending)
            }
        }
    }

    override fun getItemCount() = bookings.size

    fun updateBookings(newBookings: List<BookingResponse>) {
        bookings = newBookings
        notifyDataSetChanged()
    }

    // Super clean & reliable date formatter
    private fun formatDate(dateString: String?): String {
        if (dateString.isNullOrBlank()) return "Not set"

        return try {
            val input = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val output = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            val date = input.parse(dateString)
            output.format(date!!)
        } catch (e: Exception) {
            dateString // fallback
        }
    }
}