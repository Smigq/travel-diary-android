package com.example.traveldiary.data.repository

import com.example.traveldiary.data.local.UserLocationMarkDao
import com.example.traveldiary.data.local.entities.UserLocationMark
import kotlinx.coroutines.flow.Flow

class UserMarkRepository(private val dao: UserLocationMarkDao) {

    fun getVisitedLocationIds(userKey: String): Flow<List<Int>> =
        dao.getVisitedLocationIds(userKey)

    fun getWishlistLocationIds(userKey: String): Flow<List<Int>> =
        dao.getWishlistLocationIds(userKey)

    fun getAllMarksByUser(userKey: String): Flow<List<UserLocationMark>> =
        dao.getMarksByUser(userKey)

    suspend fun getMark(userKey: String, locationId: Int): UserLocationMark? =
        dao.getMark(userKey, locationId)

    suspend fun toggleVisited(userKey: String, locationId: Int, visitedDate: Long?) {
        val existing = dao.getMark(userKey, locationId)
        if (existing == null) {
            dao.insertMark(UserLocationMark(
                locationId = locationId,
                userKey = userKey,
                isVisited = true,
                visitedDate = visitedDate
            ))
        } else {
            val newVisitedState = !existing.isVisited
            dao.updateVisited(userKey, locationId, newVisitedState, if (newVisitedState) visitedDate else null)

            if (!newVisitedState && !existing.isWishlist) {
                dao.deleteMark(userKey, locationId)
            }
        }
    }

    suspend fun toggleWishlist(userKey: String, locationId: Int) {
        val existing = dao.getMark(userKey, locationId)
        if (existing == null) {
            dao.insertMark(UserLocationMark(locationId = locationId, userKey = userKey, isWishlist = true))
        } else {
            dao.updateWishlist(userKey, locationId, !existing.isWishlist)

            if (!existing.isVisited && !existing.isWishlist) {
                dao.deleteMark(userKey, locationId)
            }
        }
    }

    suspend fun removeMark(userKey: String, locationId: Int) =
        dao.deleteMark(userKey, locationId)
}