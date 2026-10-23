package com.bansi.hisaab.data.local

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("hisaab_user_prefs", Context.MODE_PRIVATE)

    var isSetupCompleted: Boolean
        get() = prefs.getBoolean("is_profile_completed", false)
        set(value) = prefs.edit().putBoolean("is_profile_completed", value).apply()

    var userName: String
        get() = prefs.getString("user_name", "") ?: ""
        set(value) = prefs.edit().putString("user_name", value).apply()

    var userImageUri: String
        get() = prefs.getString("user_image_uri", "") ?: ""
        set(value) = prefs.edit().putString("user_image_uri", value).apply()
}
