package com.example.traveldiary.ui.locations

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.traveldiary.R
import com.example.traveldiary.databinding.FragmentLocationsBinding
import com.example.traveldiary.utils.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.util.Calendar

class LocationsFragment : Fragment() {

    private var _binding: FragmentLocationsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LocationsViewModel by viewModels {
        LocationsViewModelFactory(requireActivity().application)
    }

    private lateinit var adapter: LocationsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLocationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupChips()
        setupFab()
        setupToolbarMenu()
        observeLocations()
        observeMarks()
    }

    private fun setupToolbarMenu() {
        val session = SessionManager.getInstance(requireContext())
        if (session.isLoggedIn()) {
            binding.toolbar.inflateMenu(R.menu.menu_locations_logged_in)
            binding.toolbar.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_profile -> {
                        findNavController().navigate(R.id.action_locations_to_profile)
                        true
                    }
                    else -> false
                }
            }
        } else {
            binding.toolbar.inflateMenu(R.menu.menu_locations_guest)
            binding.toolbar.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_login -> {
                        findNavController().navigate(R.id.action_locations_to_login)
                        true
                    }
                    else -> false
                }
            }
        }
    }

    private fun setupRecyclerView() {
        val session = SessionManager.getInstance(requireContext())
        val isLoggedIn = session.isLoggedIn()

        adapter = LocationsAdapter(
            onItemClick = { location ->
                val action = LocationsFragmentDirections.actionLocationsToDetails(location.id)
                findNavController().navigate(action)
            },
            onEditClick = { location ->
                if (isLoggedIn && location.userId == session.getUserId()) {
                    val action = LocationsFragmentDirections.actionLocationsToAddEdit(location.id)
                    findNavController().navigate(action)
                } else if (!isLoggedIn) {
                    findNavController().navigate(R.id.action_locations_to_login)
                }
            },
            onDeleteClick = { location ->
                if (isLoggedIn && location.userId == session.getUserId()) {
                    showDeleteConfirmation { viewModel.deleteLocation(location) }
                } else if (!isLoggedIn) {
                    findNavController().navigate(R.id.action_locations_to_login)
                }
            },
            onMarkVisited = { location ->
                showVisitedDatePicker(location.id)
            },
            onMarkWishlist = { location ->
                viewModel.toggleWishlist(location.id)
            },
            getMarkForLocation = { locationId ->
                viewModel.getMarkForLocation(locationId)
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@LocationsFragment.adapter
        }
    }

    private fun setupChips() {
        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            when (checkedIds.firstOrNull()) {
                R.id.chipAll -> viewModel.setFilter(LocationFilter.ALL)
                R.id.chipVisited -> viewModel.setFilter(LocationFilter.VISITED)
                R.id.chipUnvisited -> viewModel.setFilter(LocationFilter.UNVISITED)
            }
        }
    }

    private fun setupFab() {
        val session = SessionManager.getInstance(requireContext())
        binding.fabAdd.setOnClickListener {
            if (session.isLoggedIn()) {
                val action = LocationsFragmentDirections.actionLocationsToAddEdit(-1)
                findNavController().navigate(action)
            } else {
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Login Required")
                    .setMessage("You need to be logged in to add locations.")
                    .setPositiveButton("Login") { _, _ ->
                        findNavController().navigate(R.id.action_locations_to_login)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
    }

    private fun observeLocations() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.locations.collect { locations ->
                adapter.submitList(locations)
                binding.emptyView.visibility =
                    if (locations.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun observeMarks() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.userMarks.collect {
                adapter.notifyDataSetChanged()
            }
        }
    }

    private fun showVisitedDatePicker(locationId: Int) {
        val existingMark = viewModel.getMarkForLocation(locationId)

        if (existingMark?.isVisited == true) {
            viewModel.toggleVisited(locationId, null)
        } else {
            val calendar = Calendar.getInstance()

            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    calendar.set(year, month, day)
                    viewModel.toggleVisited(locationId, calendar.timeInMillis)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun showDeleteConfirmation(onConfirm: () -> Unit) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Location")
            .setMessage("Are you sure you want to delete this location?")
            .setPositiveButton("Delete") { _, _ -> onConfirm() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}