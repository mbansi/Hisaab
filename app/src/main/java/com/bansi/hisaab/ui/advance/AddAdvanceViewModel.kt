package com.bansi.hisaab.ui.advance

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.bansi.hisaab.data.local.entity.AdvanceEntity
import com.bansi.hisaab.data.repository.HisaabRepository
import com.bansi.hisaab.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddAdvanceViewModel @Inject constructor(
    private val repository: HisaabRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Screen.AddAdvance>()
    val customerId: Long = route.customerId

    var amount = MutableStateFlow("")
    var notes = MutableStateFlow("")

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun saveAdvance(onSuccess: () -> Unit) {
        val amt = amount.value.toDoubleOrNull()
        if (amt == null || amt <= 0) {
            _errorMessage.value = "Valid advance amount is required"
            return
        }

        viewModelScope.launch {
            repository.insertAdvance(
                AdvanceEntity(
                    customerId = customerId,
                    amount = amt,
                    notes = notes.value.trim()
                )
            )
            onSuccess()
        }
    }
}
