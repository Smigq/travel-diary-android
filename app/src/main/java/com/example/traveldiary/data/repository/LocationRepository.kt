package com.example.traveldiary.data.repository

import com.example.traveldiary.data.local.LocationDao
import com.example.traveldiary.data.local.entities.Location
import kotlinx.coroutines.flow.Flow

class LocationRepository(private val locationDao: LocationDao) {
    val allLocations: Flow<List<Location>> = locationDao.getAllLocations()
    val visitedLocations: Flow<List<Location>> = locationDao.getVisitedLocations()
    val unvisitedLocations: Flow<List<Location>> = locationDao.getUnvisitedLocations()

    fun getLocationsByUser(userId: Int): Flow<List<Location>> =
        locationDao.getLocationsByUser(userId)

    fun getVisitedLocationsByUser(userId: Int): Flow<List<Location>> =
        locationDao.getVisitedLocationsByUser(userId)

    fun getUnvisitedLocationsByUser(userId: Int): Flow<List<Location>> =
        locationDao.getUnvisitedLocationsByUser(userId)

    suspend fun getLocationById(id: Int): Location? = locationDao.getLocationById(id)

    suspend fun insertLocation(location: Location): Long = locationDao.insertLocation(location)

    suspend fun updateLocation(location: Location) = locationDao.updateLocation(location)

    suspend fun deleteLocation(location: Location) = locationDao.deleteLocation(location)
}
