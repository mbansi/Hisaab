package com.bansi.hisaab.ui.main

import androidx.lifecycle.ViewModel
import com.bansi.hisaab.data.local.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val userPreferences: UserPreferences
) : ViewModel() {

    val isProfileCompleted: Boolean
        get() = userPreferences.isSetupCompleted

    val userName: String
        get() = userPreferences.userName
}
