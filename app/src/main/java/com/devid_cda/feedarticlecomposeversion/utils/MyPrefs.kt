package com.devid_cda.feedarticlecomposeversion.utils

import android.content.SharedPreferences
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MyPrefs @Inject constructor(private val prefs: SharedPreferences) {
    companion object {
        const val USER_TOKEN = "user_token"
        const val USER_ID = "user_id"
    }

    fun setToken(token: String) {
        prefs.edit().putString(USER_TOKEN, token).apply()
    }

    fun setUserId(userId: Long) {
        prefs.edit().putLong(USER_ID, userId).apply()
    }

    fun getToken(): String {
        return prefs.getString(USER_TOKEN, null) ?: ""
    }

    fun getUserId(): Long {
        return prefs.getLong(USER_ID, 0)
    }


    fun cleaAll() {
        prefs.edit().clear().apply()
    }
}