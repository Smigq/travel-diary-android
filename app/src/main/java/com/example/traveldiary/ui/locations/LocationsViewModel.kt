package com.example.traveldiary.ui.locations

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.traveldiary.data.local.AppDatabase
import com.example.traveldiary.data.local.entities.Location
import com.example.traveldiary.data.local.entities.UserLocationMark
import com.example.traveldiary.data.repository.LocationRepository
import com.example.traveldiary.data.repository.UserMarkRepository
import com.example.traveldiary.utils.ImageUtils
import com.example.traveldiary.utils.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class LocationFilter {
    ALL, VISITED, UNVISITED
}

@OptIn(ExperimentalCoroutinesApi::class)
class LocationsViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val locationRepo = LocationRepository(db.locationDao())
    private val markRepo = UserMarkRepository(db.userLocationMarkDao())
    private val userKey = SessionManager.getInstance(application).getUserKey()

    private val _filter = MutableStateFlow(LocationFilter.ALL)

    private val allLocations = locationRepo.allLocations

    val userMarks: StateFlow<List<UserLocationMark>> = markRepo
        .getAllMarksByUser(userKey)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val locations: StateFlow<List<Location>> = combine(
        _filter,
        allLocations,
        userMarks
    ) { filter, locations, marks ->
        when (filter) {
            LocationFilter.ALL -> locations
            LocationFilter.VISITED -> {
                val visitedIds = marks.filter { it.isVisited }.map { it.locationId }.toSet()
                locations.filter { it.id in visitedIds }
            }
            LocationFilter.UNVISITED -> {
                val wishlistIds = marks.filter { it.isWishlist }.map { it.locationId }.toSet()
                locations.filter { it.id in wishlistIds }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun setFilter(filter: LocationFilter) {
        _filter.value = filter
    }

    fun toggleVisited(locationId: Int, visitedDate: Long?) = viewModelScope.launch {
        markRepo.toggleVisited(userKey, locationId, visitedDate)
    }

    fun toggleWishlist(locationId: Int) = viewModelScope.launch {
        markRepo.toggleWishlist(userKey, locationId)
    }

    fun getMarkForLocation(locationId: Int): UserLocationMark? {
        return userMarks.value.find { it.locationId == locationId }
    }

    fun deleteLocation(location: Location) = viewModelScope.launch {
        if (location.imagePath != null) ImageUtils.deleteImage(location.imagePath)
        locationRepo.deleteLocation(location)
    }
}

class LocationsViewModelFactory(
    private val application: Application
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LocationsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LocationsViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}