package com.example.traveldiary.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.traveldiary.data.local.entities.User
import com.example.traveldiary.data.repository.UserRepository
import com.example.traveldiary.utils.HashUtils
import com.example.traveldiary.data.local.AppDatabase
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UserRepository(
        AppDatabase.getDatabase(application).userDao()
    )

    suspend fun login(username: String, password: String): User? {
        val passwordHash = HashUtils.sha256(password)
        return repository.login(username, passwordHash)
    }

    suspend fun register(username: String, email: String, password: String): Result<User> {
        val passwordHash = HashUtils.sha256(password)
        return repository.register(username, email, passwordHash)
    }
}

class AuthViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}