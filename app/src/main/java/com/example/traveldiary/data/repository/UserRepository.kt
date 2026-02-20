package com.example.traveldiary.data.repository

import com.example.traveldiary.data.local.UserDao
import com.example.traveldiary.data.local.entities.User

class UserRepository(private val userDao: UserDao) {

    suspend fun register(username: String, email: String, passwordHash: String): Result<User> {
        return try {
            if (userDao.getUserByUsername(username) != null) {
                return Result.failure(Exception("Username already taken"))
            }
            if (userDao.getUserByEmail(email) != null) {
                return Result.failure(Exception("Email already in use"))
            }
            val user = User(username = username, email = email, passwordHash = passwordHash)
            val id = userDao.insertUser(user)
            val newUser = userDao.getUserById(id.toInt())
            if (newUser != null) Result.success(newUser)
            else Result.failure(Exception("Registration failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(username: String, passwordHash: String): User? {
        return userDao.login(username, passwordHash)
    }

    suspend fun getUserById(id: Int): User? = userDao.getUserById(id)
}
