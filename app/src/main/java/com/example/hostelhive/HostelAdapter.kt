package com.example.hostelhive

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HostelAdapter(private var hostels: List<Hostel>) :
    RecyclerView.Adapter<HostelAdapter.HostelViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HostelViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hostel, parent, false)
        return HostelViewHolder(view)
    }

    override fun onBindViewHolder(holder: HostelViewHolder, position: Int) {
        val hostel = hostels[position]
        holder.bind(hostel)
    }

    override fun getItemCount() = hostels.size

    fun updateData(newHostels: List<Hostel>) {
        hostels = newHostels
        notifyDataSetChanged()
    }

    class HostelViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val hostelImage: ImageView = itemView.findViewById(R.id.hostelImage)
        private val nameText: TextView = itemView.findViewById(R.id.hostelName)
        private val locationText: TextView = itemView.findViewById(R.id.hostelLocation)
        private val priceText: TextView = itemView.findViewById(R.id.hostelPrice)
        private val descriptionText: TextView = itemView.findViewById(R.id.hostelDescription)
        private val amenitiesText: TextView = itemView.findViewById(R.id.hostelAmenities)
        private val roomTypeText: TextView = itemView.findViewById(R.id.hostelRoomType)
        private val contactText: TextView = itemView.findViewById(R.id.hostelContact)

        fun bind(hostel: Hostel) {
            // Display image if available
            if (!hostel.imagesBase64.isNullOrEmpty()) {
                val bitmap = Base64Utils.getFirstImageBitmap(hostel.imagesBase64)
                if (bitmap != null) {
                    hostelImage.setImageBitmap(bitmap)
                    hostelImage.visibility = View.VISIBLE
                } else {
                    hostelImage.visibility = View.GONE
                }
            } else {
                hostelImage.visibility = View.GONE
            }

            nameText.text = hostel.name
            locationText.text = hostel.location
            priceText.text = "KSH ${hostel.pricePerMonth.toInt()}/month"

            // Description
            descriptionText.text = if (hostel.description?.isNotEmpty() == true) {
                hostel.description
            } else {
                "No description available"
            }

            // Amenities
            val amenitiesList = hostel.amenities?.map { it.name }?.joinToString(", ")
                ?: "No amenities listed"
            amenitiesText.text = "Amenities: $amenitiesList"

            // Room Type
            val roomType = hostel.roomType?.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                ?: "Not specified"
            roomTypeText.text = "Room Type: $roomType"

            // Contact
            contactText.text = "Contact: ${hostel.contactPhone ?: "N/A"}"

            // Add click listener to navigate to detail page
            itemView.setOnClickListener {
                val intent = Intent(itemView.context, HostelDetailActivity::class.java)
                intent.putExtra("hostel_id", hostel.id)
                itemView.context.startActivity(intent)
            }
        }
    }
}