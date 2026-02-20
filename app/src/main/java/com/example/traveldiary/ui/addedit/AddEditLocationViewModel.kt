package com.example.traveldiary.ui.addedit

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
import com.example.traveldiary.utils.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AddEditLocationViewModel(
    application: Application,
    private val locationId: Int
) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = LocationRepository(db.locationDao())
    private val markRepo = UserMarkRepository(db.userLocationMarkDao())
    private val session = SessionManager.getInstance(application)
    private val userKey = session.getUserKey()

    private val _location = MutableStateFlow<Location?>(null)
    val location: StateFlow<Location?> = _location

    val userMarks: StateFlow<List<UserLocationMark>> = markRepo
        .getAllMarksByUser(userKey)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun getMarkForLocation(): UserLocationMark? {
        return if (locationId != -1) {
            userMarks.value.find { it.locationId == locationId }
        } else null
    }

    init {
        if (locationId != -1) {
            viewModelScope.launch {
                _location.value = repository.getLocationById(locationId)
            }
        }
    }

    suspend fun saveLocation(
        name: String,
        city: String,
        country: String,
        description: String,
        imagePath: String?
    ) {
        val userId = if (session.isLoggedIn()) session.getUserId() else null

        val location = if (locationId == -1) {
            Location(
                userId = userId,
                name = name, city = city, country = country,
                description = description, isVisited = false,
                visitDate = null, imagePath = imagePath,
                latitude = null, longitude = null
            )
        } else {
            _location.value?.copy(
                name = name, city = city, country = country,
                description = description,
                imagePath = imagePath
            ) ?: return
        }

        if (locationId == -1) {
            repository.insertLocation(location)
        } else {
            repository.updateLocation(location)
        }
    }

    fun toggleVisited(visitedDate: Long?) = viewModelScope.launch {
        if (locationId != -1) {
            markRepo.toggleVisited(userKey, locationId, visitedDate)
        }
    }
}

class AddEditLocationViewModelFactory(
    private val application: Application,
    private val locationId: Int
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddEditLocationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AddEditLocationViewModel(application, locationId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}