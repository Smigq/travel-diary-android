package com.example.traveldiary.data.local

import androidx.room.*
import com.example.traveldiary.data.local.entities.Location
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {
    @Query("SELECT * FROM locations ORDER BY createdAt DESC")
    fun getAllLocations(): Flow<List<Location>>

    @Query("SELECT * FROM locations WHERE isVisited = 1 ORDER BY visitDate DESC")
    fun getVisitedLocations(): Flow<List<Location>>

    @Query("SELECT * FROM locations WHERE isVisited = 0 ORDER BY name ASC")
    fun getUnvisitedLocations(): Flow<List<Location>>

    @Query("SELECT * FROM locations WHERE userId = :userId ORDER BY createdAt DESC")
    fun getLocationsByUser(userId: Int): Flow<List<Location>>

    @Query("SELECT * FROM locations WHERE userId = :userId AND isVisited = 1 ORDER BY visitDate DESC")
    fun getVisitedLocationsByUser(userId: Int): Flow<List<Location>>

    @Query("SELECT * FROM locations WHERE userId = :userId AND isVisited = 0 ORDER BY name ASC")
    fun getUnvisitedLocationsByUser(userId: Int): Flow<List<Location>>

    @Query("SELECT * FROM locations WHERE id = :id")
    suspend fun getLocationById(id: Int): Location?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(location: Location): Long

    @Update
    suspend fun updateLocation(location: Location)

    @Delete
    suspend fun deleteLocation(location: Location)
}
