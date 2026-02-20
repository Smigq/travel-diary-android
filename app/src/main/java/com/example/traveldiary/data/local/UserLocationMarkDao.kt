package com.example.traveldiary.data.local

import androidx.room.*
import com.example.traveldiary.data.local.entities.UserLocationMark
import kotlinx.coroutines.flow.Flow

@Dao
interface UserLocationMarkDao {

    @Query("SELECT * FROM user_location_marks WHERE userKey = :userKey")
    fun getMarksByUser(userKey: String): Flow<List<UserLocationMark>>

    @Query("SELECT locationId FROM user_location_marks WHERE userKey = :userKey AND isVisited = 1")
    fun getVisitedLocationIds(userKey: String): Flow<List<Int>>

    @Query("SELECT locationId FROM user_location_marks WHERE userKey = :userKey AND isWishlist = 1")
    fun getWishlistLocationIds(userKey: String): Flow<List<Int>>

    @Query("SELECT * FROM user_location_marks WHERE userKey = :userKey AND locationId = :locationId LIMIT 1")
    suspend fun getMark(userKey: String, locationId: Int): UserLocationMark?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMark(mark: UserLocationMark)

    @Query("DELETE FROM user_location_marks WHERE userKey = :userKey AND locationId = :locationId")
    suspend fun deleteMark(userKey: String, locationId: Int)

    @Query("UPDATE user_location_marks SET isVisited = :isVisited, visitedDate = :visitedDate WHERE userKey = :userKey AND locationId = :locationId")
    suspend fun updateVisited(userKey: String, locationId: Int, isVisited: Boolean, visitedDate: Long?)

    @Query("UPDATE user_location_marks SET isWishlist = :isWishlist WHERE userKey = :userKey AND locationId = :locationId")
    suspend fun updateWishlist(userKey: String, locationId: Int, isWishlist: Boolean)
}