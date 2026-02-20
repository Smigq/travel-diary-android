package com.example.traveldiary.ui.locations

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.traveldiary.R
import com.example.traveldiary.data.local.entities.Location
import com.example.traveldiary.data.local.entities.UserLocationMark
import com.example.traveldiary.databinding.ItemLocationBinding
import com.example.traveldiary.utils.ImageUtils
import java.io.File

class LocationsAdapter(
    private val onItemClick: (Location) -> Unit,
    private val onEditClick: (Location) -> Unit,
    private val onDeleteClick: (Location) -> Unit,
    private val onMarkVisited: (Location) -> Unit = {},
    private val onMarkWishlist: (Location) -> Unit = {},
    private val getMarkForLocation: ((Int) -> UserLocationMark?)? = null
) : ListAdapter<Location, LocationsAdapter.LocationViewHolder>(LocationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LocationViewHolder {
        val binding = ItemLocationBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return LocationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LocationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class LocationViewHolder(
        private val binding: ItemLocationBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(location: Location) {
            binding.apply {
                textName.text = location.name
                textLocation.text = "${location.city}, ${location.country}"
                textDescription.text = location.description

                if (!location.imagePath.isNullOrEmpty() && File(location.imagePath).exists()) {
                    Glide.with(itemView.context)
                        .load(File(location.imagePath))
                        .centerCrop()
                        .placeholder(R.drawable.ic_placeholder)
                        .into(imageLocation)
                } else {
                    imageLocation.setImageResource(R.drawable.ic_placeholder)
                }

                val currentMark = getMarkForLocation?.invoke(location.id)

                if (currentMark?.isVisited == true) {
                    chipVisited.visibility = View.VISIBLE
                    if (currentMark.visitedDate != null) {
                        textVisitedDate.visibility = View.VISIBLE
                        textVisitedDate.text = "Visited: ${ImageUtils.formatDate(currentMark.visitedDate)}"
                    } else {
                        textVisitedDate.visibility = View.GONE
                    }
                } else {
                    chipVisited.visibility = View.GONE
                    textVisitedDate.visibility = View.GONE
                }

                if (currentMark?.isWishlist == true) {
                    chipWishlist.visibility = View.VISIBLE
                } else {
                    chipWishlist.visibility = View.GONE
                }

                buttonMarkVisited.alpha = if (currentMark?.isVisited == true) 1.0f else 0.4f
                buttonMarkWishlist.alpha = if (currentMark?.isWishlist == true) 1.0f else 0.4f

                root.setOnClickListener { onItemClick(location) }
                buttonEdit.setOnClickListener { onEditClick(location) }
                buttonDelete.setOnClickListener { onDeleteClick(location) }
                buttonMarkVisited.setOnClickListener { onMarkVisited(location) }
                buttonMarkWishlist.setOnClickListener { onMarkWishlist(location) }
            }
        }
    }

    class LocationDiffCallback : DiffUtil.ItemCallback<Location>() {
        override fun areItemsTheSame(oldItem: Location, newItem: Location) =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Location, newItem: Location) =
            oldItem == newItem
    }
}