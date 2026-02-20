package com.example.traveldiary

import android.app.Application
import com.example.traveldiary.data.local.AppDatabase
import com.example.traveldiary.data.local.entities.User
import com.example.traveldiary.utils.HashUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TravelDiaryApp : Application() {

    override fun onCreate() {
        super.onCreate()

            CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(this@TravelDiaryApp)
            val userDao = db.userDao()

            val testUser = userDao.getUserByUsername("test")

            if (testUser == null) {
                val passwordHash = HashUtils.sha256("test12")
                val user = User(
                    username = "test",
                    email = "test@example.com",
                    passwordHash = passwordHash
                )
                userDao.insertUser(user)
            }
        }
    }
}