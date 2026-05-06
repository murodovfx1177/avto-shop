package com.example.autoshop.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.autoshop.data.api.dto.UserDto
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SharedPrefManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        prefs.edit().putString(Constants.KEY_TOKEN, token).apply()
    }

    fun getToken(): String? = prefs.getString(Constants.KEY_TOKEN, null)

    fun saveUser(user: UserDto) {
        prefs.edit().apply {
            putInt(Constants.KEY_USER_ID, user.id)
            putString(Constants.KEY_USER_NAME, user.name)
            putString(Constants.KEY_USER_EMAIL, user.email)
            putString(Constants.KEY_USER_PHONE, user.phone)
            apply()
        }
    }

    fun getUserName(): String? = prefs.getString(Constants.KEY_USER_NAME, null)
    fun getUserEmail(): String? = prefs.getString(Constants.KEY_USER_EMAIL, null)
    fun getUserPhone(): String? = prefs.getString(Constants.KEY_USER_PHONE, null)
    fun getUserId(): Int = prefs.getInt(Constants.KEY_USER_ID, -1)

    fun clear() {
        prefs.edit().clear().apply()
    }
}
