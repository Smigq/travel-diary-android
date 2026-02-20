package com.example.traveldiary.utils

import android.content.Context
import java.util.UUID

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "travel_diary_session"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_GUEST_KEY = "guest_key"
        private const val KEY_REMEMBER_ME = "remember_me"
        private const val KEY_SAVED_USERNAME = "saved_username"
        private const val KEY_SAVED_PASSWORD = "saved_password"

        @Volatile
        private var INSTANCE: SessionManager? = null

        fun getInstance(context: Context): SessionManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SessionManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    fun saveSession(userId: Int, username: String, email: String) {
        prefs.edit().apply {
            putInt(KEY_USER_ID, userId)
            putString(KEY_USERNAME, username)
            putString(KEY_EMAIL, email)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }

    fun clearSession() {
        val guestKey = getGuestKey()
        val rememberMe = isRememberMeEnabled()
        val savedUser = getSavedUsername()
        val savedPass = getSavedPassword()

        prefs.edit().clear().apply()
        prefs.edit().putString(KEY_GUEST_KEY, guestKey).apply()

        if (rememberMe) {
            saveCredentials(savedUser, savedPass)
        }
    }

    fun saveCredentials(username: String, password: String) {
        prefs.edit().apply {
            putBoolean(KEY_REMEMBER_ME, true)
            putString(KEY_SAVED_USERNAME, username)
            putString(KEY_SAVED_PASSWORD, password)
            apply()
        }
    }

    fun clearCredentials() {
        prefs.edit().apply {
            remove(KEY_REMEMBER_ME)
            remove(KEY_SAVED_USERNAME)
            remove(KEY_SAVED_PASSWORD)
            apply()
        }
    }

    fun isRememberMeEnabled(): Boolean = prefs.getBoolean(KEY_REMEMBER_ME, false)
    fun getSavedUsername(): String = prefs.getString(KEY_SAVED_USERNAME, "") ?: ""
    fun getSavedPassword(): String = prefs.getString(KEY_SAVED_PASSWORD, "") ?: ""

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)
    fun getUsername(): String = prefs.getString(KEY_USERNAME, "") ?: ""
    fun getEmail(): String = prefs.getString(KEY_EMAIL, "") ?: ""

    fun getUserKey(): String {
        return if (isLoggedIn()) {
            "user_${getUserId()}"
        } else {
            getGuestKey()
        }
    }

    fun getGuestKey(): String {
        var key = prefs.getString(KEY_GUEST_KEY, null)
        if (key == null) {
            key = "guest_${UUID.randomUUID()}"
            prefs.edit().putString(KEY_GUEST_KEY, key).apply()
        }
        return key
    }
}