package com.bansi.hisaab.ui.order

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.bansi.hisaab.data.local.entity.OrderEntity
import com.bansi.hisaab.data.repository.HisaabRepository
import com.bansi.hisaab.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddOrderViewModel @Inject constructor(
    private val repository: HisaabRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Screen.AddOrder>()
    val customerId: Long = route.customerId

    var itemName = MutableStateFlow("")
    var productLink = MutableStateFlow("")
    var sellingPrice = MutableStateFlow("")
    var buyingPrice = MutableStateFlow("")
    var shippingCost = MutableStateFlow("")
    var quantity = MutableStateFlow("1")
    var selectedPlatform = MutableStateFlow("Meesho")
    var productPhotoUri = MutableStateFlow<String?>(null)

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun saveOrder(onSuccess: () -> Unit) {
        val name = itemName.value.trim()
        val sellingPriceVal = sellingPrice.value.toDoubleOrNull()
        val buyingPriceVal = buyingPrice.value.toDoubleOrNull()
        val shipping = shippingCost.value.toDoubleOrNull() ?: 0.0
        val qty = quantity.value.toIntOrNull() ?: 1

        if (name.isEmpty()) {
            _errorMessage.value = "Item name is required"
            return
        }
        if (sellingPriceVal == null || sellingPriceVal < 0) {
            _errorMessage.value = "Valid selling price is required"
            return
        }
        if (buyingPriceVal == null || buyingPriceVal < 0) {
            _errorMessage.value = "Valid buying price is required"
            return
        }

        val effectiveBuying = buyingPriceVal + shipping

        viewModelScope.launch {
            repository.insertOrder(
                OrderEntity(
                    customerId = customerId,
                    itemName = name,
                    productLink = productLink.value.trim(),
                    photoUri = productPhotoUri.value,
                    sellingPrice = sellingPriceVal,
                    buyingPrice = effectiveBuying,
                    quantity = qty
                )
            )
            onSuccess()
        }
    }
}
