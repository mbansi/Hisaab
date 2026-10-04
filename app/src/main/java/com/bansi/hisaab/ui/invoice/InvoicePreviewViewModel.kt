package com.bansi.hisaab.ui.invoice

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.bansi.hisaab.data.local.entity.AdvanceEntity
import com.bansi.hisaab.data.local.entity.CustomerEntity
import com.bansi.hisaab.data.local.entity.OrderEntity
import com.bansi.hisaab.data.repository.HisaabRepository
import com.bansi.hisaab.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class InvoicePreviewUiState(
    val customer: CustomerEntity? = null,
    val orders: List<OrderEntity> = emptyList(),
    val advances: List<AdvanceEntity> = emptyList(),
    val totalOrderAmount: Double = 0.0,
    val totalAdvance: Double = 0.0,
    val balance: Double = 0.0,
    val isLoading: Boolean = true
)

@HiltViewModel
class InvoicePreviewViewModel @Inject constructor(
    private val repository: HisaabRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Screen.InvoicePreview>()
    private val customerId: Long = route.customerId

    val uiState: StateFlow<InvoicePreviewUiState> = combine(
        repository.getCustomerFlow(customerId),
        repository.getOrdersForCustomer(customerId),
        repository.getAdvancesForCustomer(customerId)
    ) { customer, orders, advances ->
        val totalOrderAmount = orders.sumOf { it.sellingPrice * it.quantity }
        val totalAdvance = advances.sumOf { it.amount }
        val balance = totalAdvance - totalOrderAmount

        InvoicePreviewUiState(
            customer = customer,
            orders = orders,
            advances = advances,
            totalOrderAmount = totalOrderAmount,
            totalAdvance = totalAdvance,
            balance = balance,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = InvoicePreviewUiState()
    )
}
