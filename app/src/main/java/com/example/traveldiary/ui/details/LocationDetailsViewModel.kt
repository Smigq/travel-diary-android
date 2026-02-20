package com.example.traveldiary.ui.details

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.traveldiary.data.local.entities.Location
import com.example.traveldiary.data.repository.LocationRepository
import com.example.traveldiary.utils.ImageUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.traveldiary.data.local.AppDatabase

class LocationDetailsViewModel(
    application: Application,
    private val locationId: Int
) : AndroidViewModel(application) {

    private val repository = LocationRepository(
        AppDatabase.getDatabase(application).locationDao()
    )

    private val _location = MutableStateFlow<Location?>(null)
    val location: StateFlow<Location?> = _location

    init {
        viewModelScope.launch {
            _location.value = repository.getLocationById(locationId)
        }
    }

    suspend fun deleteLocation() {
        _location.value?.let { loc ->
            if (loc.imagePath != null) {
                ImageUtils.deleteImage(loc.imagePath)
            }
            repository.deleteLocation(loc)
        }
    }
}

class LocationDetailsViewModelFactory(
    private val application: Application,
    private val locationId: Int
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LocationDetailsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LocationDetailsViewModel(application, locationId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}