package com.example.traveldiary.ui.addedit

import android.app.DatePickerDialog
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.traveldiary.data.local.entities.Location
import com.example.traveldiary.databinding.FragmentAddEditLocationBinding
import com.example.traveldiary.utils.ImageUtils
import kotlinx.coroutines.launch
import java.io.File
import java.util.*

class AddEditLocationFragment : Fragment() {

    private var _binding: FragmentAddEditLocationBinding? = null
    private val binding get() = _binding!!

    private val args: AddEditLocationFragmentArgs by navArgs()

    private val viewModel: AddEditLocationViewModel by viewModels {
        AddEditLocationViewModelFactory(requireActivity().application, args.locationId)
    }

    private var selectedImageUri: Uri? = null
    private var existingImagePath: String? = null
    private var selectedVisitDate: Long? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            loadImagePreview(it)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddEditLocationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupViews()
        observeLocation()
        observeMarks()
    }

    private fun setupToolbar() {
        binding.toolbar.apply {
            setNavigationOnClickListener { findNavController().navigateUp() }
            title = if (args.locationId == -1) "Add Location" else "Edit Location"
        }
    }

    private fun setupViews() {
        binding.buttonSelectImage.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        binding.buttonRemoveImage.setOnClickListener {
            selectedImageUri = null
            existingImagePath = null
            binding.imagePreview.setImageResource(android.R.drawable.ic_menu_gallery)
            binding.buttonRemoveImage.visibility = View.GONE
            binding.buttonSelectImage.text = "Add Photo"
        }

        binding.switchVisited.setOnCheckedChangeListener { _, isChecked ->
            binding.layoutVisitDate.visibility = if (isChecked) View.VISIBLE else View.GONE

            if (isChecked) {
                showDatePicker()
            } else {
                if (args.locationId != -1) {
                    viewModel.toggleVisited(null)
                }
                selectedVisitDate = null
                binding.editTextVisitDate.setText("")
            }
        }

        binding.editTextVisitDate.setOnClickListener { showDatePicker() }
        binding.buttonSave.setOnClickListener { saveLocation() }
    }

    private fun observeLocation() {
        if (args.locationId != -1) {
            viewLifecycleOwner.lifecycleScope.launch {
                viewModel.location.collect { location: Location? ->
                    if (location == null) return@collect

                    binding.editTextName.setText(location.name)
                    binding.editTextCity.setText(location.city)
                    binding.editTextCountry.setText(location.country)
                    binding.editTextDescription.setText(location.description)

                    if (!location.imagePath.isNullOrEmpty() && File(location.imagePath).exists()) {
                        existingImagePath = location.imagePath
                        Glide.with(this@AddEditLocationFragment)
                            .load(File(location.imagePath))
                            .centerCrop()
                            .into(binding.imagePreview)
                        binding.buttonSelectImage.text = "Change Photo"
                        binding.buttonRemoveImage.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    private fun observeMarks() {
        if (args.locationId != -1) {
            viewLifecycleOwner.lifecycleScope.launch {
                viewModel.userMarks.collect { marks ->
                    val mark = marks.find { it.locationId == args.locationId }

                    binding.switchVisited.setOnCheckedChangeListener(null)
                    binding.switchVisited.isChecked = mark?.isVisited == true
                    binding.switchVisited.setOnCheckedChangeListener { _, isChecked ->
                        binding.layoutVisitDate.visibility = if (isChecked) View.VISIBLE else View.GONE

                        if (isChecked) {
                            showDatePicker()
                        } else {
                            viewModel.toggleVisited(null)
                            selectedVisitDate = null
                            binding.editTextVisitDate.setText("")
                        }
                    }

                    if (mark?.isVisited == true && mark.visitedDate != null) {
                        binding.layoutVisitDate.visibility = View.VISIBLE
                        selectedVisitDate = mark.visitedDate
                        binding.editTextVisitDate.setText(ImageUtils.formatDate(mark.visitedDate))
                    } else {
                        binding.layoutVisitDate.visibility = View.GONE
                    }
                }
            }
        }
    }

    private fun loadImagePreview(uri: Uri) {
        Glide.with(this)
            .load(uri)
            .centerCrop()
            .into(binding.imagePreview)
        binding.buttonSelectImage.text = "Change Photo"
        binding.buttonRemoveImage.visibility = View.VISIBLE
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        selectedVisitDate?.let { calendar.timeInMillis = it }

        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                calendar.set(year, month, day)
                selectedVisitDate = calendar.timeInMillis
                binding.editTextVisitDate.setText(ImageUtils.formatDate(selectedVisitDate))

                if (args.locationId != -1) {
                    viewModel.toggleVisited(selectedVisitDate)
                }
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun saveLocation() {
        val name = binding.editTextName.text.toString().trim()
        val city = binding.editTextCity.text.toString().trim()
        val country = binding.editTextCountry.text.toString().trim()
        val description = binding.editTextDescription.text.toString().trim()

        if (name.isEmpty() || city.isEmpty() || country.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill Name, City and Country", Toast.LENGTH_SHORT).show()
            return
        }

        var imagePath = existingImagePath
        if (selectedImageUri != null) {
            if (existingImagePath != null) ImageUtils.deleteImage(existingImagePath)
            imagePath = ImageUtils.saveImageToInternalStorage(requireContext(), selectedImageUri!!)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.saveLocation(name, city, country, description, imagePath)
            Toast.makeText(requireContext(), "Location saved!", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}