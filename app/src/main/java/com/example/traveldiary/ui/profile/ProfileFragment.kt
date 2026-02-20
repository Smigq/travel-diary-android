package com.example.traveldiary.ui.profile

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
import com.example.traveldiary.data.local.entities.Location
import com.example.traveldiary.databinding.FragmentProfileBinding
import com.example.traveldiary.ui.locations.LocationsAdapter
import com.example.traveldiary.utils.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch
import java.util.Calendar

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels {
        ProfileViewModelFactory(requireActivity().application)
    }

    private lateinit var adapter: LocationsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val session = SessionManager.getInstance(requireContext())
        binding.textUsername.text = "@${session.getUsername()}"
        binding.textEmail.text = session.getEmail()

        setupToolbar()
        setupRecyclerView()
        setupTabs()
        setupLogout()
        observeLocations()
        observeMarks()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        adapter = LocationsAdapter(
            onItemClick = { location: Location ->
                val action = ProfileFragmentDirections.actionProfileToDetails(location.id)
                findNavController().navigate(action)
            },
            onEditClick = { location: Location ->
                val action = ProfileFragmentDirections.actionProfileToAddEdit(location.id)
                findNavController().navigate(action)
            },
            onDeleteClick = { location: Location ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Delete Location")
                    .setMessage("Are you sure?")
                    .setPositiveButton("Delete") { _, _ -> viewModel.deleteLocation(location) }
                    .setNegativeButton("Cancel", null)
                    .show()
            },
            onMarkVisited = { location: Location ->
                showVisitedDatePicker(location.id)
            },
            onMarkWishlist = { location: Location ->
                viewModel.toggleWishlist(location.id)
            },
            getMarkForLocation = { locationId: Int ->
                viewModel.getMarkForLocation(locationId)
            }
        )
        binding.recyclerViewProfile.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@ProfileFragment.adapter
        }
    }

    private fun setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> viewModel.showMyLocations()
                    1 -> viewModel.showVisitedLocations()
                    2 -> viewModel.showWishlistLocations()
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupLogout() {
        binding.buttonLogout.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout") { _, _ ->
                    SessionManager.getInstance(requireContext()).clearSession()
                    val action = ProfileFragmentDirections.actionProfileToLocations()
                    findNavController().navigate(action)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun observeLocations() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.locations.collect { locations: List<Location> ->
                adapter.submitList(locations)
                binding.textEmptyProfile.visibility =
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}