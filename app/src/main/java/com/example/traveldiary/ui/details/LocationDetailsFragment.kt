package com.example.traveldiary.ui.details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.traveldiary.R
import com.example.traveldiary.data.local.entities.Location
import com.example.traveldiary.databinding.FragmentLocationDetailsBinding
import com.example.traveldiary.utils.ImageUtils
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.io.File

class LocationDetailsFragment : Fragment() {

    private var _binding: FragmentLocationDetailsBinding? = null
    private val binding get() = _binding!!

    private val args: LocationDetailsFragmentArgs by navArgs()

    private val viewModel: LocationDetailsViewModel by viewModels {
        LocationDetailsViewModelFactory(requireActivity().application, args.locationId)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLocationDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupButtons()
        observeLocation()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupButtons() {
        binding.buttonEdit.setOnClickListener {
            val action = LocationDetailsFragmentDirections.actionDetailsToEdit(args.locationId)
            findNavController().navigate(action)
        }
        binding.buttonDelete.setOnClickListener {
            showDeleteConfirmation()
        }
    }

    private fun observeLocation() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.location.collect { location: Location? ->
                if (location == null) return@collect

                binding.textName.text = location.name
                binding.textLocation.text = "${location.city}, ${location.country}"
                binding.textDescription.text = location.description

                if (location.isVisited && location.visitDate != null) {
                    binding.cardVisited.visibility = View.VISIBLE
                    binding.textVisitDate.text =
                        "Visited on ${ImageUtils.formatDate(location.visitDate)}"
                } else {
                    binding.cardVisited.visibility = View.GONE
                }

                if (!location.imagePath.isNullOrEmpty() && File(location.imagePath).exists()) {
                    Glide.with(this@LocationDetailsFragment)
                        .load(File(location.imagePath))
                        .centerCrop()
                        .into(binding.imageLocation)
                } else {
                    binding.imageLocation.setImageResource(R.drawable.ic_placeholder)
                }
            }
        }
    }

    private fun showDeleteConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Location")
            .setMessage("Are you sure you want to delete this location?")
            .setPositiveButton("Delete") { _, _ -> deleteLocation() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteLocation() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.deleteLocation()
            Toast.makeText(requireContext(), "Location deleted", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}