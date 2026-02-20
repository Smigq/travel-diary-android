package com.example.traveldiary.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_location_marks",
    foreignKeys = [
        ForeignKey(
            entity = Location::class,
            parentColumns = ["id"],
            childColumns = ["locationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["locationId"]),
        Index(value = ["userKey", "locationId"], unique = true)
    ]
)
data class UserLocationMark(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val locationId: Int,
    val userKey: String,
    val isVisited: Boolean = false,
    val isWishlist: Boolean = false,
    val visitedDate: Long? = null,  // ← DODANO
    val markedAt: Long = System.currentTimeMillis()
)