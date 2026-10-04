package com.bansi.hisaab.ui.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bansi.hisaab.data.local.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

@HiltViewModel
class ProfileSetupViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _fullName = MutableStateFlow(userPreferences.userName)
    val fullName: StateFlow<String> = _fullName.asStateFlow()

    private val _profileImageUri = MutableStateFlow(userPreferences.userImageUri)
    val profileImageUri: StateFlow<String> = _profileImageUri.asStateFlow()

    private val _isError = MutableStateFlow(false)
    val isError: StateFlow<Boolean> = _isError.asStateFlow()

    fun updateFullName(name: String) {
        _fullName.value = name
        if (_isError.value) {
            _isError.value = false
        }
    }

    fun updateProfileImageUri(uri: Uri?) {
        if (uri == null) return
        viewModelScope.launch(Dispatchers.IO) {
            val savedPath = saveImageToInternalStorage(context, uri)
            withContext(Dispatchers.Main) {
                _profileImageUri.value = savedPath ?: uri.toString()
            }
        }
    }

    fun saveProfile(onSuccess: () -> Unit) {
        val name = _fullName.value.trim()
        if (name.isBlank()) {
            _isError.value = true
            return
        }
        userPreferences.userName = name
        userPreferences.userImageUri = _profileImageUri.value
        userPreferences.isSetupCompleted = true
        onSuccess()
    }

    private fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val file = File(context.filesDir, "profile_image.jpg")
            file.outputStream().use { outputStream ->
                inputStream.copyTo(outputStream)
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
